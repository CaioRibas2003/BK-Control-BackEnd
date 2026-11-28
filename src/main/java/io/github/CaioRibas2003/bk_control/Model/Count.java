package io.github.CaioRibas2003.bk_control.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "counts")
@Getter
@NoArgsConstructor
public class Count {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creator_id", nullable = false, updatable = false)
    private User creator;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    private Long version;

    @Column(nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "count", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<CountItem> items = new ArrayList<>();

    public Count(User creator, Instant createdAt) {
        this.creator = creator;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public Instant getEditableUntil() {
        return createdAt.plus(Duration.ofHours(72));
    }

    public boolean canEdit(Instant now) {
        return now.isBefore(getEditableUntil());
    }

    public void touch(Instant now) {
        this.updatedAt = now;
    }

    public void addItem(CountItem item) {
        item.setCount(this);
        items.add(item);
    }

    public void removeItem(CountItem item) {
        if (items.remove(item)) {
            item.setCount(null);
        }
    }
}
