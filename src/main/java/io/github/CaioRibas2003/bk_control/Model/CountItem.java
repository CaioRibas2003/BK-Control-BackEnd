package io.github.CaioRibas2003.bk_control.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "count_items")
@Getter
@NoArgsConstructor
public class CountItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "count_id", nullable = false, updatable = false)
    private Count count;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    private Product product;

    @Column(nullable = false)
    private LocalDate expirationDate;

    @Column(nullable = false)
    private int storeQuantity;

    @Column(nullable = false)
    private int coldRoomQuantity;

    public CountItem(Product product, LocalDate expirationDate, int storeQuantity, int coldRoomQuantity) {
        this.product = product;
        update(expirationDate, storeQuantity, coldRoomQuantity);
    }

    void setCount(Count count) {
        this.count = count;
    }

    public void update(LocalDate expirationDate, int storeQuantity, int coldRoomQuantity) {
        this.expirationDate = expirationDate;
        this.storeQuantity = storeQuantity;
        this.coldRoomQuantity = coldRoomQuantity;
    }
}
