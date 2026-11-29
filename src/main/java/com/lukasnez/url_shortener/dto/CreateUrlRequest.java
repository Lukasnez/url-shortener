package com.lukasnez.url_shortener.dto;

public record CreateUrlRequest(
    String originalUrl,
    String customAlias,
    Integer expiresInDays
) {}