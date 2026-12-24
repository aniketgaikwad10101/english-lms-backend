
package com.lms.service;

import com.lms.dto.ChangePasswordRequest;
import com.lms.dto.LoginRequest;
import com.lms.dto.LoginResponse;
import com.lms.dto.RegisterRequest;
import com.lms.entity.User;
import com.lms.exception.BusinessException;
import com.lms.exception.ResourceNotFoundException;
import com.lms.repository.UserRepository;
import com.lms.security.JwtService;
 

import jakarta.transaction.Transactional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    // Register a new user
    public User register(RegisterRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(
                    "Email already registered"
            );
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(email);

        // Encode password before storing it
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setPhone(request.getPhone());

        // Public registration always creates a student
        user.setRole("STUDENT");

        User savedUser = userRepository.save(user);

        emailService.sendWelcomeEmail(
                savedUser.getName(),
                savedUser.getEmail()
        );

        return savedUser;
    }

    // Login an existing user
    public LoginResponse login(LoginRequest request) {

        String email = normalizeEmail(request.getEmail());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BusinessException(
                                "Invalid email or password"
                        )
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new BusinessException(
                    "Invalid email or password"
            );
        }

        UserDetails userDetails =
                org.springframework.security.core.userdetails.User
                        .withUsername(user.getEmail())
                        .password(user.getPassword())
                        .roles(normalizeRole(user.getRole()))
                        .build();

        String token = jwtService.generateToken(userDetails);

        return new LoginResponse(
                "Login successful",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                token
        );
    }

    // Change the current user's password
    @Transactional
    public void changePassword(
            String email,
            ChangePasswordRequest request) {

        String normalizedEmail = normalizeEmail(email);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        // Verify current password
        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword())) {

            throw new BusinessException(
                    "Current password is incorrect"
            );
        }

        // Prevent reusing the current password
        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword())) {

            throw new BusinessException(
                    "New password must be different from current password"
            );
        }

        // Store only the encoded new password
        user.setPassword(
                passwordEncoder.encode(request.getNewPassword())
        );

        userRepository.save(user);

        emailService.sendPasswordChangeEmail(
                user.getName(),
                user.getEmail()
        );
    }

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new BusinessException(
                    "Email is required"
            );
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeRole(String role) {

        if (role == null || role.isBlank()) {
            throw new BusinessException(
                    "User role is missing"
            );
        }

        String normalizedRole = role.trim().toUpperCase(Locale.ROOT);

        if (normalizedRole.startsWith("ROLE_")) {
            normalizedRole = normalizedRole.substring(5);
        }

        return normalizedRole;
    }
}
