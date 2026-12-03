package com.portfolio.mentorship_platform.repository;

import com.portfolio.mentorship_platform.entity.Role;
import com.portfolio.mentorship_platform.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminUserRepository extends JpaRepository<User, Long> {

    // Delegate to UserRepository where possible; this provides admin-specific
    // queries
    Page<User> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<User> findAllByRoleOrderByCreatedAtDesc(Role role, Pageable pageable);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);
}
