package io.github.rochona.urlshortener.repository;

import io.github.rochona.urlshortener.model.Url;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;


// Loads the application context, so Spring can create real JDBC Template and UrlRepository
@SpringBootTest
@Transactional
public class UrlRepositoryTest {

    @Autowired
    private UrlRepository urlRepository;

    @Test
    void shouldSaveUrlSuccessfully(){
        Url url = new Url();
        url.setOriginalUrl("https://www.google.com");
        url.setShortCode("find1234");
        url.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));

        Url savedUrl = urlRepository.save(url);

        assertThat(savedUrl).isNotNull();
        assertThat(savedUrl.getOriginalUrl()).isEqualTo("https://www.google.com");
        assertThat(savedUrl.getShortCode()).isEqualTo("find1234");
    }

    @Test
    void searchedUrlShortCodeShouldExist(){
        Url url = new Url();
        url.setOriginalUrl("https://www.google.com");
        url.setShortCode("find123");
        url.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));

        // ARRANGE
        urlRepository.save(url);

        //  ACT
        Optional<Url> existingUrl = urlRepository.findByShortCode(url.getShortCode());

        // ASSERT
        assertThat(existingUrl).isPresent();
        assertThat(existingUrl.get().getShortCode()).isEqualTo("find123");
    }

    @Test
    void searchedUrlShortCodeShouldNotExist(){

        //  ACT
        Optional<Url> existingUrl = urlRepository.findByShortCode("doesnotexist");

        // ASSERT
        assertThat(existingUrl).isEmpty();
    }

    @Test
    void shouldIncrementRedirectCount(){
        Url url = new Url();
        url.setOriginalUrl("https://www.google.com");
        url.setShortCode("redrct123");
        url.setExpiresAt(Instant.now().plus(1, ChronoUnit.DAYS));
        url.setRedirectCount(0);

        // ARRANGE
        Url savedUrl = urlRepository.save(url);


        //  ACT
        urlRepository.incrementRedirectCount(savedUrl.getId());

        // ASSERT
        Optional<Url> updatedUrl = urlRepository.findByShortCode("redrct123");

        assertThat(updatedUrl).isPresent();
        assertThat(updatedUrl.get().getRedirectCount()).isEqualTo(1);
    }

    @Test
    void shouldDeleteUrlsFromDatabase(){

        Url expiredUrl1 = new Url();
        expiredUrl1.setOriginalUrl("https://www.google.com");
        expiredUrl1.setShortCode("exp123");
        expiredUrl1.setExpiresAt(Instant.now().minus(1, ChronoUnit.DAYS));

        Url expiredUrl2 = new Url();
        expiredUrl2.setOriginalUrl("https://www.google.com");
        expiredUrl2.setShortCode("exp456");
        expiredUrl2.setExpiresAt(Instant.now().minus(2, ChronoUnit.DAYS));

        // ARRANGE
        urlRepository.save(expiredUrl1);
        urlRepository.save(expiredUrl2);

        // ACT
        urlRepository.deleteExpiredUrls();

        // ASSERT
        assertThat(urlRepository.findByShortCode(expiredUrl1.getShortCode())).isEmpty();
        assertThat(urlRepository.findByShortCode(expiredUrl2.getShortCode())).isEmpty();

    }
}
