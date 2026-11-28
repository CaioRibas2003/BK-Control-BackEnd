package io.github.CaioRibas2003.bk_control.Service.Interfaces;

import io.github.CaioRibas2003.bk_control.DTO.Request.UserRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.UserUpdateRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.UserResponseDTO;

import java.util.List;
import java.util.Optional;

public interface UserService {

    List<UserResponseDTO> listarUsuarios();

    List<UserResponseDTO> listarUsuariosInativos();

    Optional<UserResponseDTO> buscarPorId(Long id);

    UserResponseDTO salvar(UserRequestDTO dto);

    Optional<UserResponseDTO> atualizar(Long id, UserUpdateRequestDTO dto);

    Optional<UserResponseDTO> reativar(Long id);

    void deletar(Long id);
}
