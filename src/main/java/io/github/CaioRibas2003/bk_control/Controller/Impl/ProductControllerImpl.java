package io.github.CaioRibas2003.bk_control.Controller.Impl;

import io.github.CaioRibas2003.bk_control.Controller.Interfaces.ProductController;
import io.github.CaioRibas2003.bk_control.DTO.Request.ProductRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.ProductResponseDTO;
import io.github.CaioRibas2003.bk_control.Service.Interfaces.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
public class ProductControllerImpl implements ProductController {

    private final ProductService produtoService;

    public ProductControllerImpl(ProductService produtoService) {
        this.produtoService = produtoService;
    }

    @Override
    public ResponseEntity<List<ProductResponseDTO>> listarProdutos() {
        return ResponseEntity.ok(produtoService.listarProdutos());
    }

    @Override
    public ResponseEntity<List<ProductResponseDTO>> listarProdutosInativos() {
        return ResponseEntity.ok(produtoService.listarProdutosInativos());
    }

    @Override
    public ResponseEntity<ProductResponseDTO> buscarPorId(Long id) {
        return produtoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound()
                        .build());
    }

    @Override
    public ResponseEntity<ProductResponseDTO> salvar(ProductRequestDTO dto) {
        ProductResponseDTO produto = produtoService.salvar(dto);

        URI location = URI.create("/products/" + produto.id());

        return ResponseEntity.created(location).body(produto);
    }

    @Override
    public ResponseEntity<ProductResponseDTO> atualizar(Long id, ProductRequestDTO dto) {
        return produtoService.atualizar(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound()
                        .build());
    }

    @Override
    public ResponseEntity<ProductResponseDTO> reativar(Long id) {
        return produtoService.reativar(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Void> deletar(Long id) {
        produtoService.deletar(id);
        return ResponseEntity.noContent()
                .build();
    }
}
