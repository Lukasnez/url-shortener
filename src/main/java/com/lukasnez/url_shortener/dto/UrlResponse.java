package com.lukasnez.url_shortener.dto;

import java.time.LocalDateTime;

public record UrlResponse(
    String shortCode,
    String shortUrl,
    String originalUrl,
    LocalDateTime createdAt,
    LocalDateTime expiresAt
) {}