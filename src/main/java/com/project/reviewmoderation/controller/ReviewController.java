package com.project.reviewmoderation.controller;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.project.reviewmoderation.dto.ReviewRequest;
import com.project.reviewmoderation.model.Review;
import com.project.reviewmoderation.model.User;
import com.project.reviewmoderation.repository.UserRepository;
import com.project.reviewmoderation.service.ReviewService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;
    private final UserRepository users;
    public ReviewController(ReviewService reviewService, UserRepository users) {
        this.reviewService = reviewService;
        this.users = users;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Review submit(@Valid @RequestBody ReviewRequest request, Authentication authentication) {
        User user = currentUser(authentication);
        return reviewService.submit(user, request);
    }

    @GetMapping("/mine")
    public List<Review> mine(Authentication authentication) {
        return reviewService.mine(currentUser(authentication).getId());
    }

    private User currentUser(Authentication authentication) {
        return users.findById(authentication.getName())
            .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "User no longer exists"));
    }
}
