
package com.pms.backend.repository;

import com.pms.backend.entity.Otp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class OtpRepositoryTest {

    @Autowired
    private OtpRepository otpRepository;

    private Otp createOtp(String email) {
        return Otp.builder()
                .email(email)
                .otp("123456")
                .expiryTime(LocalDateTime.now().plusMinutes(5))
                .verified(false)
                .build();
    }

    @Test
    void findByEmailTest() {
        otpRepository.save(createOtp("siva@test.com"));

        Optional<Otp> result =
                otpRepository.findByEmail("siva@test.com");

        assertTrue(result.isPresent());
        assertEquals("123456", result.get().getOtp());
    }

    @Test
    void deleteByEmailTest() {
        otpRepository.save(createOtp("siva@test.com"));

        otpRepository.deleteByEmail("siva@test.com");

        assertFalse(otpRepository.findByEmail("siva@test.com").isPresent());
    }
}
