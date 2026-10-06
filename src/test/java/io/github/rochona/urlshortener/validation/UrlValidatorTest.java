package io.github.rochona.urlshortener.validation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class UrlValidatorTest {

    @Test
    void validUrlShouldReturnTrue(){

        UrlValidator validator = new UrlValidator();

        boolean result = validator.isValid(
                "https://www.google.com",
                null
        );

        assertThat(result).isTrue();
    }

    @Test
    void invalidUrlShouldReturnFalse(){

        UrlValidator validator = new UrlValidator();

        boolean result = validator.isValid(
                "hello",
                null
        );

        assertThat(result).isFalse();
    }

    @Test
    void httpUrlShouldReturnTrue(){

        UrlValidator validator = new UrlValidator();

        boolean result = validator.isValid(
                "http://www.example.com",
                null
        );

        assertThat(result).isTrue();
    }

    @Test
    void urlWithoutSchemeShouldReturnFalse(){

        UrlValidator validator = new UrlValidator();

        boolean result = validator.isValid(
                "www.example.com",
                null
        );

        assertThat(result).isFalse();
    }
}
