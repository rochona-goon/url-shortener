package io.github.rochona.urlshortener.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.net.URI;

public class UrlValidator implements ConstraintValidator<ValidUrl, String> {


    @Override
    public boolean isValid(String originalUrl, ConstraintValidatorContext constraintValidatorContext) {

        if(originalUrl == null || originalUrl.isBlank())
            return true;

        try{
            URI uri = URI.create(originalUrl);

            return ("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null;

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
