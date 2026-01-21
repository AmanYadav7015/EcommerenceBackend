package com.prithviraj.ecommerce.service;

import com.prithviraj.ecommerce.dto.RegisterRequest;
import com.prithviraj.ecommerce.exception.BadRequestException;
import com.prithviraj.ecommerce.model.User;
import com.prithviraj.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new BadRequestException("Username already exists");
        }

        String role = (req.getRole() == null || req.getRole().isBlank()) ? "ROLE_USER" : req.getRole();

        User user = User.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(role)
                .createdAt(Instant.now())
                .build();

        return userRepository.save(user);
    }
}
