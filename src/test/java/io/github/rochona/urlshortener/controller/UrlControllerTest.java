package io.github.rochona.urlshortener.controller;

import io.github.rochona.urlshortener.exception.InvalidShortCodeException;
import io.github.rochona.urlshortener.exception.UrlExpiredException;
import io.github.rochona.urlshortener.model.Url;
import io.github.rochona.urlshortener.rate_limit.RateLimiterService;
import io.github.rochona.urlshortener.service.UrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UrlController.class)
public class UrlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RateLimiterService rateLimiterService;

    @MockitoBean
    private UrlService  urlService;

    // 200 OK
    @Test
    void shouldGenerateShortCodeSuccessfully() throws Exception {
        Url url = new Url();
        url.setShortCode("abc123");
        url.setOriginalUrl("https://www.google.com");
        url.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));

        // ARRANGE
        when(rateLimiterService.isAllowed(anyString()))
                .thenReturn(true);

        when(urlService.generateUrl("https://www.google.com",1))
                .thenReturn(url);

        String requestBody = """
                {
                    "originalUrl": "https://www.google.com",
                    "days": 1
                }
                """;

        mockMvc.perform(
                post("/url/generateShortCode")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        )
                .andExpect(status().isOk());


    }


    // 400 Bad request for invalid URL
    @Test
    void shouldReturnBadRequestForInvalidUrl() throws Exception {

        when(rateLimiterService.isAllowed(anyString()))
                .thenReturn(true);

        String requestBody = """
                {
                    "originalUrl": "invalid_url",
                    "days": 1
                }
                """;

        mockMvc.perform(
                post("/url/generateShortCode")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        )
                .andExpect(status().isBadRequest());

    }


    // 304 -> Successful redirect to Original URL
    @Test
    void shouldRedirectForValidShortCode() throws Exception {

        Url url = new Url();
        url.setShortCode("abc123");
        url.setOriginalUrl("https://www.google.com");
        url.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));

        when(urlService.goToUrl("abc123"))
                .thenReturn(url);


        mockMvc.perform(
                get("/url/abc123")
        )
        .andExpect(status().isFound())
        .andExpect(header().string("Location", "https://www.google.com"));

    }

    @Test
    void shouldReturnNotFoundForInvalidShortCode() throws Exception {

        when(urlService.goToUrl("abc345"))
                .thenThrow(new InvalidShortCodeException("Short Code is not valid."));

        mockMvc.perform(
                get("/url/abc345")
        )
                .andExpect(status().isNotFound());


    }


    @Test
    void shouldReturnGoneForExpiredShortCode() throws Exception {

        when(urlService.goToUrl("abc123"))
                .thenThrow(new UrlExpiredException("Short Code has expired."));

        mockMvc.perform(
                        get("/url/abc123")
                )
                .andExpect(status().isGone());

    }

    @Test
    void shouldReturnTooManyRequestsWhenRateLimitExceeded() throws Exception {

        // ARRANGE
        when(rateLimiterService.isAllowed(anyString()))
                .thenReturn(false);

        String requestBody = """
                {
                    "originalUrl": "https://www.google.com",
                    "days": 1
                }
                """;

        mockMvc.perform(
                        post("/url/generateShortCode")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isTooManyRequests());


    }
}
