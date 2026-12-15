package com.project.reviewmoderation.service;



import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.project.reviewmoderation.dto.AuthResponse;
import com.project.reviewmoderation.dto.LoginRequest;
import com.project.reviewmoderation.dto.RegisterRequest;
import com.project.reviewmoderation.model.Role;
import com.project.reviewmoderation.model.User;
import com.project.reviewmoderation.repository.UserRepository;
import com.project.reviewmoderation.security.JwtService;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        // Public registration always creates USER. Never accept a role from the browser.
        User user = users.save(new User(request.name().trim(), email,
            encoder.encode(request.password()), Role.USER));
        return response(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmail(request.email().trim().toLowerCase())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!encoder.matches(request.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return response(user);
    }

    private AuthResponse response(User user) {
        return new AuthResponse(jwtService.generateToken(user), user.getId(),
            user.getName(), user.getEmail(), user.getRole().name());
    }
}
