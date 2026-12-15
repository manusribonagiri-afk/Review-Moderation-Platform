package com.project.reviewmoderation.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.project.reviewmoderation.dto.Dto.AuthResponse;
import com.project.reviewmoderation.dto.Dto.LoginRequest;
import com.project.reviewmoderation.dto.Dto.RegisterRequest;
import com.project.reviewmoderation.exception.ApiException;
import com.project.reviewmoderation.repository.UserRepository;
import com.project.reviewmoderation.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    private final UserRepository users;

    public AuthController(AuthService auth, UserRepository users) {
        this.auth = auth;
        this.users = users;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) { return auth.register(req); }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) { return auth.login(req); }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication a) {
        var u = users.findByEmail(a.getName())
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        return Map.of("name", u.getName(), "email", u.getEmail(), "role", u.getRole());
    }
}
