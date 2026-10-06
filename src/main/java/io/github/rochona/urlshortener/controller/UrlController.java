package io.github.rochona.urlshortener.controller;

import io.github.rochona.urlshortener.DTO.ShortCodeGeneratedResponse;
import io.github.rochona.urlshortener.DTO.ShortCodeGenerationRequest;
import io.github.rochona.urlshortener.enums.ResponseStatus;
import io.github.rochona.urlshortener.model.Url;
import io.github.rochona.urlshortener.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/url")
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService){
        this.urlService = urlService;
    }
    @Operation(
            summary = "Generate a short URL",
            description = "Generates a short code for the supplied URL and returns the original URL, short code and expiration time."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Short URL generated successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request"
            ),
            @ApiResponse(
                    responseCode = "429",
                    description = "Too many requests. Rate limit is 10 requests per minute per IP."
            )
    })
    @PostMapping("/generateShortCode")
    public ShortCodeGeneratedResponse generateShortenedUrl(@Valid @RequestBody ShortCodeGenerationRequest request){
        ShortCodeGeneratedResponse response = new ShortCodeGeneratedResponse();

            Url url = urlService.generateUrl(request.getOriginalUrl(), request.getDays());

            response.setShort_code(url.getShortCode());
            response.setOriginal_url(url.getOriginalUrl());
            response.setExpiresAt(url.getExpiresAt());
            response.setStatus(ResponseStatus.SUCCESS);

            return response;


    }

    @Operation(
            summary = "Redirect to original URL",
            description = "Resolves a short code and redirects the client to the original URL."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "302",
                    description = "Redirect successful"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Short code not found"
            ),
            @ApiResponse(
                    responseCode = "410",
                    description = "Short URL has expired"
            )
    })
    @GetMapping("/{shortCode}")
    public ResponseEntity<?> redirectToOriginalUrl(@PathVariable String shortCode){
            Url url = urlService.goToUrl(shortCode);
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(url.getOriginalUrl()))
                    .build();
    }
}






















