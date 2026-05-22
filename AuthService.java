package com.edugrade.service;

import com.edugrade.model.StudentProfile;
import com.edugrade.model.User;
import com.edugrade.repository.StudentProfileRepository;
import com.edugrade.repository.UserRepository;
import com.edugrade.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * AuthService — handles user registration and login.
 *
 * Responsibilities:
 *  - Validate registration input
 *  - Hash passwords with BCrypt before saving
 *  - Authenticate login credentials
 *  - Generate and return JWT tokens
 */
@Service
public class AuthService {

    @Autowired private UserRepository           userRepository;
    @Autowired private StudentProfileRepository studentProfileRepository;
    @Autowired private PasswordEncoder          passwordEncoder;
    @Autowired private AuthenticationManager    authenticationManager;
    @Autowired private JwtUtils                 jwtUtils;

    // ── Register ──────────────────────────────────────

    /**
     * Register a new user (admin or student).
     *
     * @param name       full name
     * @param email      unique email address
     * @param rawPassword plain-text password (will be BCrypt hashed)
     * @param role       ADMIN or STUDENT
     * @param className  class/grade (only for students, e.g. "10-A")
     * @return           map with JWT token and user info
     */
    @Transactional
    public Map<String, Object> register(
            String name,
            String email,
            String rawPassword,
            User.Role role,
            String className
    ) {
        // Guard: email must be unique
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered: " + email);
        }

        // Build and save the User entity
        User user = User.builder()
                .name(name)
                .email(email)
                .password(passwordEncoder.encode(rawPassword))  // BCrypt hash
                .role(role)
                .build();
        userRepository.save(user);

        // If registering as a student, also create their StudentProfile
        if (role == User.Role.STUDENT) {
            StudentProfile profile = StudentProfile.builder()
                    .user(user)
                    .className(className != null ? className : "Unassigned")
                    .build();
            studentProfileRepository.save(profile);
        }

        // Generate JWT for immediate login after registration
        String token = jwtUtils.generateTokenFromEmail(email);

        return Map.of(
                "token",  token,
                "type",   "Bearer",
                "id",     user.getId(),
                "name",   user.getName(),
                "email",  user.getEmail(),
                "role",   user.getRole().name()
        );
    }

    // ── Login ─────────────────────────────────────────

    /**
     * Authenticate a user and return a JWT.
     *
     * Spring Security's AuthenticationManager handles:
     *  - Loading the user from DB via UserDetailsService
     *  - Comparing the provided password against the stored BCrypt hash
     *  - Throwing BadCredentialsException if they don't match
     *
     * @param email       user's email
     * @param rawPassword plain-text password from the login form
     * @return            map with JWT token and user info
     */
    public Map<String, Object> login(String email, String rawPassword) {
        // Throws AuthenticationException if credentials are wrong
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, rawPassword)
        );

        // Store in security context for the duration of this request
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Generate JWT
        String token = jwtUtils.generateToken(authentication);

        // Load the full User to return their info
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found after authentication"));

        return Map.of(
                "token",  token,
                "type",   "Bearer",
                "id",     user.getId(),
                "name",   user.getName(),
                "email",  user.getEmail(),
                "role",   user.getRole().name()
        );
    }
}
