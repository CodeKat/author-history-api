package com.ld.authorhistory.client;

import com.ld.authorhistory.config.RestClientConfig;
import com.ld.authorhistory.dto.ArticleUserResponse;
import com.ld.authorhistory.dto.ArticlesResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(HackerrankClient.class)
@Import(RestClientConfig.class)
class HackerrankClientTest {

    @Autowired
    private HackerrankClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void getArticleUsersReturnsParsedResponse() {
        String body = """
                {
                  "page": 1,
                  "per_page": 10,
                  "total": 1,
                  "total_pages": 1,
                  "data": [
                    {
                      "id": 6,
                      "username": "WisNorCan",
                      "about": "bayesian optimist"
                    }
                  ]
                }
                """;

        server.expect(requestTo("https://jsonmock.hackerrank.com/api/article_users?username=WisNorCan"))
                .andExpect(method(org.springframework.http.HttpMethod.GET))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        ArticleUserResponse response = client.getArticleUsers("WisNorCan");

        assertThat(response).isNotNull();
        assertThat(response.total_pages()).isEqualTo(1);
        assertThat(response.data()).hasSize(1);
        assertThat(response.data().get(0).about()).isEqualTo("bayesian optimist");
        server.verify();
    }

    @Test
    void getArticlesReturnsParsedResponse() {
        String body = """
                {
                  "page": 1,
                  "per_page": 10,
                  "total": 2,
                  "total_pages": 1,
                  "data": [
                    {
                      "title": null,
                      "author": "WisNorCan",
                      "story_title": "Switch from Chrome to Firefox"
                    },
                    {
                      "title": "",
                      "author": "WisNorCan",
                      "story_title": null
                    }
                  ]
                }
                """;

        server.expect(requestTo("https://jsonmock.hackerrank.com/api/articles?author=WisNorCan&page=1"))
                .andExpect(method(org.springframework.http.HttpMethod.GET))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        ArticlesResponse response = client.getArticles("WisNorCan", 1);

        assertThat(response).isNotNull();
        assertThat(response.data()).hasSize(2);
        assertThat(response.data().get(0).story_title()).isEqualTo("Switch from Chrome to Firefox");
        server.verify();
    }
}

