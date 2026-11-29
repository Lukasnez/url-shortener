package com.lukasnez.url_shortener.service;

import com.lukasnez.url_shortener.model.ClickEvent;
import com.lukasnez.url_shortener.model.ShortUrl;
import com.lukasnez.url_shortener.repository.ClickEventRepository;
import com.lukasnez.url_shortener.repository.ShortUrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ClickEventRepository clickEventRepository;
    private final ShortUrlRepository shortUrlRepository;

    @Async
    @Transactional
    public void recordClick(String shortCode, String userAgent, String ipAddress) {
        shortUrlRepository.findByShortCode(shortCode).ifPresent(shortUrl -> {
            shortUrl.setClickCount(shortUrl.getClickCount() + 1);
            shortUrlRepository.save(shortUrl);

            ClickEvent event = ClickEvent.builder()
                    .shortUrl(shortUrl)
                    .userAgent(userAgent)
                    .ipAddress(ipAddress)
                    .build();
            clickEventRepository.save(event);
        });
    }
}