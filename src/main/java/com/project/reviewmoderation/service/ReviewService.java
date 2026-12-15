package com.project.reviewmoderation.service;

import java.time.Instant;
import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.project.reviewmoderation.dto.Dto.ReviewRequest;
import com.project.reviewmoderation.dto.Dto.ReviewResponse;
import com.project.reviewmoderation.exception.ApiException;
import com.project.reviewmoderation.model.Review;
import com.project.reviewmoderation.model.ReviewStatus;
import com.project.reviewmoderation.model.User;
import com.project.reviewmoderation.repository.ReviewRepository;
import com.project.reviewmoderation.repository.UserRepository;

@Service
public class ReviewService {
    private final ReviewRepository reviews;
    private final UserRepository users;

    public ReviewService(ReviewRepository reviews, UserRepository users) {
        this.reviews = reviews;
        this.users = users;
    }

    public ReviewResponse submit(String email, ReviewRequest req) {
        User u = users.findByEmail(email)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        String itemKey = req.itemName().trim().toLowerCase();

        // CRITICAL BUSINESS RULE: layer 1 - explicit database check
        if (reviews.existsByUserIdAndItemKey(u.getId(), itemKey))
            throw new ApiException(HttpStatus.CONFLICT, "You have already reviewed this item");

        Review r = new Review();
        r.setUserId(u.getId());
        r.setUserName(u.getName());
        r.setUserEmail(u.getEmail());
        r.setItemName(req.itemName().trim());
        r.setItemKey(itemKey);
        r.setRating(req.rating());
        r.setComment(req.comment().trim());
        r.setStatus(ReviewStatus.PENDING);
        try {
            return ReviewResponse.from(reviews.save(r));
        } catch (DuplicateKeyException e) {          // layer 2 - unique index (race condition)
            throw new ApiException(HttpStatus.CONFLICT, "You have already reviewed this item");
        }
    }

    public List<ReviewResponse> myReviews(String email) {
        User u = users.findByEmail(email)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        return reviews.findByUserIdOrderByCreatedAtDesc(u.getId()).stream().map(ReviewResponse::from).toList();
    }

    public List<ReviewResponse> all(String status) {
        List<Review> list = (status == null || status.isBlank())
            ? reviews.findAllByOrderByCreatedAtDesc()
            : reviews.findByStatusOrderByCreatedAtDesc(parse(status));
        return list.stream().map(ReviewResponse::from).toList();
    }

    public ReviewResponse moderate(String id, ReviewStatus decision, String moderatorEmail) {
        Review r = reviews.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Review not found"));
        if (r.getStatus() != ReviewStatus.PENDING)
            throw new ApiException(HttpStatus.CONFLICT, "Review is already " + r.getStatus());
        r.setStatus(decision);
        r.setReviewedBy(moderatorEmail);
        r.setReviewedAt(Instant.now());
        return ReviewResponse.from(reviews.save(r));
    }

    private ReviewStatus parse(String s) {
        try { return ReviewStatus.valueOf(s.toUpperCase()); }
        catch (IllegalArgumentException e) { throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid status"); }
    }
}
