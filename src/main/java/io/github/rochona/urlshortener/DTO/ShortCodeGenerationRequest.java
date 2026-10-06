package io.github.rochona.urlshortener.DTO;

import io.github.rochona.urlshortener.validation.ValidUrl;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class ShortCodeGenerationRequest {
    @Schema(
            description = "The URL that should be shortened",
            example = "https://www.example.com"
    )
    @NotBlank(message = "original url is required")
    @ValidUrl
    private String originalUrl;

    @Min(value = 1, message = "Days must at least be 1")
    private int days;

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }
}
