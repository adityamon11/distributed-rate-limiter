package com.aditya.ratelimiter.filter;

import com.aditya.ratelimiter.RateLimiter;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final RateLimiter rateLimiter;

    private final Counter totalRequests;
    private final Counter allowedRequests;
    private final Counter rejectedRequests;

    public RateLimitingFilter(RateLimiter rateLimiter, MeterRegistry meterRegistry) {
        this.rateLimiter = rateLimiter;

        this.totalRequests = Counter.builder("rate_limit.requests.total").description("Total incoming requests").register(meterRegistry);

        this.allowedRequests = Counter.builder("rate_limit.requests.allowed").description("Requests allowed by rate limiter").register(meterRegistry);

        this.rejectedRequests = Counter.builder("rate_limit.requests.rejected").description("Requests rejected by rate limiter").register(meterRegistry);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        //Exclude actuator endpoints
        if (path.startsWith("/actuator")) {
            filterChain.doFilter(request, response);
            return;
        }

        String userId = request.getHeader("userId");

        if (userId == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Missing userId header");
            return;
        }

        totalRequests.increment();

        boolean allowed = rateLimiter.allowRequests(userId);

        if (!allowed) {
            rejectedRequests.increment();
            response.setStatus(429);
            response.getWriter().write("Rate limit exceeded");
            return;
        }

        allowedRequests.increment();
        filterChain.doFilter(request, response);
    }
}
