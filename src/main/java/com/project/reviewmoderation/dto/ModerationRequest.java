package com.project.reviewmoderation.dto;

import jakarta.validation.constraints.Size;

public record ModerationRequest(@Size(max = 500) String note) {}
