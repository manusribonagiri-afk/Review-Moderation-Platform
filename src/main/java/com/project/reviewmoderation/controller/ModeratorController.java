package com.project.reviewmoderation.controller;


import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.reviewmoderation.dto.ModerationRequest;
import com.project.reviewmoderation.model.Review;
import com.project.reviewmoderation.model.ReviewStatus;
import com.project.reviewmoderation.service.ReviewService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/moderator/reviews")
public class ModeratorController {
    private final ReviewService reviewService;
    public ModeratorController(ReviewService reviewService) { this.reviewService = reviewService; }

    @GetMapping
    public List<Review> allReviews() { return reviewService.all(); }

    @PatchMapping("/{id}/approve")
    public Review approve(@PathVariable String id, @RequestBody(required = false) @Valid ModerationRequest request,
                          Authentication auth) {
        return reviewService.moderate(id, auth.getName(), ReviewStatus.APPROVED, request);
    }

    @PatchMapping("/{id}/reject")
    public Review reject(@PathVariable String id, @RequestBody(required = false) @Valid ModerationRequest request,
                         Authentication auth) {
        return reviewService.moderate(id, auth.getName(), ReviewStatus.REJECTED, request);
    }
}
