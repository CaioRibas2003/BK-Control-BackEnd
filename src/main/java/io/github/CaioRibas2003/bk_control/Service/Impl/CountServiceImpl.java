package io.github.CaioRibas2003.bk_control.Service.Impl;

import io.github.CaioRibas2003.bk_control.DTO.Request.CountItemRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.CountRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.CountItemResponseDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.CountResponseDTO;
import io.github.CaioRibas2003.bk_control.Exception.BusinessRuleException;
import io.github.CaioRibas2003.bk_control.Exception.DuplicateResourceException;
import io.github.CaioRibas2003.bk_control.Exception.ResourceNotFoundException;
import io.github.CaioRibas2003.bk_control.Model.Count;
import io.github.CaioRibas2003.bk_control.Model.CountItem;
import io.github.CaioRibas2003.bk_control.Model.Product;
import io.github.CaioRibas2003.bk_control.Repository.CountRepository;
import io.github.CaioRibas2003.bk_control.Repository.ProductRepository;
import io.github.CaioRibas2003.bk_control.Repository.UserRepository;
import io.github.CaioRibas2003.bk_control.Service.Interfaces.CountService;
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
public class CountServiceImpl implements CountService {

    private final CountRepository counts;
    private final ProductRepository products;
    private final UserRepository users;

    public CountServiceImpl(CountRepository counts, ProductRepository products, UserRepository users) {
        this.counts = counts;
        this.products = products;
        this.users = users;
    }

    @Override
    public List<CountResponseDTO> list() {
        return counts.findAllByOrderByCreatedAtDescIdDesc().stream().map(this::response).toList();
    }

    @Override
    public CountResponseDTO find(Long id) {
        Count count = counts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contagem nao encontrada"));
        return response(count);
    }

    @Override
    @Transactional
    public CountResponseDTO create(CountRequestDTO dto, String email) {
        validate(dto);
        var creator = users.findByEmailAndActiveTrue(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado"));
        Count count = new Count(creator, Instant.now());

        for (CountItemRequestDTO item : dto.items()) {
            if (item.id() != null) {
                throw new BusinessRuleException("Uma nova contagem nao pode receber registros existentes");
            }
            count.addItem(newItem(item));
        }
        return response(counts.saveAndFlush(count));
    }

    @Override
    @Transactional
    public CountResponseDTO update(Long id, CountRequestDTO dto) {
        // Serializa atualizacoes da mesma contagem antes de verificar versao e prazo.
        Count count = counts.findForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contagem nao encontrada"));
        checkDeadline(count);
        if (dto.version() == null || !dto.version().equals(count.getVersion())) {
            throw new DuplicateResourceException(
                    "Esta contagem foi alterada por outro colaborador. Reabra a contagem antes de editar.");
        }
        validate(dto);
        Map<Long, CountItem> existing = existingItems(count);
        Set<Long> retainedIds = validateExistingItems(dto, existing);
        // O PUT representa a lista completa: itens salvos omitidos tornam-se orfaos.
        existing.values().stream()
                .filter(item -> !retainedIds.contains(item.getId()))
                .forEach(count::removeItem);

        for (CountItemRequestDTO item : dto.items()) {
            if (item.id() == null) {
                count.addItem(newItem(item));
            } else {
                existing.get(item.id()).update(
                        item.expirationDate(), item.storeQuantity(), item.coldRoomQuantity());
            }
        }

        checkDeadline(count);
        // Atualizacoes apenas nos filhos tambem precisam incrementar a versao do agregado.
        count.touch(Instant.now());
        counts.flush();
        return response(count);
    }

    private Map<Long, CountItem> existingItems(Count count) {
        Map<Long, CountItem> existing = new HashMap<>();
        count.getItems().forEach(item -> existing.put(item.getId(), item));
        return existing;
    }

    private Set<Long> validateExistingItems(CountRequestDTO dto, Map<Long, CountItem> existing) {
        Set<Long> received = new HashSet<>();
        for (CountItemRequestDTO item : dto.items()) {
            if (item.id() == null) continue;
            if (!received.add(item.id()) || !existing.containsKey(item.id())) {
                throw new BusinessRuleException("Registro invalido para esta contagem");
            }
            if (!existing.get(item.id()).getProduct().getId().equals(item.productId())) {
                throw new BusinessRuleException("O produto de um registro existente nao pode ser substituido");
            }
        }
        return received;
    }

    private CountItem newItem(CountItemRequestDTO dto) {
        Product product = products.findByIdAndActiveTrue(dto.productId())
                .orElseThrow(() -> new BusinessRuleException(
                        "Produto nao encontrado ou inativo: " + dto.productId()));
        return new CountItem(product, dto.expirationDate(), dto.storeQuantity(), dto.coldRoomQuantity());
    }

    private void checkDeadline(Count count) {
        if (!count.canEdit(Instant.now())) {
            throw new BusinessRuleException(
                    "Prazo de 72 horas encerrado. Contagem disponivel somente para consulta.");
        }
    }

    private void validate(CountRequestDTO dto) {
        if (dto.items() == null || dto.items().isEmpty()) {
            throw new BusinessRuleException("Informe pelo menos um registro");
        }
        Set<String> keys = new HashSet<>();
        for (int index = 0; index < dto.items().size(); index++) {
            CountItemRequestDTO item = dto.items().get(index);
            if (item == null || item.productId() == null || item.expirationDate() == null
                    || item.storeQuantity() == null || item.coldRoomQuantity() == null
                    || item.storeQuantity() < 0 || item.coldRoomQuantity() < 0) {
                throw new BusinessRuleException("Registro " + (index + 1)
                        + ": informe produto, validade e quantidades nao negativas");
            }
            if (!keys.add(item.productId() + "/" + item.expirationDate())) {
                throw new BusinessRuleException("Registro " + (index + 1)
                        + ": produto e validade repetidos. Reuna as quantidades em uma linha.");
            }
        }
    }

    private CountResponseDTO response(Count count) {
        List<CountItemResponseDTO> items = count.getItems().stream()
                .map(item -> new CountItemResponseDTO(
                        item.getId(), item.getProduct().getId(), item.getProduct().getName(),
                        item.getProduct().getBarcode(), item.getProduct().isActive(),
                        item.getExpirationDate(), item.getStoreQuantity(), item.getColdRoomQuantity()))
                .toList();
        return new CountResponseDTO(
                count.getId(), count.getCreator().getId(), count.getCreator().getName(),
                count.getCreatedAt(), count.getEditableUntil(), count.canEdit(Instant.now()),
                count.getVersion(), items);
    }
}
