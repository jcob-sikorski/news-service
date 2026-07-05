package com.example.news.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.news.config.NewsApiProperties;
import com.example.news.model.NewsSearchResponse;
import java.net.URI;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

class NewsServiceTest {

    @Test
    void mapsUpstreamHitsToArticles() {
        AtomicReference<URI> requestedUri = new AtomicReference<>();

        WebClient webClient = WebClient.builder()
                .exchangeFunction(request -> {
                    requestedUri.set(request.url());
                    return Mono.just(ClientResponse.create(HttpStatus.OK)
                            .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                            .body("""
                                    {
                                      "hits": [
                                        {
                                          "title": "A useful news item",
                                          "author": "jane",
                                          "url": "https://example.com/news",
                                          "created_at": "2024-05-01T12:30:00Z",
                                          "points": 12,
                                          "num_comments": 3
                                        }
                                      ]
                                    }
                                    """)
                            .build());
                })
                .baseUrl("https://example.test")
                .build();

        NewsService service = new NewsService(
                webClient,
                new NewsApiProperties("https://example.test", 10, 50)
        );

        NewsSearchResponse response = service.search("java", 5);

        assertThat(response.query()).isEqualTo("java");
        assertThat(response.count()).isEqualTo(1);
        assertThat(response.articles().get(0).title()).isEqualTo("A useful news item");
        assertThat(requestedUri.get().getPath()).isEqualTo("/api/v1/search");
        assertThat(requestedUri.get().getQuery()).isEqualTo("query=java&hitsPerPage=5");
    }
}
