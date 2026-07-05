package com.example.news.model;

import java.util.List;

public record NewsSearchResponse(
        String query,
        int count,
        List<NewsArticle> articles
) {
}
