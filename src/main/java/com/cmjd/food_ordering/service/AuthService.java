package com.cmjd.food_ordering.service;

import com.cmjd.food_ordering.dto.AuthResponse;
import com.cmjd.food_ordering.dto.LoginRequest;
import com.cmjd.food_ordering.dto.RegisterRequest;
import com.cmjd.food_ordering.entity.Cart;
import com.cmjd.food_ordering.entity.User;
import com.cmjd.food_ordering.enums.Role;
import com.cmjd.food_ordering.repository.CartRepository;
import com.cmjd.food_ordering.repository.UserRepository;
import com.cmjd.food_ordering.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        User user = userRepository.save(User.builder()
                .name(req.name())
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .role(Role.CUSTOMER)
                .build());

        // Every user gets one cart (One-to-One)
        cartRepository.save(Cart.builder().user(user).build());

        log.info("New user registered: {}", user.getEmail());
        return toResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> {
                    log.warn("Login failed - unknown email: {}", req.email());
                    return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
                });

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            log.warn("Login failed - wrong password for: {}", req.email());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        log.info("User logged in: {}", user.getEmail());
        return toResponse(user);
    }

    private AuthResponse toResponse(User user) {
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, user.getName(), user.getEmail(), user.getRole().name());
    }
}
