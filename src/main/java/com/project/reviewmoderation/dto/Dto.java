package com.project.reviewmoderation.dto;


import java.time.Instant;

import com.project.reviewmoderation.model.Review;
import com.project.reviewmoderation.model.ReviewStatus;
import com.project.reviewmoderation.model.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class Dto {
    public record RegisterRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, message = "Password must be at least 6 characters") String password) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    public record AuthResponse(String token, String name, String email, Role role) {}

    public record ReviewRequest(
        @NotBlank @Size(max = 100) String itemName,
        @Min(1) @Max(5) int rating,
        @NotBlank @Size(max = 1000) String comment) {}

    public record ReviewResponse(String id, String userName, String userEmail, String itemName,
                                int rating, String comment, ReviewStatus status,
                                Instant createdAt, String reviewedBy, Instant reviewedAt) {
        public static ReviewResponse from(Review r) {
            return new ReviewResponse(r.getId(), r.getUserName(), r.getUserEmail(), r.getItemName(),
                r.getRating(), r.getComment(), r.getStatus(), r.getCreatedAt(), r.getReviewedBy(), r.getReviewedAt());
        }
    }
}
