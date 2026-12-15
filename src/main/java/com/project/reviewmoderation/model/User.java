package com.project.reviewmoderation.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document("users")
public class User {
    @Id private String id;
    private String name;
    @Indexed(unique = true) private String email;   // stored lower case
    private String password;                         // BCrypt hash
    private Role role;
    private Instant createdAt = Instant.now();
}