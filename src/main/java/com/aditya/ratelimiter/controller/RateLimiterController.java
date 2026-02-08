package com.aditya.ratelimiter.controller;

import com.aditya.ratelimiter.service.RateLimiterService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class RateLimiterController {

    private final RateLimiterService rateLimiterService;

    public RateLimiterController(RateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }

    @GetMapping("/test")
    public ResponseEntity<String> testEndpoint(
            @RequestHeader("userId") String userId
    ) {

        boolean allowed = rateLimiterService.allowRequest(userId);

        if (allowed) {
            return ResponseEntity.ok("Request Allowed");
        }

        return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .body("Rate limit exceeded");
    }
}
