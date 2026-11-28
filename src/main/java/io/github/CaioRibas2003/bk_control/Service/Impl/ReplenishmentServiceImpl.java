package io.github.CaioRibas2003.bk_control.Service.Impl;

import io.github.CaioRibas2003.bk_control.DTO.Request.ReplenishmentItemRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.ReplenishmentMarkRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.ReplenishmentRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.ReplenishmentItemResponseDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.ReplenishmentResponseDTO;
import io.github.CaioRibas2003.bk_control.Exception.BusinessRuleException;
import io.github.CaioRibas2003.bk_control.Exception.DuplicateResourceException;
import io.github.CaioRibas2003.bk_control.Exception.ResourceNotFoundException;
import io.github.CaioRibas2003.bk_control.Model.Product;
import io.github.CaioRibas2003.bk_control.Model.Replenishment;
import io.github.CaioRibas2003.bk_control.Model.ReplenishmentItem;
import io.github.CaioRibas2003.bk_control.Repository.ProductRepository;
import io.github.CaioRibas2003.bk_control.Repository.ReplenishmentRepository;
import io.github.CaioRibas2003.bk_control.Repository.UserRepository;
import io.github.CaioRibas2003.bk_control.Service.Interfaces.ReplenishmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ReplenishmentServiceImpl implements ReplenishmentService {

    private final ReplenishmentRepository replenishments;
    private final ProductRepository products;
    private final UserRepository users;

    public ReplenishmentServiceImpl(ReplenishmentRepository replenishments, ProductRepository products,
                                    UserRepository users) {
        this.replenishments = replenishments;
        this.products = products;
        this.users = users;
    }

    @Override
    public List<ReplenishmentResponseDTO> list() {
        return replenishments.findAllByActiveTrueOrderByCreatedAtDescIdDesc().stream().map(this::toResponseDTO).toList();
    }

    @Override
    public ReplenishmentResponseDTO find(Long id) {
        Replenishment replenishment = replenishments.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lista de reposicao nao encontrada"));
        return toResponseDTO(replenishment);
    }

    @Override
    @Transactional
    public ReplenishmentResponseDTO create(ReplenishmentRequestDTO dto, String email) {
        validateItems(dto);
        if (dto.version() != null || dto.items().stream().anyMatch(item -> item.id() != null)) {
            throw new BusinessRuleException("Nova lista nao pode receber versao ou IDs de itens existentes");
        }
        var creator = users.findByEmailAndActiveTrue(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado"));

        Replenishment replenishment = new Replenishment(creator, Instant.now());
        replenishment.setObservation(dto.observation());
        dto.items().forEach(item -> replenishment.addItem(newItem(item)));
        return toResponseDTO(replenishments.saveAndFlush(replenishment));
    }

    @Override
    @Transactional
    public ReplenishmentResponseDTO update(Long id, ReplenishmentRequestDTO dto) {
        Replenishment replenishment = findCurrentForUpdate(id, dto.version());
        validateItems(dto);
        Map<Long, ReplenishmentItem> existing = existingItems(replenishment);
        Set<Long> retainedIds = validateExistingItems(dto, existing);
        // O PUT representa a lista completa: itens salvos omitidos tornam-se orfaos.
        existing.values().stream()
                .filter(item -> !retainedIds.contains(item.getId()))
                .forEach(replenishment::removeItem);

        for (ReplenishmentItemRequestDTO item : dto.items()) {
            if (item.id() == null) {
                replenishment.addItem(newItem(item));
            } else {
                existing.get(item.id()).setQuantity(item.quantity());
            }
        }

        replenishment.setObservation(dto.observation());
        replenishment.touch();
        replenishments.flush();
        return toResponseDTO(replenishment);
    }

    @Override
    @Transactional
    public ReplenishmentResponseDTO markItem(Long id, Long itemId, ReplenishmentMarkRequestDTO dto) {
        Replenishment replenishment = findCurrentForUpdate(id, dto.version());
        ReplenishmentItem item = replenishment.getItems().stream()
                .filter(candidate -> candidate.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException("Item nao pertence a esta lista"));

        item.setReplenished(dto.replenished());
        replenishment.touch();
        replenishments.flush();
        return toResponseDTO(replenishment);
    }

    @Override
    @Transactional
    public void delete(Long id, Long version) {
        Replenishment replenishment = findCurrentForUpdate(id, version);
        replenishment.deactivate();
        replenishments.flush();
    }

    // Serializa alteracoes da mesma lista antes de comparar a versao enviada pelo cliente.
    private Replenishment findCurrentForUpdate(Long id, Long version) {
        Replenishment replenishment = replenishments.findForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lista de reposicao nao encontrada"));
        if (version == null || !version.equals(replenishment.getVersion())) {
            throw new DuplicateResourceException(
                    "Esta lista foi alterada por outro colaborador. Atualize a lista antes de tentar novamente.");
        }
        return replenishment;
    }

    private Map<Long, ReplenishmentItem> existingItems(Replenishment replenishment) {
        Map<Long, ReplenishmentItem> existing = new HashMap<>();
        replenishment.getItems().forEach(item -> existing.put(item.getId(), item));
        return existing;
    }

    private Set<Long> validateExistingItems(ReplenishmentRequestDTO dto, Map<Long, ReplenishmentItem> existing) {
        Set<Long> received = new HashSet<>();
        for (ReplenishmentItemRequestDTO item : dto.items()) {
            if (item.id() == null) continue;
            if (!received.add(item.id()) || !existing.containsKey(item.id())) {
                throw new BusinessRuleException("Item invalido para esta lista");
            }
            if (!existing.get(item.id()).getProduct().getId().equals(item.productId())) {
                throw new BusinessRuleException("O produto de um item existente nao pode ser substituido");
            }
        }
        return received;
    }

    private ReplenishmentItem newItem(ReplenishmentItemRequestDTO dto) {
        Product product = products.findByIdAndActiveTrue(dto.productId())
                .orElseThrow(() -> new BusinessRuleException(
                        "Produto nao encontrado ou inativo: " + dto.productId()));
        return new ReplenishmentItem(product, dto.quantity());
    }

    private void validateItems(ReplenishmentRequestDTO dto) {
        Set<Long> productIds = new HashSet<>();
        for (ReplenishmentItemRequestDTO item : dto.items()) {
            if (item.quantity() != null && !Double.isFinite(item.quantity())) {
                throw new BusinessRuleException("Informe uma quantidade finita ou deixe o campo vazio");
            }
            if (!productIds.add(item.productId())) {
                throw new BusinessRuleException("Produto repetido na lista");
            }
        }
    }

    private ReplenishmentResponseDTO toResponseDTO(Replenishment replenishment) {
        List<ReplenishmentItemResponseDTO> items = replenishment.getItems().stream()
                .map(item -> new ReplenishmentItemResponseDTO(
                        item.getId(), item.getProduct().getId(), item.getProduct().getName(),
                        item.getProduct().getBarcode(), item.getProduct().isActive(),
                        item.getQuantity(), item.isReplenished()))
                .toList();
        return new ReplenishmentResponseDTO(
                replenishment.getId(), replenishment.getCreator().getId(), replenishment.getCreator().getName(),
                replenishment.getCreatedAt(), replenishment.getObservation(), replenishment.getVersion(), items);
    }
}
