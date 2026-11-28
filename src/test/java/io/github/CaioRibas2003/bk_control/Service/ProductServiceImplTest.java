package io.github.CaioRibas2003.bk_control.Service;

import io.github.CaioRibas2003.bk_control.DTO.Request.ProductRequestDTO;
import io.github.CaioRibas2003.bk_control.Exception.DuplicateResourceException;
import io.github.CaioRibas2003.bk_control.Model.Product;
import io.github.CaioRibas2003.bk_control.Repository.ProductRepository;
import io.github.CaioRibas2003.bk_control.Service.Impl.ProductServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {
    @Mock ProductRepository repository;

    @Test
    void rejeitaCodigoDeBarrasDuplicado() {
        var dto = new ProductRequestDTO("Produto", "789123", new BigDecimal("10.00"));
        when(repository.existsByBarcode("789123")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> new ProductServiceImpl(repository).salvar(dto));
    }

    @Test
    void reativaProdutoInativo() {
        Product produto = new Product();
        produto.setId(1L);
        produto.setName("Produto");
        produto.setBarcode("789123");
        produto.setPrice(new BigDecimal("10.00"));
        produto.setActive(false);
        produto.setDeletedAt(LocalDateTime.now());
        when(repository.findByIdAndActiveFalse(1L)).thenReturn(Optional.of(produto));
        when(repository.save(produto)).thenReturn(produto);

        var response = new ProductServiceImpl(repository).reativar(1L).orElseThrow();

        assertTrue(response.active());
        assertNull(response.deletedAt());
    }
}
