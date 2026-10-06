package io.github.rochona.urlshortener.service;

import io.github.rochona.urlshortener.model.Url;

import java.time.Instant;

public interface UrlService {
    // generate short_code for a url
    Url generateUrl(String original_url, int days);

    // redirect to original_url via short_code
    Url goToUrl(String short_code);

}
