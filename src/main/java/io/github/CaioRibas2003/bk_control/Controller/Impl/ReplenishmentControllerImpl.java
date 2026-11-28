package io.github.CaioRibas2003.bk_control.Controller.Impl;

import io.github.CaioRibas2003.bk_control.Controller.Interfaces.ReplenishmentController;
import io.github.CaioRibas2003.bk_control.DTO.Request.ReplenishmentMarkRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.ReplenishmentRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.ReplenishmentResponseDTO;
import io.github.CaioRibas2003.bk_control.Service.Interfaces.ReplenishmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.security.Principal;
import java.util.List;

@RestController
public class ReplenishmentControllerImpl implements ReplenishmentController {

    private final ReplenishmentService replenishmentService;

    public ReplenishmentControllerImpl(ReplenishmentService replenishmentService) {
        this.replenishmentService = replenishmentService;
    }

    @Override
    public ResponseEntity<List<ReplenishmentResponseDTO>> list() {
        return ResponseEntity.ok(replenishmentService.list());
    }

    @Override
    public ResponseEntity<ReplenishmentResponseDTO> find(Long id) {
        return ResponseEntity.ok(replenishmentService.find(id));
    }

    @Override
    public ResponseEntity<ReplenishmentResponseDTO> create(ReplenishmentRequestDTO dto, Principal principal) {
        ReplenishmentResponseDTO replenishment = replenishmentService.create(dto, principal.getName());
        return ResponseEntity.created(URI.create("/replenishments/" + replenishment.id())).body(replenishment);
    }

    @Override
    public ResponseEntity<ReplenishmentResponseDTO> update(Long id, ReplenishmentRequestDTO dto) {
        return ResponseEntity.ok(replenishmentService.update(id, dto));
    }

    @Override
    public ResponseEntity<ReplenishmentResponseDTO> markItem(Long id, Long itemId, ReplenishmentMarkRequestDTO dto) {
        return ResponseEntity.ok(replenishmentService.markItem(id, itemId, dto));
    }

    @Override
    public ResponseEntity<Void> delete(Long id, Long version) {
        replenishmentService.delete(id, version);
        return ResponseEntity.noContent().build();
    }
}
