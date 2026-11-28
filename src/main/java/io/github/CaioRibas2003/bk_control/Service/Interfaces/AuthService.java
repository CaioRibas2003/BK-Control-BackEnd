package io.github.CaioRibas2003.bk_control.Service.Interfaces;

import io.github.CaioRibas2003.bk_control.DTO.Request.LoginRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.ChangePasswordRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.LoginResponseDTO;

public interface AuthService {
    LoginResponseDTO login(LoginRequestDTO dto);

    void alterarSenhaPrimeiroAcesso(ChangePasswordRequestDTO dto);
}
