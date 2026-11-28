package io.github.CaioRibas2003.bk_control.Repository;
import io.github.CaioRibas2003.bk_control.Model.Count;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface CountRepository extends JpaRepository<Count,Long> {
 List<Count> findAllByOrderByCreatedAtDescIdDesc();
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from Count c where c.id=:id")
 Optional<Count> findForUpdate(@Param("id") Long id);
}
