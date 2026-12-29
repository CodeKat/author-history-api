package com.ld.authorhistory.service;

import com.ld.authorhistory.client.HackerrankClient;
import com.ld.authorhistory.dto.ArticleUserResponse;
import com.ld.authorhistory.dto.ArticlesResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorHistoryServiceTest {

    @Mock
    private HackerrankClient hackerrankClient;

    @InjectMocks
    private AuthorHistoryService service;

    @Test
    void returnsAboutFollowedByTitlesAndFallsBackToStoryTitle() {
        when(hackerrankClient.getArticleUsers("WisNorCan"))
                .thenReturn(new ArticleUserResponse(1, 10, 1, 1, List.of(
                        new ArticleUserResponse.ArticleUser(6L, "WisNorCan", "bayesian optimist")
                )));

        when(hackerrankClient.getArticles("WisNorCan", 1))
                .thenReturn(new ArticlesResponse(1, 10, 2, 1, List.of(
                        new ArticlesResponse.Article(null, null, "WisNorCan",
                                "Switch from Chrome to Firefox", "https://x"),
                        new ArticlesResponse.Article("", "", "WisNorCan", null, null)
                )));

        List<String> history = service.getAuthorHistory("WisNorCan");

        // about + fallback story_title; second article skipped (both blank)
        assertThat(history).containsExactly(
                "bayesian optimist",
                "Switch from Chrome to Firefox"
        );
    }

    @Test
    void skipsAboutWhenNullOrBlank() {
        when(hackerrankClient.getArticleUsers("alice"))
                .thenReturn(new ArticleUserResponse(1, 10, 1, 1, List.of(
                        new ArticleUserResponse.ArticleUser(1L, "alice", null),
                        new ArticleUserResponse.ArticleUser(2L, "alice", "  ")
                )));

        when(hackerrankClient.getArticles("alice", 1))
                .thenReturn(new ArticlesResponse(1, 10, 1, 1, List.of(
                        new ArticlesResponse.Article("Real Title", null, "alice", null, null)
                )));

        List<String> history = service.getAuthorHistory("alice");

        assertThat(history).containsExactly("Real Title");
    }

    @Test
    void prefersTitleOverStoryTitleWhenBothPresent() {
        when(hackerrankClient.getArticleUsers("bob"))
                .thenReturn(new ArticleUserResponse(1, 10, 0, 1, List.of()));

        when(hackerrankClient.getArticles("bob", 1))
                .thenReturn(new ArticlesResponse(1, 10, 1, 1, List.of(
                        new ArticlesResponse.Article("Primary", null, "bob", "Secondary", null)
                )));

        List<String> history = service.getAuthorHistory("bob");

        assertThat(history).containsExactly("Primary");
    }

    @Test
    void iteratesAllPagesWhenTotalPagesGreaterThanOne() {
        when(hackerrankClient.getArticleUsers("carol"))
                .thenReturn(new ArticleUserResponse(1, 10, 0, 1, List.of()));

        when(hackerrankClient.getArticles("carol", 1))
                .thenReturn(new ArticlesResponse(1, 10, 3, 3, List.of(
                        new ArticlesResponse.Article("A", null, "carol", null, null)
                )));
        when(hackerrankClient.getArticles("carol", 2))
                .thenReturn(new ArticlesResponse(2, 10, 3, 3, List.of(
                        new ArticlesResponse.Article(null, null, "carol", "B-story", null)
                )));
        when(hackerrankClient.getArticles("carol", 3))
                .thenReturn(new ArticlesResponse(3, 10, 3, 3, List.of(
                        new ArticlesResponse.Article("", null, "carol", "", null),  // skipped
                        new ArticlesResponse.Article("C", null, "carol", null, null)
                )));

        List<String> history = service.getAuthorHistory("carol");

        assertThat(history).containsExactly("A", "B-story", "C");
        verify(hackerrankClient).getArticles(eq("carol"), eq(1));
        verify(hackerrankClient).getArticles(eq("carol"), eq(2));
        verify(hackerrankClient).getArticles(eq("carol"), eq(3));
        verify(hackerrankClient).getArticleUsers("carol");
        verifyNoMoreInteractions(hackerrankClient);
    }

    @Test
    void returnsEmptyListWhenNoDataAnywhere() {
        when(hackerrankClient.getArticleUsers("ghost"))
                .thenReturn(new ArticleUserResponse(1, 10, 0, 1, List.of()));
        when(hackerrankClient.getArticles("ghost", 1))
                .thenReturn(new ArticlesResponse(1, 10, 0, 1, List.of()));

        List<String> history = service.getAuthorHistory("ghost");

        assertThat(history).isEmpty();
    }
}

