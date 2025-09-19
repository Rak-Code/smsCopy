package com.laitusneo.eschool.controller;

import com.laitusneo.eschool.entity.User;
import com.laitusneo.eschool.service.UserService;
import com.laitusneo.eschool.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    

    

    /**
     * Get current user profile
     */
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getUserProfile(HttpServletRequest request) {
        try {
            String token = extractTokenFromRequest(request);
            if (token == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Authorization token not found"));
            }

            String username = jwtUtil.extractUsername(token);
            Map<String, Object> response = userService.getUserProfile(username);


            if ((Boolean) response.get("success")) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to get user profile: " + e.getMessage()));
        }
    }

    /**
     * Refresh JWT Token
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<Map<String, Object>> refreshToken(HttpServletRequest request) {
        try {
            String token = extractTokenFromRequest(request);
            if (token == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Authorization token not found"));
            }

            // Validate current token
            if (!jwtUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Invalid or expired token"));
            }

            // Generate new token
            String newToken = jwtUtil.refreshToken(token);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Token refreshed successfully");
            response.put("token", newToken);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Token refresh failed: " + e.getMessage()));
        }
    }

    

    /**
     * Get token information (for debugging)
     */
    @GetMapping("/token-info")
    public ResponseEntity<Map<String, Object>> getTokenInfo(HttpServletRequest request) {
        try {
            String token = extractTokenFromRequest(request);
            if (token == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Authorization token not found"));
            }

            Map<String, Object> tokenInfo = jwtUtil.getTokenInfo(token);
            return ResponseEntity.ok(tokenInfo);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to get token info: " + e.getMessage()));
        }
    }

    /**
     * Get school admins by school ID (accessible by platform admins and school admins of the same school)
     */
    @GetMapping("/school-admins/school/{schoolId}")
    public ResponseEntity<Map<String, Object>> getSchoolAdminsBySchoolId(
            @PathVariable String schoolId,
            HttpServletRequest request) {
        try {
            String token = extractTokenFromRequest(request);
            if (token == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Authorization token not found"));
            }

            // Check if user has access to this school's data
            String userType = jwtUtil.extractUserType(token);
            if ("SCHOOL_ADMIN".equals(userType)) {
                String userSchoolId = jwtUtil.extractSchoolId(token);
                if (!schoolId.equals(userSchoolId)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(createErrorResponse("Access denied. You can only view your own school's data."));
                }
            }

            List<User> schoolAdmins = userService.getActiveSchoolAdminsBySchoolId(schoolId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("schoolId", schoolId);
            response.put("schoolAdmins", schoolAdmins);
            response.put("count", schoolAdmins.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to get school admins: " + e.getMessage()));
        }
    }

    /**
     * Check if username exists
     */
    @GetMapping("/check-username/{username}")
    public ResponseEntity<Map<String, Object>> checkUsername(@PathVariable String username) {
        try {
            Optional<User> user = userService.findByUsername(username);

            Map<String, Object> response = new HashMap<>();
            response.put("exists", user.isPresent());
            response.put("username", username);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to check username: " + e.getMessage()));
        }
    }

    // Private helper methods

    private String extractTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }

    private Map<String, Object> createSuccessResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        if (data != null) {
            response.put("data", data);
        }
        return response;
    }
}