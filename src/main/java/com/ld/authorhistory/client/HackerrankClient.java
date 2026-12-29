package com.ld.authorhistory.client;

import com.ld.authorhistory.dto.ArticleUserResponse;
import com.ld.authorhistory.dto.ArticlesResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class HackerrankClient {

    private final RestClient restClient;

    public HackerrankClient(RestClient hackerrankRestClient) {
        this.restClient = hackerrankRestClient;
    }

    public ArticleUserResponse getArticleUsers(String username) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/article_users")
                        .queryParam("username", username)
                        .build())
                .retrieve()
                .body(ArticleUserResponse.class);
    }

    public ArticlesResponse getArticles(String author, int page) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/articles")
                        .queryParam("author", author)
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .body(ArticlesResponse.class);
    }
}

