package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.dto.enums.Role;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByUsernameAndDeletedAtIsNull(String username);
    Optional<User> findByIdAndDeletedAtIsNull(Long id);

    List<User> findAllByDeletedAtIsNull();
    List<User> findByRoleAndIsActive(Role role, Boolean isActive);
    List<User> findByRoleAndIsActiveAndDeletedAtIsNull(Role role, Boolean isActive);
    List<User> findByRole(Role role);
    List<User> findByRoleAndDeletedAtIsNull(Role role);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsernameAndIdNot(String username, Long id);
    boolean existsByEmailAndIdNot(String email, Long id);
    long countByDeletedAtIsNull();
}
