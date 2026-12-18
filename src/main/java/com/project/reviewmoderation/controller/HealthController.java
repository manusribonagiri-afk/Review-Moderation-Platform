package com.project.reviewmoderation.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/")
    public Map<String, Object> healthCheck() {
        return Map.of(
            "success", true,
            "message", "Review Moderation Platform API is running"
        );
    }
}
