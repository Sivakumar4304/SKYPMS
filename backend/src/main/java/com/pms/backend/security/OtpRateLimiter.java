package com.pms.backend.security;

import com.pms.backend.exception.OtpRateLimitException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Component
public class OtpRateLimiter {

    private static final int MAX_REQUESTS = 5;
    private static final int MAX_ATTEMPTS = 5;
    private static final int COOLDOWN_SECONDS = 60;
    private static final int WINDOW_SECONDS = 3600;

    private static final int GLOBAL_MAX_REQUESTS = 50;
    private static final int DAILY_MAX_REQUESTS = 200;
    private static final int DAILY_WINDOW_SECONDS = 86400;

    private final Map<String, Deque<Instant>> requests =
            new HashMap<>();

    private final Map<String, Integer> attempts =
            new HashMap<>();

    private final Deque<Instant> globalRequests =
            new ArrayDeque<>();

    private final Deque<Instant> dailyRequests =
            new ArrayDeque<>();

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public synchronized void checkRequest(String email) {

        String key = normalize(email);
        Instant now = Instant.now();

        Instant hourlyCutoff =
                now.minusSeconds(WINDOW_SECONDS);

        Instant dailyCutoff =
                now.minusSeconds(DAILY_WINDOW_SECONDS);

        // Remove expired request history
        requests.entrySet().removeIf(entry -> {

            entry.getValue().removeIf(
                    time -> !time.isAfter(hourlyCutoff)
            );

            if (entry.getValue().isEmpty()) {
                attempts.remove(entry.getKey());
                return true;
            }

            return false;
        });

        globalRequests.removeIf(
                time -> !time.isAfter(hourlyCutoff)
        );

        dailyRequests.removeIf(
                time -> !time.isAfter(dailyCutoff)
        );

        // Global daily limit
        if (dailyRequests.size() >= DAILY_MAX_REQUESTS) {
            throw new OtpRateLimitException(
                    "Daily OTP limit reached. Try again later."
            );
        }

        // Global hourly limit
        if (globalRequests.size() >= GLOBAL_MAX_REQUESTS) {
            throw new OtpRateLimitException(
                    "Email service limit reached. Try again later."
            );
        }

        Deque<Instant> history = requests.computeIfAbsent(
                key, k -> new ArrayDeque<>()
        );

        // Per-email hourly limit
        if (history.size() >= MAX_REQUESTS) {
            throw new OtpRateLimitException(
                    "OTP request limit reached. Try again later."
            );
        }

        // Resend cooldown
        if (!history.isEmpty() &&
                history.getLast()
                        .plusSeconds(COOLDOWN_SECONDS)
                        .isAfter(now)) {

            throw new OtpRateLimitException(
                    "Please wait 60 seconds before requesting another OTP."
            );
        }

        history.addLast(now);
        globalRequests.addLast(now);
        dailyRequests.addLast(now);
    }

    public synchronized boolean allowVerification(String email) {

        String key = normalize(email);

        int count = attempts.getOrDefault(key, 0);

        if (count >= MAX_ATTEMPTS) {
            throw new OtpRateLimitException(
                    "Maximum OTP verification attempts exceeded. Request a new OTP."
            );
        }

        attempts.put(key, count + 1);

        return true;
    }

    public synchronized void resetAttempts(String email) {
        attempts.remove(normalize(email));
    }
}