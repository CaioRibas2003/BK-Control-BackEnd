package io.github.CaioRibas2003.bk_control.Repository;

import io.github.CaioRibas2003.bk_control.Model.User;
import io.github.CaioRibas2003.bk_control.Model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findByActiveTrue();

    List<User> findByActiveFalse();

    Optional<User> findByIdAndActiveTrue(Long id);

    Optional<User> findByIdAndActiveFalse(Long id);

    Optional<User> findByEmailAndActiveTrue(String email);

    boolean existsByEmail(String email);

    boolean existsByCpf(String cpf);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByCpfAndIdNot(String cpf, Long id);

    long countByRoleAndActiveTrue(UserRole role);
}
