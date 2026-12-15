package com.project.reviewmoderation.repository;


import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.project.reviewmoderation.model.Review;

public interface ReviewRepository extends MongoRepository<Review, String> {
    List<Review> findByUserIdOrderByCreatedAtDesc(String userId);
    List<Review> findAllByOrderByCreatedAtDesc();
    boolean existsByUserIdAndItemKey(String userId, String itemKey);
}
