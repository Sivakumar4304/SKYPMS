package com.pms.backend.repository;

import com.pms.backend.entity.Notification;
import com.pms.backend.entity.User;
import com.pms.backend.enums.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class NotificationRepositoryTest {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByUserOrderByCreatedAtDescTest() {

        User user = userRepository.save(User.builder()
                .firstName("Siva")
                .lastName("Kumar")
                .email("notification@test.com")
                .password("password123")
                .role(Role.STUDENT)
                .build());



        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle("Test Notification");
        notification.setMessage("This is a test notification");

        notificationRepository.save(notification);

        List<Notification> result =
                notificationRepository
                        .findByUserOrderByCreatedAtDesc(user);

        assertEquals(1, result.size());
        assertEquals(user.getId(), result.get(0).getUser().getId());
    }
}