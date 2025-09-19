package com.laitusneo.eschool.config;

import com.laitusneo.eschool.util.JwtUtil;
import com.laitusneo.eschool.service.PlatformAdminService;
import com.laitusneo.eschool.service.UserService;
import com.laitusneo.eschool.entity.PlatformAdmin;
import com.laitusneo.eschool.entity.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PlatformAdminService platformAdminService;

    @Autowired
    @Lazy
    private UserService userService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            try {
                username = jwtUtil.extractUsername(token);
            } catch (Exception e) {
                // Invalid token format
                filterChain.doFilter(request, response);
                return;
            }
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if (jwtUtil.validateToken(token)) {
                String userType = jwtUtil.extractUserType(token);
                String role = jwtUtil.extractRole(token);

                // Handle Platform Admin authentication
                if ("PLATFORM_ADMIN".equals(userType) || userType == null) {
                    PlatformAdmin admin = platformAdminService.findByUsername(username);

                    if (admin != null && admin.getStatus() == PlatformAdmin.Status.ACTIVE) {
                        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                                new SimpleGrantedAuthority("ROLE_" + role)
                        );

                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(username, null, authorities);
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                }
                // Handle School Admin authentication
                else if ("SCHOOL_ADMIN".equals(userType)) {
                    Optional<User> userOptional = userService.findByUsername(username);

                    if (userOptional.isPresent()) {
                        User user = userOptional.get();

                        if (user.isActive() && user.isSchoolAdmin()) {
                            List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                                    new SimpleGrantedAuthority("ROLE_" + role)
                            );

                            UsernamePasswordAuthenticationToken authToken =
                                    new UsernamePasswordAuthenticationToken(username, null, authorities);
                            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                            // Add additional user information to the authentication context
                            // This can be useful for accessing school ID in controllers
                            authToken.setDetails(createAuthenticationDetails(request, user));

                            SecurityContextHolder.getContext().setAuthentication(authToken);
                        }
                    }
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/api/auth/login") ||
                path.startsWith("/api/auth/register") ||
                path.startsWith("/api/auth/school-admin/login") ||
                path.startsWith("/api/auth/validate-token") ||
                path.startsWith("/api/auth/logout") ||
                path.startsWith("/actuator") ||
                path.startsWith("/h2-console") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/swagger-resources") ||
                path.startsWith("/webjars");
    }

    private Object createAuthenticationDetails(HttpServletRequest request, User user) {
        return new SchoolAdminAuthenticationDetails(
                new WebAuthenticationDetailsSource().buildDetails(request),
                user.getSchoolId(),
                user.getUserId()
        );
    }

    // Inner class to hold additional authentication details for school admins
    public static class SchoolAdminAuthenticationDetails {
        private final Object webAuthenticationDetails;
        private final String schoolId;
        private final String userId;

        public SchoolAdminAuthenticationDetails(Object webAuthenticationDetails, String schoolId, String userId) {
            this.webAuthenticationDetails = webAuthenticationDetails;
            this.schoolId = schoolId;
            this.userId = userId;
        }

        public Object getWebAuthenticationDetails() {
            return webAuthenticationDetails;
        }

        public String getSchoolId() {
            return schoolId;
        }

        public String getUserId() {
            return userId;
        }
    }
}