package io.github.CaioRibas2003.bk_control.Controller.Impl;

import io.github.CaioRibas2003.bk_control.Controller.Interfaces.AuthController;
import io.github.CaioRibas2003.bk_control.DTO.Request.LoginRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.ChangePasswordRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.LoginResponseDTO;
import io.github.CaioRibas2003.bk_control.Service.Interfaces.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthControllerImpl implements AuthController {

    private final AuthService authService;

    public AuthControllerImpl(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public ResponseEntity<LoginResponseDTO> login(LoginRequestDTO dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

    @Override
    public ResponseEntity<Void> alterarSenhaPrimeiroAcesso(ChangePasswordRequestDTO dto) {
        authService.alterarSenhaPrimeiroAcesso(dto);
        return ResponseEntity.noContent().build();
    }
}
