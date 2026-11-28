package io.github.CaioRibas2003.bk_control.Repository;

import io.github.CaioRibas2003.bk_control.Model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();

    List<Product> findByActiveFalse();

    Optional<Product> findByIdAndActiveTrue(Long id);

    Optional<Product> findByIdAndActiveFalse(Long id);

    boolean existsByBarcode(String barcode);

    boolean existsByBarcodeAndIdNot(String barcode, Long id);
}

