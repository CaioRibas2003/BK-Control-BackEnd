package io.github.CaioRibas2003.bk_control.Controller.Interfaces;

import io.github.CaioRibas2003.bk_control.DTO.Request.UserRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.UserUpdateRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.UserResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Tag(name = "Usuarios", description = "Operacoes para cadastro e manutencao de usuarios")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/users")
public interface UserController {

    @Operation(summary = "Listar usuarios", description = "Retorna todos os usuarios ativos")
    @ApiResponse(responseCode = "200", description = "Usuarios retornados com sucesso")
    @GetMapping
    ResponseEntity<List<UserResponseDTO>> listarUsuarios();

    @Operation(summary = "Listar usuarios inativos", description = "Retorna todos os usuarios que foram inativados")
    @ApiResponse(responseCode = "200", description = "Usuarios inativos retornados com sucesso")
    @GetMapping("/inactive")
    ResponseEntity<List<UserResponseDTO>> listarUsuariosInativos();

    @Operation(summary = "Buscar usuario por ID", description = "Retorna um usuario ativo pelo identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    })
    @GetMapping("/{id}")
    ResponseEntity<UserResponseDTO> buscarPorId(@PathVariable Long id);

    @Operation(summary = "Criar usuario", description = "Cadastra um novo usuario. Apenas administradores podem executar.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "403", description = "Usuario sem permissao")
    })
    @PostMapping
    ResponseEntity<UserResponseDTO> salvar(@RequestBody @Valid UserRequestDTO dto);

    @Operation(summary = "Atualizar usuario", description = "Atualiza dados, perfil e opcionalmente a senha de um usuario ativo")
    @PutMapping("/{id}")
    ResponseEntity<UserResponseDTO> atualizar(@PathVariable Long id, @RequestBody @Valid UserUpdateRequestDTO dto);

    @Operation(summary = "Reativar usuario", description = "Reativa um usuario previamente inativado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario reativado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Usuario inativo nao encontrado")
    })
    @PatchMapping("/{id}/reactivate")
    ResponseEntity<UserResponseDTO> reativar(@PathVariable Long id);

    @Operation(summary = "Inativar usuario", description = "Executa soft delete em um usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuario inativado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deletar(@PathVariable Long id);
}
