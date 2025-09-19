package com.laitusneo.eschool.serviceImpl;

import com.laitusneo.eschool.entity.User;
import com.laitusneo.eschool.repository.UserRepository;
import com.laitusneo.eschool.service.UserService;
import com.laitusneo.eschool.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCKOUT_DURATION_MINUTES = 30;

    @Override
    public Map<String, Object> authenticateSchoolAdmin(String username, String password) {
        Map<String, Object> response = new HashMap<>();

        // Find user by username
        Optional<User> userOptional = userRepository.findByUsername(username);
        if (!userOptional.isPresent()) {
            response.put("success", false);
            response.put("message", "Invalid username or password");
            return response;
        }

        User user = userOptional.get();

        // Check if user is a school admin
        if (!user.isSchoolAdmin()) {
            response.put("success", false);
            response.put("message", "Access denied. School admin credentials required.");
            return response;
        }

        // Check if account is locked due to failed attempts
        if (isAccountLocked(user)) {
            response.put("success", false);
            response.put("message", "Account is temporarily locked due to multiple failed login attempts. Please try again later.");
            return response;
        }

        // Check if account is active
        if (!user.isActive()) {
            response.put("success", false);
            response.put("message", "Account is not active. Please contact your administrator.");
            return response;
        }

        // Verify password
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            handleFailedLogin(user);
            response.put("success", false);
            response.put("message", "Invalid username or password");
            return response;
        }

        // Reset failed login attempts on successful login
        resetFailedLoginAttempts(user);

        // Update last login
        updateLastLogin(user.getUsername());

        // Generate JWT token for school admin
        String token = jwtUtil.generateTokenWithSchoolId(
                user.getUsername(),
                user.getRole().name(),
                user.getSchoolId(),
                user.getUserId()
        );

        // Prepare successful response
        response.put("success", true);
        response.put("message", "Login successful");
        response.put("token", token);
        response.put("userInfo", buildUserInfo(user));

        return response;
    }

    @Override
    public Map<String, Object> validateToken(String token) {
        Map<String, Object> response = new HashMap<>();

        try {
            if (jwtUtil.validateToken(token)) {
                String username = jwtUtil.extractUsername(token);
                String userType = jwtUtil.extractUserType(token);

                // Additional validation for school admin
                if ("SCHOOL_ADMIN".equals(userType)) {
                    Optional<User> userOptional = userRepository.findByUsername(username);
                    if (userOptional.isPresent() && userOptional.get().isActive()) {
                        response.put("valid", true);
                        response.put("username", username);
                        response.put("userType", userType);
                        response.put("role", jwtUtil.extractRole(token));
                        response.put("schoolId", jwtUtil.extractSchoolId(token));
                        response.put("userId", jwtUtil.extractUserId(token));
                    } else {
                        response.put("valid", false);
                        response.put("message", "User not found or inactive");
                    }
                } else {
                    response.put("valid", true);
                    response.put("username", username);
                    response.put("userType", userType);
                    response.put("role", jwtUtil.extractRole(token));
                }
            } else {
                response.put("valid", false);
                response.put("message", "Invalid or expired token");
            }
        } catch (Exception e) {
            response.put("valid", false);
            response.put("message", "Token validation failed: " + e.getMessage());
        }

        return response;
    }

    @Override
    public Map<String, Object> getUserProfile(String username) {
        Map<String, Object> response = new HashMap<>();

        Optional<User> userOptional = userRepository.findByUsername(username);
        if (!userOptional.isPresent()) {
            response.put("success", false);
            response.put("message", "User not found");
            return response;
        }

        User user = userOptional.get();
        response.put("success", true);
        response.put("userInfo", buildUserInfo(user));

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getSchoolAdminsBySchoolId(String schoolId) {
        return userRepository.findBySchoolIdAndRole(schoolId, User.Role.SCHOOL_ADMIN);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getActiveSchoolAdminsBySchoolId(String schoolId) {
        return userRepository.findBySchoolIdAndRoleAndStatus(schoolId, User.Role.SCHOOL_ADMIN, User.Status.ACTIVE);
    }

    @Override
    public void updateUserStatus(String userId, User.Status status) {
        userRepository.updateUserStatus(userId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public long countBySchoolIdAndRole(String schoolId, User.Role role) {
        return userRepository.countBySchoolIdAndRole(schoolId, role);
    }

    @Override
    @Transactional(readOnly = true)
    public long countBySchoolIdAndRoleAndStatus(String schoolId, User.Role role, User.Status status) {
        return userRepository.countBySchoolIdAndRoleAndStatus(schoolId, role, status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> searchSchoolAdminsBySchoolId(String schoolId, String searchTerm) {
        return userRepository.searchSchoolAdminsBySchoolId(schoolId, searchTerm);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getSchoolAdminStatusStatsBySchoolId(String schoolId) {
        return userRepository.getSchoolAdminStatusStatsBySchoolId(schoolId);
    }

    // Private helper methods

    private boolean isAccountLocked(User user) {
        if (user.getFailedLoginAttempts() >= MAX_FAILED_ATTEMPTS && user.getLastFailedLogin() != null) {
            return user.getLastFailedLogin().plusMinutes(LOCKOUT_DURATION_MINUTES).isAfter(LocalDateTime.now());
        }
        return false;
    }

    private void handleFailedLogin(User user) {
        int attempts = user.getFailedLoginAttempts() != null ? user.getFailedLoginAttempts() + 1 : 1;
        userRepository.updateFailedLoginAttempts(user.getUsername(), attempts, LocalDateTime.now());
    }

    private void resetFailedLoginAttempts(User user) {
        if (user.getFailedLoginAttempts() > 0) {
            userRepository.updateFailedLoginAttempts(user.getUsername(), 0, null);
        }
    }

    private void updateLastLogin(String username) {
        userRepository.updateLastLogin(username, LocalDateTime.now());
    }

    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("userId", user.getUserId());
        userInfo.put("username", user.getUsername());
        userInfo.put("email", user.getEmail());
        userInfo.put("role", user.getRole().name());
        userInfo.put("schoolId", user.getSchoolId());
        userInfo.put("status", user.getStatus().name());
        userInfo.put("lastLogin", user.getLastLogin());
        userInfo.put("emailVerified", user.isEmailVerified());
        userInfo.put("mustChangePassword", user.getMustChangePassword());
        userInfo.put("twoFactorEnabled", user.getTwoFactorEnabled());
        userInfo.put("createdAt", user.getCreatedAt());
        return userInfo;
    }
}