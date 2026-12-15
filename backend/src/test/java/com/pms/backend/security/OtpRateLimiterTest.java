package com.pms.backend.security;

import com.pms.backend.exception.OtpRateLimitException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OtpRateLimiterTest {

    private OtpRateLimiter rateLimiter;

    private static final String EMAIL = "student@college.edu.in";

    @BeforeEach
    void setUp() {
        rateLimiter = new OtpRateLimiter();
    }

    @Test
    void shouldAllowFirstOtpRequest() {
        assertDoesNotThrow(() ->
                rateLimiter.checkRequest(EMAIL));
    }

    @Test
    void shouldBlockImmediateResend() {
        rateLimiter.checkRequest(EMAIL);

        assertThrows(OtpRateLimitException.class,
                () -> rateLimiter.checkRequest(EMAIL));
    }

    @Test
    void shouldAllowDifferentEmails() {
        rateLimiter.checkRequest(EMAIL);

        assertDoesNotThrow(() ->
                rateLimiter.checkRequest("other@college.edu.in"));
    }

    @Test
    void shouldBlockSixthVerificationAttempt() {
        rateLimiter.checkRequest(EMAIL);

        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimiter.allowVerification(EMAIL));
        }

        assertThrows(OtpRateLimitException.class,
                () -> rateLimiter.allowVerification(EMAIL));
    }

    @Test
    void shouldResetVerificationAttempts() {
        rateLimiter.checkRequest(EMAIL);

        for (int i = 0; i < 5; i++) {
            rateLimiter.allowVerification(EMAIL);
        }

        rateLimiter.resetAttempts(EMAIL);

        assertTrue(rateLimiter.allowVerification(EMAIL));
    }

    @Test
    void shouldHandleEmailCaseInsensitively() {
        rateLimiter.checkRequest(EMAIL);

        assertThrows(OtpRateLimitException.class,
                () -> rateLimiter.checkRequest(
                        "STUDENT@college.edu.in"));
    }

    @Test
    void shouldEnforceGlobalHourlyLimit() {
        for (int i = 0; i < 50; i++) {
            rateLimiter.checkRequest(
                    "student" + i + "@college.edu.in");
        }

        assertThrows(OtpRateLimitException.class,
                () -> rateLimiter.checkRequest(
                        "extra@college.edu.in"));
    }
}