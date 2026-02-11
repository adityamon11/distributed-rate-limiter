package com.aditya.ratelimiter.service;

import com.aditya.ratelimiter.RateLimiter;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.scripting.support.ResourceScriptSource;

import java.time.Instant;
import java.util.Collections;

public class TokenBucketRateLimiter implements RateLimiter {

    private final StringRedisTemplate redisTemplate;

    @Value("${rate.limit.capacity}")
    private int capacity;

    @Value("${rate.limit.refillRate}")
    private double refillRate;

    private DefaultRedisScript<Long> redisScript;

    public TokenBucketRateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void loadScript() {
        redisScript = new DefaultRedisScript<>();
        redisScript.setScriptSource(
                new ResourceScriptSource(
                        new ClassPathResource("script/token_bucket.lua")
                )
        );
        redisScript.setResultType(Long.class);
    }

    public boolean allowRequests(String userId) {

        String key = buildKey(userId);

        long now = Instant.now().getEpochSecond();

        Long result = redisTemplate.execute(
                redisScript,
                Collections.singletonList(key),
                String.valueOf(capacity),
                String.valueOf(refillRate),
                String.valueOf(now),
                "1"
        );

        return result != null && result == 1;
    }

    private String buildKey(String key) {
        return "tb_rate_limit:" + key;
    }
}
