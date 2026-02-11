package com.aditya.ratelimiter.ratelimiter.impl;

import com.aditya.ratelimiter.RateLimiter;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;

import java.time.Instant;
import java.util.Collections;

public class SlidingWindowRateLimiter implements RateLimiter {

    private final StringRedisTemplate redisTemplate;

    @Value("${rate.limit.windowSeconds}")
    private long windowSeconds;

    @Value("${rate.limit.maxRequests}")
    private long maxRequests;

    private DefaultRedisScript<Long> redisScript;

    public SlidingWindowRateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void init() {
        redisScript = new DefaultRedisScript<>();
        redisScript.setScriptSource(
                new ResourceScriptSource(
                        new ClassPathResource("script/sliding_window.lua")
                )
        );
        redisScript.setResultType(Long.class);
    }

    @Override
    public boolean allowRequests(String key) {

        System.out.println("windowSeconds=" + windowSeconds);
        System.out.println("maxRequests=" + maxRequests);

        long now = Instant.now().getEpochSecond();

        Long result = redisTemplate.execute(
                redisScript,
                Collections.singletonList(buildKey(key)),
                String.valueOf(maxRequests),
                String.valueOf(windowSeconds),
                String.valueOf(now)
        );

        System.out.println("Lua result = " + result);

        return result != null && result == 1;
    }

    private String buildKey(String key) {
        return "sw_rate_limit:" + key;
    }
}
