package com.lukasnez.url_shortener.repository;

import com.lukasnez.url_shortener.model.ClickEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {
    List<ClickEvent> findByShortUrlIdOrderByClickedAtDesc(Long shortUrlId);
}