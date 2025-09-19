package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;



@Repository
public interface UserRepository extends JpaRepository<User, String> {

    // Find users by various criteria
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameAndStatus(String username, User.Status status);

    Optional<User> findByEmailAndStatus(String email, User.Status status);

    // Find school admins
    List<User> findBySchoolIdAndRole(String schoolId, User.Role role);

    List<User> findBySchoolIdAndRoleAndStatus(String schoolId, User.Role role, User.Status status);

    List<User> findByRoleAndStatus(User.Role role, User.Status status);

    // Check existence
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsernameAndSchoolId(String username, String schoolId);

    boolean existsByEmailAndSchoolId(String email, String schoolId);

    // Count queries
    @Query("SELECT COUNT(u) FROM User u WHERE u.schoolId = :schoolId AND u.role = :role")
    long countBySchoolIdAndRole(@Param("schoolId") String schoolId, @Param("role") User.Role role);

    @Query("SELECT COUNT(u) FROM User u WHERE u.schoolId = :schoolId AND u.role = :role AND u.status = :status")
    long countBySchoolIdAndRoleAndStatus(@Param("schoolId") String schoolId,
                                         @Param("role") User.Role role,
                                         @Param("status") User.Status status);

    // Custom queries for school admins
    @Query("SELECT u FROM User u WHERE u.role = 'SCHOOL_ADMIN' ORDER BY u.createdAt DESC")
    List<User> findAllSchoolAdminsOrderByCreatedAt();

    @Query("SELECT u FROM User u WHERE u.schoolId = :schoolId AND u.role = 'SCHOOL_ADMIN' AND u.status = 'ACTIVE' ORDER BY u.createdAt DESC")
    List<User> findActiveSchoolAdminsBySchoolId(@Param("schoolId") String schoolId);

    // Update queries
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.lastLogin = :lastLogin WHERE u.username = :username")
    void updateLastLogin(@Param("username") String username, @Param("lastLogin") LocalDateTime lastLogin);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.status = :status WHERE u.userId = :userId")
    void updateUserStatus(@Param("userId") String userId, @Param("status") User.Status status);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.failedLoginAttempts = :attempts, u.lastFailedLogin = :lastFailedLogin WHERE u.username = :username")
    void updateFailedLoginAttempts(@Param("username") String username,
                                   @Param("attempts") Integer attempts,
                                   @Param("lastFailedLogin") LocalDateTime lastFailedLogin);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.passwordHash = :passwordHash, u.salt = :salt, u.passwordChangedAt = :passwordChangedAt WHERE u.userId = :userId")
    void updatePassword(@Param("userId") String userId,
                        @Param("passwordHash") String passwordHash,
                        @Param("salt") String salt,
                        @Param("passwordChangedAt") LocalDateTime passwordChangedAt);

    // Email verification
    Optional<User> findByEmailVerificationToken(String token);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.emailVerificationToken = null, u.emailVerifiedAt = :verifiedAt WHERE u.userId = :userId")
    void markEmailAsVerified(@Param("userId") String userId, @Param("verifiedAt") LocalDateTime verifiedAt);

    // Password reset
    Optional<User> findByPasswordResetToken(String token);

    @Query("SELECT u FROM User u WHERE u.passwordResetToken = :token AND u.passwordResetExpires > :currentTime")
    Optional<User> findByValidPasswordResetToken(@Param("token") String token, @Param("currentTime") LocalDateTime currentTime);

    // Search functionality
    @Query("SELECT u FROM User u WHERE u.schoolId = :schoolId AND u.role = 'SCHOOL_ADMIN' AND " +
            "(LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<User> searchSchoolAdminsBySchoolId(@Param("schoolId") String schoolId, @Param("searchTerm") String searchTerm);

    // Statistics queries
    @Query("SELECT u.status, COUNT(u) FROM User u WHERE u.schoolId = :schoolId AND u.role = 'SCHOOL_ADMIN' GROUP BY u.status")
    List<Object[]> getSchoolAdminStatusStatsBySchoolId(@Param("schoolId") String schoolId);
}