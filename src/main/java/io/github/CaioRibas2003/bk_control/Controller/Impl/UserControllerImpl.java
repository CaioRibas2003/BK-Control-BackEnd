package io.github.CaioRibas2003.bk_control.Controller.Impl;

import io.github.CaioRibas2003.bk_control.Controller.Interfaces.UserController;
import io.github.CaioRibas2003.bk_control.DTO.Request.UserRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.UserUpdateRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.UserResponseDTO;
import io.github.CaioRibas2003.bk_control.Service.Interfaces.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
public class UserControllerImpl implements UserController {

    private final UserService userService;

    public UserControllerImpl(UserService userService) {
        this.userService = userService;
    }

    @Override
    public ResponseEntity<List<UserResponseDTO>> listarUsuarios() {
        return ResponseEntity.ok(userService.listarUsuarios());
    }

    @Override
    public ResponseEntity<List<UserResponseDTO>> listarUsuariosInativos() {
        return ResponseEntity.ok(userService.listarUsuariosInativos());
    }

    @Override
    public ResponseEntity<UserResponseDTO> buscarPorId(Long id) {
        return userService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<UserResponseDTO> salvar(UserRequestDTO dto) {
        UserResponseDTO user = userService.salvar(dto);
        URI location = URI.create("/users/" + user.id());

        return ResponseEntity.created(location).body(user);
    }

    @Override
    public ResponseEntity<UserResponseDTO> atualizar(Long id, UserUpdateRequestDTO dto) {
        return userService.atualizar(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<UserResponseDTO> reativar(Long id) {
        return userService.reativar(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Void> deletar(Long id) {
        userService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
