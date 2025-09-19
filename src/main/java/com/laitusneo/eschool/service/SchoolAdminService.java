package com.laitusneo.eschool.service;

import com.laitusneo.eschool.dto.CreateSchoolAdminRequest;
import com.laitusneo.eschool.dto.UpdateSchoolAdminRequest;
import com.laitusneo.eschool.dto.SchoolAdminResponse;
import com.laitusneo.eschool.entity.User;

import java.util.List;

public interface SchoolAdminService {

    /**
     * Create a new school admin
     * @param request The school admin creation request
     * @return Success/failure message
     */
    String createSchoolAdmin(CreateSchoolAdminRequest request);

    /**
     * Get all school admins for a specific school
     * @param schoolId The school ID
     * @return List of school admin responses
     */
    List<SchoolAdminResponse> getSchoolAdminsBySchool(String schoolId);

    /**
     * Get a specific school admin by user ID
     * @param userId The user ID
     * @return School admin response or null if not found
     */
    SchoolAdminResponse getSchoolAdminById(String userId);

    /**
     * Update a school admin's information
     * @param userId The user ID
     * @param request The update request
     * @return Success/failure message
     */
    String updateSchoolAdmin(String userId, UpdateSchoolAdminRequest request);

    /**
     * Update a school admin's status
     * @param userId The user ID
     * @param status The new status
     * @return Success/failure message
     */
    String updateSchoolAdminStatus(String userId, String status);

    /**
     * Delete a school admin
     * @param userId The user ID
     * @return Success/failure message
     */
    String deleteSchoolAdmin(String userId);

    /**
     * Get all school admins across all schools
     * @return List of all school admin responses
     */
    List<SchoolAdminResponse> getAllSchoolAdmins();

    /**
     * Search school admins by various criteria
     * @param schoolId The school ID (optional)
     * @param searchTerm The search term
     * @return List of matching school admin responses
     */
    List<SchoolAdminResponse> searchSchoolAdmins(String schoolId, String searchTerm);

    /**
     * Get school admin statistics for a school
     * @param schoolId The school ID
     * @return Statistics object
     */
    SchoolAdminStats getSchoolAdminStats(String schoolId);

    /**
     * Find school admin by username
     * @param username The username
     * @return User entity or null if not found
     */
    User findSchoolAdminByUsername(String username);

    /**
     * Validate school admin login credentials
     * @param username The username
     * @param password The password
     * @return User entity if valid, null otherwise
     */
    User validateSchoolAdminLogin(String username, String password);

    /**
     * Statistics class for school admin data
     */
    class SchoolAdminStats {
        private long totalSchoolAdmins;
        private long activeSchoolAdmins;
        private long inactiveSchoolAdmins;
        private long suspendedSchoolAdmins;
        private long pendingSchoolAdmins;

        // Constructors
        public SchoolAdminStats() {}

        public SchoolAdminStats(long totalSchoolAdmins, long activeSchoolAdmins,
                                long inactiveSchoolAdmins, long suspendedSchoolAdmins,
                                long pendingSchoolAdmins) {
            this.totalSchoolAdmins = totalSchoolAdmins;
            this.activeSchoolAdmins = activeSchoolAdmins;
            this.inactiveSchoolAdmins = inactiveSchoolAdmins;
            this.suspendedSchoolAdmins = suspendedSchoolAdmins;
            this.pendingSchoolAdmins = pendingSchoolAdmins;
        }

        // Getters and Setters
        public long getTotalSchoolAdmins() { return totalSchoolAdmins; }
        public void setTotalSchoolAdmins(long totalSchoolAdmins) { this.totalSchoolAdmins = totalSchoolAdmins; }

        public long getActiveSchoolAdmins() { return activeSchoolAdmins; }
        public void setActiveSchoolAdmins(long activeSchoolAdmins) { this.activeSchoolAdmins = activeSchoolAdmins; }

        public long getInactiveSchoolAdmins() { return inactiveSchoolAdmins; }
        public void setInactiveSchoolAdmins(long inactiveSchoolAdmins) { this.inactiveSchoolAdmins = inactiveSchoolAdmins; }

        public long getSuspendedSchoolAdmins() { return suspendedSchoolAdmins; }
        public void setSuspendedSchoolAdmins(long suspendedSchoolAdmins) { this.suspendedSchoolAdmins = suspendedSchoolAdmins; }

        public long getPendingSchoolAdmins() { return pendingSchoolAdmins; }
        public void setPendingSchoolAdmins(long pendingSchoolAdmins) { this.pendingSchoolAdmins = pendingSchoolAdmins; }
    }
}