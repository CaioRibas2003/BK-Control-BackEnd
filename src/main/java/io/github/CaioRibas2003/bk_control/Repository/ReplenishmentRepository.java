package io.github.CaioRibas2003.bk_control.Repository;

import io.github.CaioRibas2003.bk_control.Model.Replenishment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReplenishmentRepository extends JpaRepository<Replenishment, Long> {

    List<Replenishment> findAllByActiveTrueOrderByCreatedAtDescIdDesc();

    Optional<Replenishment> findByIdAndActiveTrue(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Replenishment r where r.id = :id and r.active = true")
    Optional<Replenishment> findForUpdate(@Param("id") Long id);
}
