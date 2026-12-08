package com.ivanfranchin.newsapp;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.newsapp.news.dto.NewsResponse;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class NewsAppE2ERestApiIT extends AbstractTestcontainers {

  private static final String API_PATH = "/api/news";

  @Autowired private RestTestClient restTestClient;

  @Test
  void publishNews_thenRetrievedViaApi() {
    NewsResponse createdNews = postNews("Breaking news from integration test");

    assertThat(createdNews).isNotNull();
    assertThat(createdNews.id()).isNotNull();
    assertThat(createdNews.description()).isEqualTo("Breaking news from integration test");
    assertThat(createdNews.likes()).isEqualTo(0);
    assertThat(createdNews.dislikes()).isEqualTo(0);

    List<NewsResponse> allNews =
        restTestClient
            .get()
            .uri(API_PATH)
            .exchange()
            .returnResult(new ParameterizedTypeReference<List<NewsResponse>>() {})
            .getResponseBody();
    assertThat(allNews).hasSizeGreaterThanOrEqualTo(1);
  }

  @Test
  void publishMultipleNews_andRetrieveAll() {
    for (int i = 0; i < 3; i++) {
      NewsResponse created = postNews("News item " + i);
      assertThat(created).isNotNull();
      assertThat(created.description()).contains("News item " + i);
    }

    List<NewsResponse> allNews =
        restTestClient
            .get()
            .uri(API_PATH)
            .exchange()
            .returnResult(new ParameterizedTypeReference<List<NewsResponse>>() {})
            .getResponseBody();
    assertThat(allNews).hasSizeGreaterThanOrEqualTo(3);
  }

  private NewsResponse postNews(String description) {
    return restTestClient
        .post()
        .uri(API_PATH)
        .contentType(MediaType.APPLICATION_JSON)
        .body(Map.of("description", description))
        .exchange()
        .returnResult(NewsResponse.class)
        .getResponseBody();
  }
}
