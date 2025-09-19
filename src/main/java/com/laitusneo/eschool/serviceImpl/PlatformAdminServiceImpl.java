package com.laitusneo.eschool.serviceImpl;


import com.laitusneo.eschool.dto.LoginRequest;
import com.laitusneo.eschool.dto.RegisterRequest;
import com.laitusneo.eschool.dto.UpdatePlatformAdminRequest;
import com.laitusneo.eschool.entity.PlatformAdmin;
import com.laitusneo.eschool.repository.PlatformAdminRepository;
import com.laitusneo.eschool.service.PlatformAdminService;
import com.laitusneo.eschool.user.Role;
import com.laitusneo.eschool.util.JwtUtil;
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

@Service
@Transactional
public class PlatformAdminServiceImpl implements PlatformAdminService {

    @Autowired
    private PlatformAdminRepository platformAdminRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private DataSource dataSource;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generate a secure random salt for password hashing
     * @return Base64 encoded salt string
     */
    private String generateSalt() {
        byte[] saltBytes = new byte[32]; // 256 bits
        secureRandom.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    /**
     * Generate custom admin ID using database function
     * @return Custom admin ID (e.g., ADM001, ADM002, etc.)
     */
    private String generateCustomAdminId() {
        try (Connection connection = dataSource.getConnection()) {
            String sql = "SELECT generate_custom_id_simple('PLATFORM_ADMIN', 'ADM', 3)";
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString(1);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate custom admin ID", e);
        }
        throw new RuntimeException("Failed to generate custom admin ID");
    }

    @Override
    public String register(RegisterRequest request) {
        if (platformAdminRepository.existsByUsername(request.getUsername())) {
            return "Username already exists!";
        }
        if (platformAdminRepository.existsByEmail(request.getEmail())) {
            return "Email already exists!";
        }

        PlatformAdmin admin = new PlatformAdmin();
        admin.setAdminId(generateCustomAdminId()); // Generate custom ID in service layer
        admin.setUsername(request.getUsername());
        admin.setEmail(request.getEmail());
        admin.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        admin.setSalt(generateSalt()); // Generate and set salt
        admin.setFirstName(request.getFirstName());
        admin.setLastName(request.getLastName());

        // Set default values
        Role assignedRole = (request.getRole() != null) ? request.getRole() : Role.PLATFORM_ADMIN;
        
        // Check if trying to create SUPER_ADMIN when one already exists
        if (assignedRole == Role.SUPER_ADMIN && platformAdminRepository.existsByRole(Role.SUPER_ADMIN)) {
            return "Super Admin already exists! Only one Super Admin is allowed.";
        }
        
        admin.setRole(assignedRole);
        admin.setStatus(PlatformAdmin.Status.ACTIVE);

        platformAdminRepository.save(admin);
        return "Platform Admin registered successfully!";
    }

    @Override
    public String login(LoginRequest request) {
        PlatformAdmin admin = platformAdminRepository.findByUsernameAndStatus(
                        request.getUsername(), PlatformAdmin.Status.ACTIVE)
                .orElse(null);

        if (admin == null) {
            return "Invalid username or password!";
        }

        if (!passwordEncoder.matches(request.getPassword(), admin.getPasswordHash())) {
            return "Invalid username or password!";
        }

        // Update last login
        platformAdminRepository.updateLastLogin(admin.getUsername(), LocalDateTime.now());

        // Generate JWT with admin ID and role
        return jwtUtil.generateToken(admin.getUsername(), admin.getRole().toString());
    }

    @Override
    public PlatformAdmin findByUsername(String username) {
        return platformAdminRepository.findByUsername(username).orElse(null);
    }

    @Override
    public String updatePlatformAdmin(String username, UpdatePlatformAdminRequest request) {
        PlatformAdmin admin = platformAdminRepository.findByUsername(username).orElse(null);

        if (admin == null) {
            return "Platform Admin not found!";
        }

        // Update email if provided and check for duplicates
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (!request.getEmail().equals(admin.getEmail()) && platformAdminRepository.existsByEmail(request.getEmail())) {
                return "Email already exists!";
            }
            admin.setEmail(request.getEmail());
        }

        // Update other fields if provided
        if (request.getFirstName() != null && !request.getFirstName().isEmpty()) {
            admin.setFirstName(request.getFirstName());
        }

        if (request.getLastName() != null && !request.getLastName().isEmpty()) {
            admin.setLastName(request.getLastName());
        }

        // Update password if provided
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            admin.setPasswordHash(passwordEncoder.encode(request.getPassword()));
            admin.setSalt(generateSalt()); // Generate new salt for new password
        }

        platformAdminRepository.save(admin);
        return "Platform Admin updated successfully!";
    }

    @Override
    public String deletePlatformAdmin(String username) {
        PlatformAdmin admin = platformAdminRepository.findByUsername(username).orElse(null);

        if (admin == null) {
            return "Platform Admin not found!";
        }

        platformAdminRepository.delete(admin);
        return "Platform Admin deleted successfully!";
    }
}
