package io.github.CaioRibas2003.bk_control.Controller.Interfaces;
import io.github.CaioRibas2003.bk_control.DTO.Request.CountRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.CountResponseDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.security.Principal;
import java.util.List;
@RequestMapping("/counts") @Tag(name="Contagens") @SecurityRequirement(name="bearerAuth")
public interface CountController {
 @GetMapping ResponseEntity<List<CountResponseDTO>> list();
 @GetMapping("/{id}") ResponseEntity<CountResponseDTO> find(@PathVariable Long id);
 @PostMapping ResponseEntity<CountResponseDTO> create(@RequestBody @Valid CountRequestDTO dto,Principal principal);
 @PutMapping("/{id}") ResponseEntity<CountResponseDTO> update(@PathVariable Long id,@RequestBody @Valid CountRequestDTO dto);
}
