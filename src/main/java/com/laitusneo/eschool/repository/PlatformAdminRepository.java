package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.PlatformAdmin;
import com.laitusneo.eschool.user.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PlatformAdminRepository extends JpaRepository<PlatformAdmin, String> {

    Optional<PlatformAdmin> findByUsername(String username);

    Optional<PlatformAdmin> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<PlatformAdmin> findByUsernameAndStatus(String username, PlatformAdmin.Status status);

    // Ensure single SUPER_ADMIN
    boolean existsByRole(Role role);
    long countByRole(Role role);

    // For custom ID generation (e.g., ADM0001, ADM0002)
    Optional<PlatformAdmin> findTopByAdminIdStartingWithOrderByAdminIdDesc(String prefix);

    @Modifying
    @Query("UPDATE PlatformAdmin p SET p.lastLogin = :lastLogin WHERE p.username = :username")
    void updateLastLogin(@Param("username") String username, @Param("lastLogin") LocalDateTime lastLogin);
}