package com.aiinterview.backend.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aiinterview.backend.dto.LoginRequest;
import com.aiinterview.backend.dto.LoginResponse;
import com.aiinterview.backend.dto.RegisterRequest;
import com.aiinterview.backend.dto.UserResponse;
import com.aiinterview.backend.entity.Role;
import com.aiinterview.backend.entity.User;
import com.aiinterview.backend.exception.EmailAlreadyUsedException;
import com.aiinterview.backend.exception.InvalidCredentialsException;
import com.aiinterview.backend.repository.RoleRepository;
import com.aiinterview.backend.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException("Email already registered");
        }

        Role studentRole = roleRepository.findByName("STUDENT")
                .orElseThrow(() -> new IllegalStateException("STUDENT role is missing in the database"));

        String hash = passwordEncoder.encode(request.password());
        User saved = userRepository.save(
                new User(request.fullName().trim(), email, hash, studentRole));

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        // Same message for unknown email and wrong password, so attackers cannot tell which emails exist.
        User user = userRepository.findByEmail(email)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        String token = jwtService.generateToken(user.getEmail(), user.getRole().getName());
        return new LoginResponse(token, toResponse(user));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getFullName(),
                user.getEmail(), user.getRole().getName());
    }
}