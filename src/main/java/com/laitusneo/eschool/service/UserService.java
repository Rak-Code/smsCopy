package com.laitusneo.eschool.service;

import com.laitusneo.eschool.entity.User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface UserService {

    /**
     * Authenticate school admin and generate JWT token
     *
     * @param username the username
     * @param password the password
     * @return authentication response with token if successful
     */
    Map<String, Object> authenticateSchoolAdmin(String username, String password);

    /**
     * Validate JWT token
     *
     * @param token the JWT token to validate
     * @return validation response
     */
    Map<String, Object> validateToken(String token);

    /**
     * Get user profile information
     *
     * @param username the username
     * @return user profile response
     */
    Map<String, Object> getUserProfile(String username);

    /**
     * Get all school admins for a specific school
     *
     * @param schoolId the school ID
     * @return list of school admins
     */
    List<User> getSchoolAdminsBySchoolId(String schoolId);

    /**
     * Get active school admins for a specific school
     *
     * @param schoolId the school ID
     * @return list of active school admins
     */
    List<User> getActiveSchoolAdminsBySchoolId(String schoolId);

    /**
     * Update user status
     *
     * @param userId the user ID
     * @param status the new status
     */
    void updateUserStatus(String userId, User.Status status);

    /**
     * Find user by username
     *
     * @param username the username
     * @return optional user
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by email
     *
     * @param username the email
     * @return optional user
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if username exists
     *
     * @param username the username to check
     * @return true if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists
     *
     * @param email the email to check
     * @return true if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Get user count by school and role
     *
     * @param schoolId the school ID
     * @param role the user role
     * @return count of users
     */
    long countBySchoolIdAndRole(String schoolId, User.Role role);

    /**
     * Get user count by school, role and status
     *
     * @param schoolId the school ID
     * @param role the user role
     * @param status the user status
     * @return count of users
     */
    long countBySchoolIdAndRoleAndStatus(String schoolId, User.Role role, User.Status status);

    /**
     * Search school admins by school ID and search term
     *
     * @param schoolId the school ID
     * @param searchTerm the search term
     * @return list of matching school admins
     */
    List<User> searchSchoolAdminsBySchoolId(String schoolId, String searchTerm);

    /**
     * Get school admin status statistics by school ID
     *
     * @param schoolId the school ID
     * @return list of status statistics
     */
    List<Object[]> getSchoolAdminStatusStatsBySchoolId(String schoolId);
}