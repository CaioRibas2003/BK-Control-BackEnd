package io.github.CaioRibas2003.bk_control.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "replenishment_items")
@Getter
@NoArgsConstructor
public class ReplenishmentItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "replenishment_id", nullable = false, updatable = false)
    private Replenishment replenishment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    private Product product;

    private Double quantity;

    @Column(nullable = false)
    private boolean replenished;

    public ReplenishmentItem(Product product, Double quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    void setReplenishment(Replenishment replenishment) {
        this.replenishment = replenishment;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public void setReplenished(boolean replenished) {
        this.replenished = replenished;
    }
}
