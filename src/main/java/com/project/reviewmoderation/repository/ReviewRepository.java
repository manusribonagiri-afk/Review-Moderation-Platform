package com.project.reviewmoderation.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.project.reviewmoderation.model.Review;
import com.project.reviewmoderation.model.ReviewStatus;

public interface ReviewRepository extends MongoRepository<Review, String> {
    boolean existsByUserIdAndItemKey(String userId, String itemKey);   // duplicate check
    List<Review> findByUserIdOrderByCreatedAtDesc(String userId);
    List<Review> findAllByOrderByCreatedAtDesc();
    List<Review> findByStatusOrderByCreatedAtDesc(ReviewStatus status);
}
