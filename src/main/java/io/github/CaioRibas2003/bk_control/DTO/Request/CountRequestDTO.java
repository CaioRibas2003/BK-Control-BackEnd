package io.github.CaioRibas2003.bk_control.DTO.Request;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
public record CountRequestDTO(@NotEmpty List<@NotNull @Valid CountItemRequestDTO> items, @PositiveOrZero Long version) {}
