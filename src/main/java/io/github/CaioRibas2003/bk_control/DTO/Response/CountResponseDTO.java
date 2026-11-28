package io.github.CaioRibas2003.bk_control.DTO.Response;
import java.time.Instant;
import java.util.List;
public record CountResponseDTO(Long id,Long creatorId,String creatorName,Instant createdAt,Instant editableUntil,boolean editable,Long version,List<CountItemResponseDTO> items) {}
