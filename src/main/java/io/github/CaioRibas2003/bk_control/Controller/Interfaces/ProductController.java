package io.github.CaioRibas2003.bk_control.Controller.Interfaces;

import io.github.CaioRibas2003.bk_control.DTO.Request.ProductRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.ProductResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Tag(name = "Produtos", description = "Operacoes para cadastro e manutencao de produtos")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/products")
public interface ProductController {

    @Operation(summary = "Listar produtos", description = "Retorna todos os produtos cadastrados")
    @ApiResponse(responseCode = "200", description = "Produtos retornados com sucesso")
    @GetMapping
    ResponseEntity<List<ProductResponseDTO>> listarProdutos();

    @Operation(summary = "Listar produtos inativos")
    @GetMapping("/inactive")
    ResponseEntity<List<ProductResponseDTO>> listarProdutosInativos();

    @Operation(summary = "Buscar produto por ID", description = "Retorna um produto a partir do seu identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produto encontrado"),
            @ApiResponse(responseCode = "404", description = "Produto nao encontrado", content = @Content)
    })
    @GetMapping("/{id}")
    ResponseEntity<ProductResponseDTO> buscarPorId(@PathVariable Long id);

    @Operation(summary = "Criar produto", description = "Cadastra um novo produto")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Produto criado com sucesso",
                    content = @Content(schema = @Schema(implementation = ProductResponseDTO.class))
            ),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content)
    })
    @PostMapping
    ResponseEntity<ProductResponseDTO> salvar(@RequestBody @Valid ProductRequestDTO dto);

    @Operation(summary = "Atualizar produto", description = "Atualiza todos os dados de um produto existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produto atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Produto nao encontrado", content = @Content)
    })
    @PutMapping("/{id}")
    ResponseEntity<ProductResponseDTO> atualizar(@PathVariable Long id, @RequestBody @Valid ProductRequestDTO dto);

    @Operation(summary = "Reativar produto")
    @PatchMapping("/{id}/reactivate")
    ResponseEntity<ProductResponseDTO> reativar(@PathVariable Long id);

    @Operation(summary = "Excluir produto", description = "Inativa um produto a partir do seu identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produto inativado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Produto nao encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deletar(@PathVariable Long id);
}
