# News API Service

Simple Spring Boot API for searching news-style stories using the free public Hacker News Algolia API.

## Run

```bash
mvn spring-boot:run
```

## Endpoints

```http
GET /health
```

```http
GET /api/news/search?query=spring&limit=10
```

Example response:

```json
{
  "query": "spring",
  "count": 1,
  "articles": [
    {
      "title": "Spring Boot 3 released",
      "author": "author",
      "url": "https://example.com/spring",
      "publishedAt": "2024-01-01T00:00:00Z",
      "points": 42,
      "comments": 7
    }
  ]
}
```

The upstream API is configured in `src/main/resources/application.yml`.
