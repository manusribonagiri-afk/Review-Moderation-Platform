package com.project.reviewmoderation.service;



import java.time.Instant;
import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.project.reviewmoderation.dto.ModerationRequest;
import com.project.reviewmoderation.dto.ReviewRequest;
import com.project.reviewmoderation.model.Review;
import com.project.reviewmoderation.model.ReviewStatus;
import com.project.reviewmoderation.model.User;
import com.project.reviewmoderation.repository.ReviewRepository;

@Service
public class ReviewService {
    private final ReviewRepository reviews;
    public ReviewService(ReviewRepository reviews) { this.reviews = reviews; }

    public Review submit(User user, ReviewRequest request) {
        String itemName = request.itemName().trim();
        String itemKey = itemName.toLowerCase().replaceAll("\\s+", " ");
        if (reviews.existsByUserIdAndItemKey(user.getId(), itemKey)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "You have already submitted a review for this item");
        }
        Review review = new Review();
        review.setUserId(user.getId());
        review.setUserName(user.getName());
        review.setItemName(itemName);
        review.setItemKey(itemKey);
        review.setRating(request.rating());
        review.setComment(request.comment().trim());
        review.setStatus(ReviewStatus.PENDING);
        try {
            return reviews.save(review);
        } catch (DuplicateKeyException ex) {
            // The unique MongoDB compound index closes the race between simultaneous requests.
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "You have already submitted a review for this item");
        }
    }

    public List<Review> mine(String userId) {
        return reviews.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Review> all() {
        return reviews.findAllByOrderByCreatedAtDesc();
    }

    public Review moderate(String reviewId, String moderatorId, ReviewStatus status,
                           ModerationRequest request) {
        Review review = reviews.findById(reviewId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));
        if (review.getStatus() != ReviewStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending reviews can be moderated");
        }
        review.setStatus(status);
        review.setModeratorId(moderatorId);
        review.setModeratorNote(request == null ? null : request.note());
        review.setUpdatedAt(Instant.now());
        return reviews.save(review);
    }
}