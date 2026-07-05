package com.example.news.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;

public record HackerNewsSearchResponse(
        List<Hit> hits
) {
    public record Hit(
            String title,
            String author,
            String url,
            @JsonProperty("created_at") Instant createdAt,
            Integer points,
            @JsonProperty("num_comments") Integer numComments
    ) {
    }
}
