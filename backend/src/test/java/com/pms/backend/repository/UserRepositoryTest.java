
package com.pms.backend.repository;

import com.pms.backend.entity.User;
import com.pms.backend.enums.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User createUser() {
        return User.builder()
                .firstName("Siva")
                .lastName("Kumar")
                .email("siva@test.com")
                .password("password123")
                .role(Role.STUDENT)
                .build();
    }

    @Test
    void findByEmailTest() {
        userRepository.save(createUser());

        Optional<User> result =
                userRepository.findByEmail("siva@test.com");

        assertTrue(result.isPresent());
        assertEquals("Siva", result.get().getFirstName());
    }

    @Test
    void existsByEmailTest() {
        userRepository.save(createUser());

        assertTrue(userRepository.existsByEmail("siva@test.com"));
        assertFalse(userRepository.existsByEmail("unknown@test.com"));
    }

    @Test
    void findByIdTest() {
        User savedUser = userRepository.save(createUser());

        Optional<User> result =
                userRepository.findById(savedUser.getId());

        assertTrue(result.isPresent());
        assertEquals("siva@test.com", result.get().getEmail());
    }
}
