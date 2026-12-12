
package com.pms.backend.service.impl;

import com.pms.backend.entity.User;
import com.pms.backend.enums.Role;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceImplTest {

    private JwtServiceImpl jwtService;
    private User user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtServiceImpl();

        ReflectionTestUtils.setField(
                jwtService, "secretKey",
                "my-test-secret-key-must-be-at-least-32-characters-long"
        );

        ReflectionTestUtils.setField(
                jwtService, "jwtExpiration", 3600000L
        );

        user = User.builder()
                .id(1L)
                .firstName("Siva")
                .email("siva@gmail.com")
                .password("password")
                .role(Role.STUDENT)
                .build();
    }

    @Test
    void generateTokenTest() {
        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void extractUserNameTest() {
        String token = jwtService.generateToken(user);

        assertEquals(
                "siva@gmail.com",
                jwtService.extractUserName(token)
        );
    }

    @Test
    void validTokenTest() {
        String token = jwtService.generateToken(user);

        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void invalidUserTokenTest() {
        String token = jwtService.generateToken(user);

        UserDetails anotherUser =
                org.springframework.security.core.userdetails.User
                        .withUsername("other@gmail.com")
                        .password("password")
                        .authorities("ROLE_STUDENT")
                        .build();

        assertFalse(jwtService.isTokenValid(token, anotherUser));
    }

    @Test
    void expiredTokenTest() {
        ReflectionTestUtils.setField(
                jwtService, "jwtExpiration", -1000L
        );

        String token = jwtService.generateToken(user);

        assertThrows(
                ExpiredJwtException.class,
                () -> jwtService.isTokenValid(token, user)
        );
    }
}
