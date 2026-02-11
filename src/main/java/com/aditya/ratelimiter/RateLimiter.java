package com.aditya.ratelimiter;

public interface RateLimiter {

    boolean allowRequests(String key);

}
