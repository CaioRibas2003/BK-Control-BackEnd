package io.github.CaioRibas2003.bk_control.DTO.Request;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record CountItemRequestDTO(
 @Positive Long id,
 @NotNull @Positive Long productId,
 @NotNull LocalDate expirationDate,
 @NotNull @Min(0) Integer storeQuantity,
 @NotNull @Min(0) Integer coldRoomQuantity) {}
