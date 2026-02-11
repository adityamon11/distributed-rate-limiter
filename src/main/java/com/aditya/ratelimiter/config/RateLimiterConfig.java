package com.aditya.ratelimiter.config;

import com.aditya.ratelimiter.RateLimiter;
import com.aditya.ratelimiter.ratelimiter.impl.SlidingWindowRateLimiter;
import com.aditya.ratelimiter.service.TokenBucketRateLimiter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class RateLimiterConfig {

    @Value("${rate.limit.strategy}")
    private String strategy;

    @Bean
    public RateLimiter rateLimiter(StringRedisTemplate redisTemplate) {

        if ("sliding".equalsIgnoreCase(strategy)) {
            System.out.println("Strategy = " + strategy);
            return new SlidingWindowRateLimiter(redisTemplate);
        }

        return new TokenBucketRateLimiter(redisTemplate);
    }
}
