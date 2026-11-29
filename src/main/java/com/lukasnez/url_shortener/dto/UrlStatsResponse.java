package com.lukasnez.url_shortener.dto;

import java.time.LocalDateTime;

public record UrlStatsResponse(
    String shortCode,
    String originalUrl,
    Long totalClicks,
    LocalDateTime createdAt,
    LocalDateTime expiresAt
) {}