package com.aditya.ratelimiter.controller;

import com.aditya.ratelimiter.RateLimiter;
import com.aditya.ratelimiter.service.TokenBucketRateLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class RateLimiterController {

    private final RateLimiter rateLimiter;

    public RateLimiterController(RateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    @GetMapping("/test")
    public ResponseEntity<String> testEndpoint(
            @RequestHeader("userId") String userId
    ) {
        return ResponseEntity.ok("Request Allowed");
    }
}
