package com.project.reviewmoderation.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document("reviews")
// DATABASE-LEVEL duplicate protection: one review per user per item
@CompoundIndex(name = "user_item_unique", def = "{'userId': 1, 'itemKey': 1}", unique = true)
public class Review {
    @Id private String id;
    private String userId;
    private String userName;
    private String userEmail;
    private String itemName;
    private String itemKey;          // itemName trimmed + lower case
    private int rating;
    private String comment;
    private ReviewStatus status = ReviewStatus.PENDING;
    private Instant createdAt = Instant.now();
    private String reviewedBy;
    private Instant reviewedAt;
}
