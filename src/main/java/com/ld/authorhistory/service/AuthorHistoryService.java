package com.ld.authorhistory.service;

import com.ld.authorhistory.client.HackerrankClient;
import com.ld.authorhistory.dto.ArticleUserResponse;
import com.ld.authorhistory.dto.ArticlesResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuthorHistoryService {

    private final HackerrankClient hackerrankClient;

    public AuthorHistoryService(HackerrankClient hackerrankClient) {
        this.hackerrankClient = hackerrankClient;
    }

    public List<String> getAuthorHistory(String authorName) {
        List<String> history = new ArrayList<>();

        // 1. Fetch about info and add if present.
        ArticleUserResponse userResponse = hackerrankClient.getArticleUsers(authorName);
        if (userResponse != null && userResponse.data() != null) {
            for (ArticleUserResponse.ArticleUser user : userResponse.data()) {
                if (user != null && isNotBlank(user.about())) {
                    history.add(user.about());
                }
            }
        }

        // 2. Fetch articles across all pages.
        ArticlesResponse firstPage = hackerrankClient.getArticles(authorName, 1);
        appendArticleTitles(history, firstPage);

        if (firstPage != null) {
            int totalPages = firstPage.total_pages();
            for (int page = 2; page <= totalPages; page++) {
                ArticlesResponse next = hackerrankClient.getArticles(authorName, page);
                appendArticleTitles(history, next);
            }
        }

        return history;
    }

    private void appendArticleTitles(List<String> history, ArticlesResponse response) {
        if (response == null || response.data() == null) {
            return;
        }
        for (ArticlesResponse.Article article : response.data()) {
            if (article == null) {
                continue;
            }
            if (isNotBlank(article.title())) {
                history.add(article.title());
            } else if (isNotBlank(article.story_title())) {
                history.add(article.story_title());
            }
            // else: both are null/empty, ignore the record
        }
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }
}

