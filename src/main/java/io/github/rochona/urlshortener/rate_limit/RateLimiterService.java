package io.github.rochona.urlshortener.rate_limit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimiterService {

    private static final int capacity = 10;
    private static final int refillTokens = 10;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public boolean isAllowed(String clientIP){
        // If first time access... create bucket for the IP
        Bucket bucket = buckets.computeIfAbsent(clientIP, key -> createBucket());

        return bucket.tryConsume(1);
    }

    private Bucket createBucket(){

        // Set the limit of the bucket
        Bandwidth limit = Bandwidth.builder()
                .capacity(capacity)
                .refillGreedy(refillTokens, Duration.ofMinutes(1))
                .build();

        return Bucket.builder().addLimit(limit).build();
    }


}
