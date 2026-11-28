package io.github.CaioRibas2003.bk_control.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "replenishments")
@Getter
@NoArgsConstructor
public class Replenishment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creator_id", nullable = false, updatable = false)
    private User creator;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(columnDefinition = "text")
    private String observation;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Version
    private Long version;

    // Alteracoes apenas nos itens tambem precisam incrementar a versao do agregado.
    @Column(nullable = false)
    private long revision;

    @OneToMany(mappedBy = "replenishment", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ReplenishmentItem> items = new ArrayList<>();

    public Replenishment(User creator, Instant createdAt) {
        this.creator = creator;
        this.createdAt = createdAt;
    }

    public void setObservation(String observation) {
        this.observation = observation;
    }

    public void touch() {
        revision++;
    }

    // Exclusao logica: a lista sai das consultas, mas permanece no banco com seus itens.
    public void deactivate() {
        active = false;
        deletedAt = LocalDateTime.now();
        touch();
    }

    public void addItem(ReplenishmentItem item) {
        item.setReplenishment(this);
        items.add(item);
    }

    public void removeItem(ReplenishmentItem item) {
        if (items.remove(item)) {
            item.setReplenishment(null);
        }
    }
}
