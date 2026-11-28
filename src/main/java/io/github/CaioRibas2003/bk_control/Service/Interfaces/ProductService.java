package io.github.CaioRibas2003.bk_control.Service.Interfaces;

import io.github.CaioRibas2003.bk_control.DTO.Request.ProductRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.ProductResponseDTO;

import java.util.List;
import java.util.Optional;

public interface ProductService {

    List<ProductResponseDTO> listarProdutos();

    List<ProductResponseDTO> listarProdutosInativos();

    Optional<ProductResponseDTO> buscarPorId(Long id);

    ProductResponseDTO salvar(ProductRequestDTO dto);

    Optional<ProductResponseDTO> atualizar(Long id, ProductRequestDTO dto);

    Optional<ProductResponseDTO> reativar(Long id);

    void deletar(Long id);
}
