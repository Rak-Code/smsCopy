package com.laitusneo.eschool.serviceImpl;

import com.laitusneo.eschool.dto.CreateSchoolAdminRequest;
import com.laitusneo.eschool.dto.UpdateSchoolAdminRequest;
import com.laitusneo.eschool.dto.SchoolAdminResponse;
import com.laitusneo.eschool.entity.School;
import com.laitusneo.eschool.entity.User;
import com.laitusneo.eschool.repository.SchoolRepository;
import com.laitusneo.eschool.repository.UserRepository;
import com.laitusneo.eschool.service.SchoolAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SchoolAdminServiceImpl implements SchoolAdminService {

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private SchoolRepository schoolRepository;

    @Autowired
    private DataSource dataSource;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generate a secure random salt for password hashing
     */
    private String generateSalt() {
        byte[] saltBytes = new byte[32]; // 256 bits
        secureRandom.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    /**
     * Generate custom user ID using database function
     */
    private String generateCustomUserId() {
        try (Connection connection = dataSource.getConnection()) {
            String sql = "SELECT generate_custom_id_simple('USER', 'USR', 6)";
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString(1);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate custom user ID", e);
        }
        throw new RuntimeException("Failed to generate custom user ID");
    }

    @Override
    public String createSchoolAdmin(CreateSchoolAdminRequest request) {
        // Validate school exists
        School school = schoolRepository.findById(request.getSchoolId()).orElse(null);
        if (school == null) {
            return "School not found!";
        }

        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            return "Username already exists!";
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return "Email already exists!";
        }

        try {
            // Create User entity
            User user = User.builder()
                    .userId(generateCustomUserId())
                    .schoolId(request.getSchoolId())
                    .username(request.getUsername())
                    .email(request.getEmail())
                    .passwordHash(passwordEncoder.encode(request.getPassword()))
                    .salt(generateSalt())
                    .role(User.Role.SCHOOL_ADMIN)
                    .status(User.Status.ACTIVE)
                    .failedLoginAttempts(0)
                    .mustChangePassword(false)
                    .twoFactorEnabled(false)
                    .passwordChangedAt(LocalDateTime.now())
                    .build();

            // Save user
            userRepository.save(user);

            // No UserProfile persistence per requirements

            return "School Admin created successfully! Username: " + request.getUsername();

        } catch (Exception e) {
            throw new RuntimeException("Failed to create school admin: " + e.getMessage(), e);
        }
    }

    @Override
    public List<SchoolAdminResponse> getSchoolAdminsBySchool(String schoolId) {
        List<User> schoolAdmins = userRepository.findBySchoolIdAndRole(schoolId, User.Role.SCHOOL_ADMIN);
        return schoolAdmins.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public SchoolAdminResponse getSchoolAdminById(String userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null || !user.getRole().equals(User.Role.SCHOOL_ADMIN)) {
            return null;
        }
        return convertToResponse(user);
    }

    @Override
    public String updateSchoolAdmin(String userId, UpdateSchoolAdminRequest request) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null || !user.getRole().equals(User.Role.SCHOOL_ADMIN)) {
            return "School Admin not found!";
        }

        try {
            // Update user fields
            boolean userUpdated = false;

            if (request.getEmail() != null && !request.getEmail().isEmpty()) {
                if (!request.getEmail().equals(user.getEmail()) &&
                        userRepository.existsByEmail(request.getEmail())) {
                    return "Email already exists!";
                }
                user.setEmail(request.getEmail());
                userUpdated = true;
            }

            if (request.getPassword() != null && !request.getPassword().isEmpty()) {
                user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
                user.setSalt(generateSalt());
                user.setPasswordChangedAt(LocalDateTime.now());
                userUpdated = true;
            }

            if (userUpdated) {
                userRepository.save(user);
            }

            // No UserProfile updates per requirements

            return "School Admin updated successfully!";

        } catch (Exception e) {
            throw new RuntimeException("Failed to update school admin: " + e.getMessage(), e);
        }
    }

    @Override
    public String updateSchoolAdminStatus(String userId, String status) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null || !user.getRole().equals(User.Role.SCHOOL_ADMIN)) {
            return "School Admin not found!";
        }

        try {
            User.Status newStatus = User.Status.valueOf(status.toUpperCase());
            user.setStatus(newStatus);
            userRepository.save(user);
            return "School Admin status updated successfully!";
        } catch (IllegalArgumentException e) {
            return "Invalid status provided!";
        } catch (Exception e) {
            throw new RuntimeException("Failed to update school admin status: " + e.getMessage(), e);
        }
    }

    @Override
    public String deleteSchoolAdmin(String userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null || !user.getRole().equals(User.Role.SCHOOL_ADMIN)) {
            return "School Admin not found!";
        }

        try {
            // Delete user
            userRepository.delete(user);
            return "School Admin deleted successfully!";

        } catch (Exception e) {
            throw new RuntimeException("Failed to delete school admin: " + e.getMessage(), e);
        }
    }

    @Override
    public List<SchoolAdminResponse> getAllSchoolAdmins() {
        List<User> schoolAdmins = userRepository.findAllSchoolAdminsOrderByCreatedAt();
        return schoolAdmins.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<SchoolAdminResponse> searchSchoolAdmins(String schoolId, String searchTerm) {
        List<User> schoolAdmins;
        if (schoolId != null && !schoolId.isEmpty()) {
            schoolAdmins = userRepository.searchSchoolAdminsBySchoolId(schoolId, searchTerm);
        } else {
            // Search across all schools - you might want to implement this query
            schoolAdmins = userRepository.findAllSchoolAdminsOrderByCreatedAt()
                    .stream()
                    .filter(user -> user.getUsername().toLowerCase().contains(searchTerm.toLowerCase()) ||
                            user.getEmail().toLowerCase().contains(searchTerm.toLowerCase()))
                    .collect(Collectors.toList());
        }

        return schoolAdmins.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public SchoolAdminStats getSchoolAdminStats(String schoolId) {
        long total = userRepository.countBySchoolIdAndRole(schoolId, User.Role.SCHOOL_ADMIN);
        long active = userRepository.countBySchoolIdAndRoleAndStatus(schoolId, User.Role.SCHOOL_ADMIN, User.Status.ACTIVE);
        long inactive = userRepository.countBySchoolIdAndRoleAndStatus(schoolId, User.Role.SCHOOL_ADMIN, User.Status.INACTIVE);
        long suspended = userRepository.countBySchoolIdAndRoleAndStatus(schoolId, User.Role.SCHOOL_ADMIN, User.Status.SUSPENDED);
        long pending = userRepository.countBySchoolIdAndRoleAndStatus(schoolId, User.Role.SCHOOL_ADMIN, User.Status.PENDING_VERIFICATION);

        return new SchoolAdminStats(total, active, inactive, suspended, pending);
    }

    @Override
    public User findSchoolAdminByUsername(String username) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user != null && user.getRole().equals(User.Role.SCHOOL_ADMIN)) {
            return user;
        }
        return null;
    }

    @Override
    public User validateSchoolAdminLogin(String username, String password) {
        User user = userRepository.findByUsernameAndStatus(username, User.Status.ACTIVE).orElse(null);

        if (user != null && user.getRole().equals(User.Role.SCHOOL_ADMIN)) {
            if (passwordEncoder.matches(password, user.getPasswordHash())) {
                // Update last login
                userRepository.updateLastLogin(username, LocalDateTime.now());
                return user;
            }
        }
        return null;
    }

    /**
     * Convert User entity to SchoolAdminResponse DTO
     */
    private SchoolAdminResponse convertToResponse(User user) {
        SchoolAdminResponse response = new SchoolAdminResponse();
        response.setUserId(user.getUserId());
        response.setSchoolId(user.getSchoolId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setStatus(user.getStatus().name());
        response.setLastLogin(user.getLastLogin());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());

        // Get school name
        School school = schoolRepository.findById(user.getSchoolId()).orElse(null);
        if (school != null) {
            response.setSchoolName(school.getName());
        }

        // No UserProfile lookup per requirements

        return response;
    }
}