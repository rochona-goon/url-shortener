package io.github.rochona.urlshortener.DTO;

import io.github.rochona.urlshortener.enums.ResponseStatus;

import java.time.Instant;

public class ShortCodeGeneratedResponse {

    private String original_url;
    private String short_code;
    private Instant expiresAt;
    private ResponseStatus status;

    public String getOriginal_url() {
        return original_url;
    }

    public void setOriginal_url(String original_url) {
        this.original_url = original_url;
    }

    public String getShort_code() {
        return short_code;
    }

    public void setShort_code(String short_code) {
        this.short_code = short_code;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public ResponseStatus getStatus() {
        return status;
    }

    public void setStatus(ResponseStatus status) {
        this.status = status;
    }
}
