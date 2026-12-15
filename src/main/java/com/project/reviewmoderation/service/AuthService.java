package com.project.reviewmoderation.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.reviewmoderation.dto.Dto.AuthResponse;
import com.project.reviewmoderation.dto.Dto.LoginRequest;
import com.project.reviewmoderation.dto.Dto.RegisterRequest;
import com.project.reviewmoderation.exception.ApiException;
import com.project.reviewmoderation.model.Role;
import com.project.reviewmoderation.model.User;
import com.project.reviewmoderation.repository.UserRepository;
import com.project.reviewmoderation.security.JwtService;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmail(email))
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        User u = new User();
        u.setName(req.name().trim());
        u.setEmail(email);
        u.setPassword(encoder.encode(req.password()));
        u.setRole(Role.USER);                       // never trust a role from the client
        users.save(u);
        return new AuthResponse(jwt.generateToken(email), u.getName(), email, u.getRole());
    }

    public AuthResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        User u = users.findByEmail(email)
            .filter(x -> encoder.matches(req.password(), x.getPassword()))
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return new AuthResponse(jwt.generateToken(email), u.getName(), email, u.getRole());
    }
}
