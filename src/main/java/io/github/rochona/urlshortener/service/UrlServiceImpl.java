package io.github.rochona.urlshortener.service;

import io.github.rochona.urlshortener.exception.InvalidShortCodeException;
import io.github.rochona.urlshortener.exception.UrlExpiredException;
import io.github.rochona.urlshortener.model.Url;
import io.github.rochona.urlshortener.repository.UrlRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class UrlServiceImpl implements UrlService{

    private final UrlRepository urlRepository;
    private static final String base62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";


    public UrlServiceImpl(UrlRepository urlRepository){
        this.urlRepository = urlRepository;
    }

    @Override
    public Url generateUrl(String originalUrl, int validDays) {

        // generating unique shortCode ...
        String shortCode = shortCodeGenerator();

        Url url = new Url();
        url.setOriginalUrl(originalUrl);
        url.setShortCode(shortCode);
        url.setExpiresAt(Instant.now().plus(validDays, ChronoUnit.DAYS));
        url.setRedirectCount(0);

        try{
            return urlRepository.save(url);
        } catch (DuplicateKeyException e) {
            // For collision of multiple threads generating same short code
            // and trying to save in the DB.
            // Generate another short code and retry.
            return generateUrl(originalUrl, validDays);
        }
    }

    private String shortCodeGenerator(){

        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < 10; i++){
            int idx = ThreadLocalRandom.current().nextInt(62);
            sb.append(base62.charAt(idx));
        }

        String shortCode = sb.toString();

        // check if it exists
        Optional<Url> optionalUrl = urlRepository.findByShortCode(shortCode);


        if(optionalUrl.isPresent()){
            // Generates a new short code
            return shortCodeGenerator();
        }

        return shortCode;
    }


    @Override
    public Url goToUrl(String shortCode) {
        // Check if present or not ...
        Optional<Url> optionalUrl = urlRepository.findByShortCode(shortCode);
        if(optionalUrl.isEmpty()){
            throw new InvalidShortCodeException("Short code is not valid.");
        }

        Url url = optionalUrl.get();

        // check url expiry
        if(Instant.now().isAfter(url.getExpiresAt())){
            throw new UrlExpiredException("Url has expired.");
        }

        // increase the count
        urlRepository.incrementRedirectCount(url.getId());

        return url;
    }

}
