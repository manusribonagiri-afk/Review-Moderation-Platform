package com.project.reviewmoderation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.project.reviewmoderation.dto.Dto.ReviewRequest;
import com.project.reviewmoderation.dto.Dto.ReviewResponse;
import com.project.reviewmoderation.model.ReviewStatus;
import com.project.reviewmoderation.service.ReviewService;

import jakarta.validation.Valid;

@RequestMapping("/api")
@RestController
public class ReviewController {
    private final ReviewService service;

    public ReviewController(ReviewService service) { this.service = service; }

    // ---- USER ----
    @PostMapping("/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse submit(@Valid @RequestBody ReviewRequest req, Authentication a) {
        return service.submit(a.getName(), req);
    }

    @GetMapping("/reviews/my")
    public List<ReviewResponse> mine(Authentication a) { return service.myReviews(a.getName()); }

    // ---- MODERATOR ----
    @GetMapping("/moderator/reviews")
    public List<ReviewResponse> all(@RequestParam(required = false) String status) { return service.all(status); }

    @PatchMapping("/moderator/reviews/{id}/approve")
    public ReviewResponse approve(@PathVariable String id, Authentication a) {
        return service.moderate(id, ReviewStatus.APPROVED, a.getName());
    }

    @PatchMapping("/moderator/reviews/{id}/reject")
    public ReviewResponse reject(@PathVariable String id, Authentication a) {
        return service.moderate(id, ReviewStatus.REJECTED, a.getName());
    }
}
