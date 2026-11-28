package io.github.CaioRibas2003.bk_control.Service.Interfaces;

import io.github.CaioRibas2003.bk_control.DTO.Request.ReplenishmentMarkRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.ReplenishmentRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.ReplenishmentResponseDTO;

import java.util.List;

public interface ReplenishmentService {

    List<ReplenishmentResponseDTO> list();

    ReplenishmentResponseDTO find(Long id);

    ReplenishmentResponseDTO create(ReplenishmentRequestDTO dto, String email);

    ReplenishmentResponseDTO update(Long id, ReplenishmentRequestDTO dto);

    ReplenishmentResponseDTO markItem(Long id, Long itemId, ReplenishmentMarkRequestDTO dto);

    void delete(Long id, Long version);
}
