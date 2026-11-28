package io.github.CaioRibas2003.bk_control.Service.Impl;

import io.github.CaioRibas2003.bk_control.DTO.Request.ProductRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.ProductResponseDTO;
import io.github.CaioRibas2003.bk_control.Exception.ResourceNotFoundException;
import io.github.CaioRibas2003.bk_control.Exception.DuplicateResourceException;
import io.github.CaioRibas2003.bk_control.Model.Product;
import io.github.CaioRibas2003.bk_control.Repository.ProductRepository;
import io.github.CaioRibas2003.bk_control.Service.Interfaces.ProductService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository produtoRepository;

    public ProductServiceImpl(ProductRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Override
    public List<ProductResponseDTO> listarProdutos() {
        return produtoRepository.findByActiveTrue()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    public List<ProductResponseDTO> listarProdutosInativos() {
        return produtoRepository.findByActiveFalse().stream().map(this::toResponseDTO).toList();
    }

    @Override
    public Optional<ProductResponseDTO> buscarPorId(Long id) {
        return produtoRepository.findByIdAndActiveTrue(id)
                .map(this::toResponseDTO);
    }

    @Override
    public ProductResponseDTO salvar(ProductRequestDTO dto) {
        if (produtoRepository.existsByBarcode(dto.barcode())) {
            throw new DuplicateResourceException("Codigo de barras ja cadastrado");
        }
        Product produto = new Product();
        produto.setName(dto.name());
        produto.setBarcode(dto.barcode());
        produto.setPrice(dto.price());
        produto.setActive(true);

        Product novoProduto = produtoRepository.save(produto);

        return toResponseDTO(novoProduto);
    }

    @Override
    public Optional<ProductResponseDTO> atualizar(Long id, ProductRequestDTO dto) {
        if (produtoRepository.existsByBarcodeAndIdNot(dto.barcode(), id)) {
            throw new DuplicateResourceException("Codigo de barras ja cadastrado");
        }
        return produtoRepository.findByIdAndActiveTrue(id)
                .map(produto -> {
                    produto.setName(dto.name());
                    produto.setBarcode(dto.barcode());
                    produto.setPrice(dto.price());

                    Product produtoAtualizado = produtoRepository.save(produto);

                    return toResponseDTO(produtoAtualizado);
                });
    }

    @Override
    public Optional<ProductResponseDTO> reativar(Long id) {
        return produtoRepository.findByIdAndActiveFalse(id).map(produto -> {
            produto.setActive(true);
            produto.setDeletedAt(null);
            return toResponseDTO(produtoRepository.save(produto));
        });
    }

    @Override
    public void deletar(Long id) {
        Product produto = produtoRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto nao encontrado"));

        produto.setActive(false);
        produto.setDeletedAt(LocalDateTime.now());
        produtoRepository.save(produto);
    }

    private ProductResponseDTO toResponseDTO(Product produto) {
        return new ProductResponseDTO(
                produto.getId(),
                produto.getName(),
                produto.getBarcode(),
                produto.getPrice(),
                produto.isActive(),
                produto.getCreatedAt(),
                produto.getUpdatedAt(),
                produto.getDeletedAt()
        );
    }
}
