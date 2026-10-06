package io.github.rochona.urlshortener.rate_limit;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimiterService rateLimiterService;
    private static final int TOO_MANY_REQUESTS = 429;

    public RateLimitInterceptor(RateLimiterService rateLimiterService){
        this.rateLimiterService = rateLimiterService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                              HttpServletResponse response,
                              Object handler){
//        System.out.println("RATE LIMIT INTERCEPTOR CALLED");

        String clienpIP =  request.getRemoteAddr();

        boolean allowed = rateLimiterService.isAllowed(clienpIP);

        if(!allowed){
            response.setStatus(TOO_MANY_REQUESTS);
            return false;
        }

        return true;
    }

}
