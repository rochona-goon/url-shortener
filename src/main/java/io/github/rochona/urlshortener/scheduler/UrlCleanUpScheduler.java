package io.github.rochona.urlshortener.scheduler;

import io.github.rochona.urlshortener.repository.UrlRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class UrlCleanUpScheduler {
    private final UrlRepository urlRepository;

    public UrlCleanUpScheduler( UrlRepository urlRepository) {
        this.urlRepository =  urlRepository;
    }

    @Scheduled(cron = "0 */10 * * * *")
    public void evictExpiredUrls(){
        System.out.println("Starting cleanup....");
        urlRepository.deleteExpiredUrls();
        System.out.println("Cleanup completed.");

    }
}
