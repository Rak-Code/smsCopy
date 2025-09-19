package com.laitusneo.eschool.controller;

import com.laitusneo.eschool.dto.LoginRequest;
import com.laitusneo.eschool.dto.RegisterRequest;
import com.laitusneo.eschool.dto.UpdatePlatformAdminRequest;
import com.laitusneo.eschool.entity.User;
import com.laitusneo.eschool.service.PlatformAdminService;
import com.laitusneo.eschool.service.SchoolAdminService;
import com.laitusneo.eschool.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private PlatformAdminService platformAdminService;

    @Autowired
    private SchoolAdminService schoolAdminService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        String result = platformAdminService.register(request);

        if (result.contains("successfully")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        // First try platform admin login
        String platformResult = platformAdminService.login(request);

        if (!platformResult.contains("Invalid")) {
            // Platform admin login successful
            return ResponseEntity.ok(new LoginResponse(platformResult, "Login successful", "PLATFORM_ADMIN"));
        }

        // Try school admin login
        User schoolAdmin = schoolAdminService.validateSchoolAdminLogin(request.getUsername(), request.getPassword());
        if (schoolAdmin != null) {
            // Generate JWT with school admin details
            String token = jwtUtil.generateTokenWithSchoolId(
                    schoolAdmin.getUsername(),
                    schoolAdmin.getRole().toString(),
                    schoolAdmin.getSchoolId(),
                    schoolAdmin.getUserId()
            );
            return ResponseEntity.ok(new LoginResponse(token, "Login successful", "SCHOOL_ADMIN"));
        }

        // Both login attempts failed
        return ResponseEntity.badRequest().body(new LoginResponse(null, "Invalid username or password!", null));
    }

    @PostMapping("/school-admin/login")
    public ResponseEntity<LoginResponse> schoolAdminLogin(@RequestBody LoginRequest request) {
        User schoolAdmin = schoolAdminService.validateSchoolAdminLogin(request.getUsername(), request.getPassword());

        if (schoolAdmin != null) {
            // Generate JWT with school admin details
            String token = jwtUtil.generateTokenWithSchoolId(
                    schoolAdmin.getUsername(),
                    schoolAdmin.getRole().toString(),
                    schoolAdmin.getSchoolId(),
                    schoolAdmin.getUserId()
            );
            return ResponseEntity.ok(new LoginResponse(token, "School Admin login successful", "SCHOOL_ADMIN"));
        } else {
            return ResponseEntity.badRequest().body(new LoginResponse(null, "Invalid username or password!", null));
        }
    }

    @PutMapping("/admin/{username}")
    public ResponseEntity<String> updatePlatformAdmin(
            @PathVariable String username,
            @RequestBody UpdatePlatformAdminRequest request) {
        String result = platformAdminService.updatePlatformAdmin(username, request);

        if (result.contains("successfully")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    @DeleteMapping("/admin/{username}")
    public ResponseEntity<String> deletePlatformAdmin(@PathVariable String username) {
        String result = platformAdminService.deletePlatformAdmin(username);

        if (result.contains("successfully")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout() {
        // In a stateless JWT system, logout is handled on the client side
        // by removing the token from client storage
        return ResponseEntity.ok(new ApiResponse(true, "Logout successful", null));
    }

    @PostMapping("/validate-token")
    public ResponseEntity<TokenValidationResponse> validateToken(@RequestBody TokenValidationRequest request) {
        try {
            boolean isValid = jwtUtil.validateToken(request.getToken());
            if (isValid) {
                String username = jwtUtil.extractUsername(request.getToken());
                String role = jwtUtil.extractClaim(request.getToken(), claims -> claims.get("role", String.class));
                String schoolId = jwtUtil.extractClaim(request.getToken(), claims -> claims.get("schoolId", String.class));

                return ResponseEntity.ok(new TokenValidationResponse(true, username, role, schoolId));
            } else {
                return ResponseEntity.badRequest().body(new TokenValidationResponse(false, null, null, null));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new TokenValidationResponse(false, null, null, null));
        }
    }

    // Response classes
    public static class LoginResponse {
        private String token;
        private String message;
        private String userType; // PLATFORM_ADMIN or SCHOOL_ADMIN

        public LoginResponse(String token, String message, String userType) {
            this.token = token;
            this.message = message;
            this.userType = userType;
        }

        // Getters and setters
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getUserType() { return userType; }
        public void setUserType(String userType) { this.userType = userType; }
    }

    public static class ApiResponse {
        private boolean success;
        private String message;
        private Object data;

        public ApiResponse(boolean success, String message, Object data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
    }

    public static class TokenValidationRequest {
        private String token;

        public TokenValidationRequest() {}
        public TokenValidationRequest(String token) { this.token = token; }

        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }

    public static class TokenValidationResponse {
        private boolean valid;
        private String username;
        private String role;
        private String schoolId;

        public TokenValidationResponse(boolean valid, String username, String role, String schoolId) {
            this.valid = valid;
            this.username = username;
            this.role = role;
            this.schoolId = schoolId;
        }

        // Getters and setters
        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getSchoolId() { return schoolId; }
        public void setSchoolId(String schoolId) { this.schoolId = schoolId; }
    }
}