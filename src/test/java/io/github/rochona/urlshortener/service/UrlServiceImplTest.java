package io.github.rochona.urlshortener.service;

import com.sun.jdi.request.DuplicateRequestException;
import io.github.rochona.urlshortener.exception.InvalidShortCodeException;
import io.github.rochona.urlshortener.exception.UrlExpiredException;
import io.github.rochona.urlshortener.model.Url;
import io.github.rochona.urlshortener.rate_limit.RateLimiterService;
import io.github.rochona.urlshortener.repository.UrlRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;


import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UrlServiceImplTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlServiceImpl urlService;

    // When a valid, non-expired short code is passed to goToUrl(),
    // the service should return the URL.
    @Test
    void shouldReturnUrlForValidShortCode(){
        Url url = new Url();
        url.setId(1L);
        url.setShortCode("abc123");
        url.setOriginalUrl("https://www.google.com");
        url.setCreatedAt(Instant.now());
        url.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));

        when(urlRepository.findByShortCode("abc123"))
                .thenReturn(Optional.of(url));

        Url result = urlService.goToUrl("abc123");


        assertThat(result).isEqualTo(url);

        verify(urlRepository).incrementRedirectCount(url.getId());
    }


    // When an invalid, short code is passed to goToUrl(),
    // the service should throw InvalidShortCodeException.
    @Test
    void shouldThrowExceptionForInvalidShortCode(){
        Url url = new Url();
        url.setId(1L);
        url.setShortCode("abc123");
        url.setOriginalUrl("https://www.google.com");
        url.setCreatedAt(Instant.now());
        url.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));

        when(urlRepository.findByShortCode("abc456"))
                .thenReturn(Optional.empty());



        assertThrows(
                InvalidShortCodeException.class,
                () -> urlService.goToUrl("abc456")
        );

    }

    // When an valid, expired short code is passed to goToUrl(),
    // the service should throw UrlExpiredException.
    @Test
    void shouldThrowExceptionForExpiredShortCode(){
        Url url = new Url();
        url.setId(1L);
        url.setShortCode("abc123");
        url.setOriginalUrl("https://www.google.com");
        url.setCreatedAt(Instant.now().minus(2, ChronoUnit.DAYS));
        url.setExpiresAt(Instant.now().minus(1, ChronoUnit.DAYS));

        when(urlRepository.findByShortCode("abc123"))
                .thenReturn(Optional.of(url));

        assertThrows(
                UrlExpiredException.class,
                () -> urlService.goToUrl("abc123")
        );

        verify(urlRepository, never()).incrementRedirectCount(url.getId());

    }

    @Test
    void returnValidShortCodeForOriginalUrl(){

        Url url = new Url();
        url.setId(1L);
        url.setOriginalUrl("https://www.google.com");
        url.setShortCode("abc123");
        url.setCreatedAt(Instant.now());
        url.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));

        // When we search we should not find the newly generated short code
        when(urlRepository.findByShortCode(anyString()))
                .thenReturn(Optional.empty());

        // When we save the new short code we return it
        when(urlRepository.save(any(Url.class)))
                .thenReturn(url);

        Url result = urlService.generateUrl("https://www.google.com", 1);

        // Create/Initialize the empty captor
        ArgumentCaptor<Url> urlCaptor = ArgumentCaptor.forClass(Url.class);

        // Verify there has been some activity in save method of repo
        // and the original url has been captured.
        verify(urlRepository).save(urlCaptor.capture());

        // Retrieve the generatedUrl value in savedUrl
        Url savedUrl = urlCaptor.getValue();


//        assertThat(result).isEqualTo(url);

        // Correct original URL
        assertThat(savedUrl.getOriginalUrl()).isEqualTo("https://www.google.com");

        // Generated short code is of length 10;
        assertThat(savedUrl.getShortCode()).hasSize(10);

        // Verify the expiration time is roughly 1 day from now
        assertThat(savedUrl.getExpiresAt()).isAfter(Instant.now().plus(23, ChronoUnit.HOURS));

    }


    @Test
    void shouldRetryWhenGeneratedShortCodeAlreadyExists(){
        // ARRANGE

        Url existingUrl = new Url();

        // The short url is present: 1st call --> Returns the url,
        // New short code generated, short code not present : 2nd call --> returns empty
        when(urlRepository.findByShortCode(anyString()))
                .thenReturn(Optional.of(existingUrl))
                .thenReturn(Optional.empty());

        // We save the new short code
        when(urlRepository.save(any(Url.class)))
                .thenReturn(existingUrl);

        // ACT
        Url result = urlService.generateUrl("https://www.google.com", 1);

        assertThat(result).isNotNull();

        verify(urlRepository, times(2))
                .findByShortCode(anyString());

    }

    @Test
    void shouldReturnUrlForDuplicateKeyException(){

        Url savedUrl = new Url();
        savedUrl.setId(1L);
        savedUrl.setOriginalUrl("https://www.google.com");
        savedUrl.setShortCode("abc123");
        savedUrl.setCreatedAt(Instant.now());
        savedUrl.setExpiresAt(
                Instant.now().plus(1, ChronoUnit.DAYS)
        );

        // ARRANGE
        when(urlRepository.findByShortCode(anyString()))
                .thenReturn(Optional.empty());

        when(urlRepository.save(any(Url.class)))
                .thenThrow(new DuplicateKeyException("Duplicate Short Code"))
                .thenReturn(savedUrl);

        // ACT
        Url result = urlService.generateUrl("https://www.google.com", 1);

        // ASSERT
        assertThat(result).isEqualTo(savedUrl);

        // Verify that save() was called twice
        verify(urlRepository, times(2))
                .save(any(Url.class));
    }
}
