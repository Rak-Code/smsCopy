package com.laitusneo.eschool.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    // Use a secure random key - in production, store this securely
    private final Key SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    // Token expiration time - 24 hours
    private final long JWT_EXPIRATION = 24 * 60 * 60 * 1000; // 24 hours in milliseconds

    /**
     * Generate token for platform admin
     */
    public String generateToken(String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("userType", "PLATFORM_ADMIN");
        return createToken(claims, username);
    }

    /**
     * Generate token for school admin with school ID
     */
    public String generateTokenWithSchoolId(String username, String role, String schoolId, String userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("schoolId", schoolId);
        claims.put("userId", userId);
        claims.put("userType", "SCHOOL_ADMIN");
        return createToken(claims, username);
    }

    /**
     * Generate token with custom claims
     */
    public String generateTokenWithClaims(String username, Map<String, Object> claims) {
        return createToken(claims, username);
    }

    /**
     * Create JWT token with claims and subject
     */
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + JWT_EXPIRATION))
                .signWith(SECRET_KEY)
                .compact();
    }

    /**
     * Extract username from token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extract expiration date from token
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extract role from token
     */
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    /**
     * Extract school ID from token
     */
    public String extractSchoolId(String token) {
        return extractClaim(token, claims -> claims.get("schoolId", String.class));
    }

    /**
     * Extract user ID from token
     */
    public String extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("userId", String.class));
    }

    /**
     * Extract user type from token
     */
    public String extractUserType(String token) {
        return extractClaim(token, claims -> claims.get("userType", String.class));
    }

    /**
     * Extract specific claim from token
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extract all claims from token
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Check if token is expired
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Validate token against username
     */
    public Boolean validateToken(String token, String username) {
        final String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }

    /**
     * Validate token without username check
     */
    public Boolean validateToken(String token) {
        try {
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if user has required role
     */
    public Boolean hasRole(String token, String requiredRole) {
        try {
            String role = extractRole(token);
            return role != null && role.equals(requiredRole);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if user has any of the required roles
     */
    public Boolean hasAnyRole(String token, String... requiredRoles) {
        try {
            String userRole = extractRole(token);
            if (userRole == null) return false;

            for (String role : requiredRoles) {
                if (userRole.equals(role)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get token info for debugging/logging
     */
    public Map<String, Object> getTokenInfo(String token) {
        try {
            Claims claims = extractAllClaims(token);
            Map<String, Object> tokenInfo = new HashMap<>();
            tokenInfo.put("username", claims.getSubject());
            tokenInfo.put("role", claims.get("role"));
            tokenInfo.put("schoolId", claims.get("schoolId"));
            tokenInfo.put("userId", claims.get("userId"));
            tokenInfo.put("userType", claims.get("userType"));
            tokenInfo.put("issuedAt", claims.getIssuedAt());
            tokenInfo.put("expiration", claims.getExpiration());
            tokenInfo.put("isExpired", isTokenExpired(token));
            return tokenInfo;
        } catch (Exception e) {
            Map<String, Object> errorInfo = new HashMap<>();
            errorInfo.put("error", "Invalid token");
            errorInfo.put("message", e.getMessage());
            return errorInfo;
        }
    }

    /**
     * Refresh token - generate new token with same claims but extended expiration
     */
    public String refreshToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            String username = claims.getSubject();

            // Create new claims map excluding default claims
            Map<String, Object> newClaims = new HashMap<>();
            claims.forEach((key, value) -> {
                if (!"sub".equals(key) && !"iat".equals(key) && !"exp".equals(key)) {
                    newClaims.put(key, value);
                }
            });

            return createToken(newClaims, username);
        } catch (Exception e) {
            throw new RuntimeException("Failed to refresh token", e);
        }
    }

    /**
     * Get remaining time before token expiration (in milliseconds)
     */
    public Long getTokenRemainingTime(String token) {
        try {
            Date expiration = extractExpiration(token);
            return expiration.getTime() - System.currentTimeMillis();
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * Check if token will expire within given minutes
     */
    public Boolean willExpireWithin(String token, int minutes) {
        try {
            Long remainingTime = getTokenRemainingTime(token);
            return remainingTime != null && remainingTime < (minutes * 60 * 1000);
        } catch (Exception e) {
            return true; // If we can't determine, assume it will expire
        }
    }
}

