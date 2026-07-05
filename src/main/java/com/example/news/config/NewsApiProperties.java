package com.example.news.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "news.api")
public record NewsApiProperties(
        String baseUrl,
        int defaultPageSize,
        int maxPageSize
) {
}
