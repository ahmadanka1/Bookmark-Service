package com.ahmadanka.bookmark_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateBookmarkRequest(
        @NotBlank(message = "url must not be empty")
        @Size(max = 2000, message = "url must be at most 2000 characters")
        @Pattern(regexp = "^https?://\\S+$", message = "url must be a valid http(s) URL")
        String url) {}
