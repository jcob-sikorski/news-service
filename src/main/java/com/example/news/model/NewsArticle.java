package com.example.news.model;

import java.time.Instant;

public record NewsArticle(
        String title,
        String author,
        String url,
        Instant publishedAt,
        int points,
        int comments
) {
}
