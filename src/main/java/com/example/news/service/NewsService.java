package com.example.news.service;

import com.example.news.config.NewsApiProperties;
import com.example.news.model.HackerNewsSearchResponse;
import com.example.news.model.NewsArticle;
import com.example.news.model.NewsSearchResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class NewsService {

    private final WebClient newsWebClient;
    private final NewsApiProperties properties;

    public NewsService(WebClient newsWebClient, NewsApiProperties properties) {
        this.newsWebClient = newsWebClient;
        this.properties = properties;
    }

    public NewsSearchResponse search(String query, int requestedLimit) {
        int limit = Math.min(requestedLimit, properties.maxPageSize());

        HackerNewsSearchResponse upstreamResponse = newsWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/search")
                        .queryParam("query", query)
                        .queryParam("hitsPerPage", limit)
                        .build())
                .retrieve()
                .bodyToMono(HackerNewsSearchResponse.class)
                .block();

        List<NewsArticle> articles = upstreamResponse == null || upstreamResponse.hits() == null
                ? List.of()
                : upstreamResponse.hits().stream()
                        .filter(hit -> hit.title() != null && !hit.title().isBlank())
                        .map(hit -> new NewsArticle(
                                hit.title(),
                                hit.author(),
                                hit.url(),
                                hit.createdAt(),
                                valueOrZero(hit.points()),
                                valueOrZero(hit.numComments())
                        ))
                        .toList();

        return new NewsSearchResponse(query, articles.size(), articles);
    }

    private static int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }
}
