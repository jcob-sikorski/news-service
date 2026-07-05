package com.example.news.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.news.model.NewsArticle;
import com.example.news.model.NewsSearchResponse;
import com.example.news.service.NewsService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class NewsControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new NewsController(testNewsService()))
                .setValidator(validator)
                .build();
    }

    @Test
    void searchesNews() throws Exception {
        mockMvc.perform(get("/api/news/search")
                        .param("query", "spring")
                        .param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.query").value("spring"))
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.articles", hasSize(1)))
                .andExpect(jsonPath("$.articles[0].title").value("Spring Boot 3 released"));
    }

    @Test
    void rejectsMissingQuery() throws Exception {
        mockMvc.perform(get("/api/news/search")
                        .param("limit", "2"))
                .andExpect(status().isBadRequest());
    }

    private NewsService testNewsService() {
        return new NewsService(null, null) {
            @Override
            public NewsSearchResponse search(String query, int requestedLimit) {
                return new NewsSearchResponse(
                        query,
                        1,
                        List.of(new NewsArticle(
                                "Spring Boot 3 released",
                                "author",
                                "https://example.com/spring",
                                Instant.parse("2024-01-01T00:00:00Z"),
                                42,
                                7
                        ))
                );
            }
        };
    }
}
