package com.lukasnez.url_shortener.service;

import com.lukasnez.url_shortener.dto.CreateUrlRequest;
import com.lukasnez.url_shortener.dto.UrlResponse;
import com.lukasnez.url_shortener.dto.UrlStatsResponse;
import com.lukasnez.url_shortener.model.ShortUrl;
import com.lukasnez.url_shortener.repository.ShortUrlRepository;
import com.lukasnez.url_shortener.util.Base62Encoder;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final ShortUrlRepository shortUrlRepository;
    private final Base62Encoder base62Encoder;
    private final StringRedisTemplate redisTemplate;

    private static final String REDIS_PREFIX = "short_url:";
    private static final String BASE_URL = "http://localhost:8080/";

    @Transactional
    public UrlResponse createShortUrl(CreateUrlRequest request) {
        if (request.originalUrl() == null || request.originalUrl().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La URL original es obligatoria");
        }

        LocalDateTime expiresAt = (request.expiresInDays() != null && request.expiresInDays() > 0)
                ? LocalDateTime.now().plusDays(request.expiresInDays())
                : null;

        String shortCode;
        ShortUrl saved;

        if (request.customAlias() != null && !request.customAlias().isBlank()) {
            shortCode = request.customAlias().trim();
            if (shortUrlRepository.existsByShortCode(shortCode)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese alias ya está en uso");
            }
            saved = shortUrlRepository.save(ShortUrl.builder()
                    .shortCode(shortCode)
                    .originalUrl(request.originalUrl())
                    .expiresAt(expiresAt)
                    .build());
        } else {
            saved = shortUrlRepository.save(ShortUrl.builder()
                    .shortCode("temp")
                    .originalUrl(request.originalUrl())
                    .expiresAt(expiresAt)
                    .build());
            shortCode = base62Encoder.encode(saved.getId() + 10000L);
            saved.setShortCode(shortCode);
            saved = shortUrlRepository.save(saved);
        }

        redisTemplate.opsForValue().set(REDIS_PREFIX + shortCode, saved.getOriginalUrl(), Duration.ofHours(24));

        return new UrlResponse(
                shortCode,
                BASE_URL + shortCode,
                saved.getOriginalUrl(),
                saved.getCreatedAt(),
                saved.getExpiresAt()
        );
    }

    public String getOriginalUrl(String shortCode) {
        String cachedUrl = redisTemplate.opsForValue().get(REDIS_PREFIX + shortCode);
        if (cachedUrl != null) {
            return cachedUrl;
        }

        ShortUrl shortUrl = shortUrlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "URL no encontrada"));

        if (shortUrl.getExpiresAt() != null && shortUrl.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.GONE, "Esta URL ha expirado");
        }

        redisTemplate.opsForValue().set(REDIS_PREFIX + shortCode, shortUrl.getOriginalUrl(), Duration.ofHours(24));
        return shortUrl.getOriginalUrl();
    }

    public UrlStatsResponse getStats(String shortCode) {
        ShortUrl shortUrl = shortUrlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "URL no encontrada"));

        return new UrlStatsResponse(
                shortUrl.getShortCode(),
                shortUrl.getOriginalUrl(),
                shortUrl.getClickCount(),
                shortUrl.getCreatedAt(),
                shortUrl.getExpiresAt()
        );
    }

    @Transactional
    public void deleteUrl(String shortCode) {
        ShortUrl shortUrl = shortUrlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "URL no encontrada"));

        shortUrlRepository.delete(shortUrl);
        redisTemplate.delete(REDIS_PREFIX + shortCode);
    }
}