package io.github.CaioRibas2003.bk_control.Controller.Interfaces;

import io.github.CaioRibas2003.bk_control.DTO.Request.ReplenishmentMarkRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.ReplenishmentRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.ReplenishmentResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

@Tag(name = "Reposicoes", description = "Operacoes para listas de reposicao compartilhadas")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/replenishments")
public interface ReplenishmentController {

    @Operation(summary = "Listar listas de reposicao", description = "Retorna todas as listas com seus itens")
    @ApiResponse(responseCode = "200", description = "Listas retornadas com sucesso")
    @GetMapping
    ResponseEntity<List<ReplenishmentResponseDTO>> list();

    @Operation(summary = "Buscar lista de reposicao por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista encontrada"),
            @ApiResponse(responseCode = "404", description = "Lista nao encontrada")
    })
    @GetMapping("/{id}")
    ResponseEntity<ReplenishmentResponseDTO> find(@PathVariable Long id);

    @Operation(summary = "Criar lista de reposicao", description = "Aceita somente produtos ativos")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Lista criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos ou produto inativo")
    })
    @PostMapping
    ResponseEntity<ReplenishmentResponseDTO> create(@RequestBody @Valid ReplenishmentRequestDTO dto,
                                                    Principal principal);

    @Operation(summary = "Atualizar lista de reposicao",
            description = "Recebe a lista completa de itens. Novos itens aceitam somente produtos ativos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos ou produto inativo"),
            @ApiResponse(responseCode = "404", description = "Lista nao encontrada"),
            @ApiResponse(responseCode = "409", description = "Lista alterada por outro colaborador")
    })
    @PutMapping("/{id}")
    ResponseEntity<ReplenishmentResponseDTO> update(@PathVariable Long id,
                                                    @RequestBody @Valid ReplenishmentRequestDTO dto);

    @Operation(summary = "Marcar ou desmarcar item como reposto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Marcacao salva com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos ou item de outra lista"),
            @ApiResponse(responseCode = "404", description = "Lista nao encontrada"),
            @ApiResponse(responseCode = "409", description = "Lista alterada por outro colaborador")
    })
    @PatchMapping("/{id}/items/{itemId}")
    ResponseEntity<ReplenishmentResponseDTO> markItem(@PathVariable Long id, @PathVariable Long itemId,
                                                      @RequestBody @Valid ReplenishmentMarkRequestDTO dto);

    @Operation(summary = "Excluir lista de reposicao", description = "Inativa a lista (exclusao logica); ela deixa de ser exibida, mas permanece no banco")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Lista excluida com sucesso"),
            @ApiResponse(responseCode = "404", description = "Lista nao encontrada"),
            @ApiResponse(responseCode = "409", description = "Lista alterada por outro colaborador")
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id, @RequestParam Long version);
}
