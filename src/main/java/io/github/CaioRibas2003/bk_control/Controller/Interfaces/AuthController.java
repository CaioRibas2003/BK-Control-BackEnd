package io.github.CaioRibas2003.bk_control.Controller.Interfaces;

import io.github.CaioRibas2003.bk_control.DTO.Request.LoginRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.ChangePasswordRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.LoginResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;

@Tag(name = "Autenticacao", description = "Operacoes de autenticacao")
@RequestMapping("/auth")
public interface AuthController {

    @Operation(summary = "Login", description = "Autentica usuario e retorna token JWT")
    @ApiResponse(responseCode = "200", description = "Login realizado com sucesso")
    @PostMapping("/login")
    ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid LoginRequestDTO dto);

    @Operation(summary = "Trocar senha no primeiro acesso",
            description = "Substitui a senha temporaria criada pelo administrador")
    @ApiResponse(responseCode = "204", description = "Senha alterada com sucesso")
    @PutMapping("/first-access/password")
    ResponseEntity<Void> alterarSenhaPrimeiroAcesso(@RequestBody @Valid ChangePasswordRequestDTO dto);
}
