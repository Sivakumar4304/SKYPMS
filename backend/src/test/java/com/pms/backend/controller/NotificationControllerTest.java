package com.pms.backend.controller;

import com.pms.backend.dto.request.NotificationRequest;
import com.pms.backend.dto.response.NotificationResponse;
import com.pms.backend.service.NotificationService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NotificationController controller;

    @Test
    void createNotificationTest() {
        NotificationRequest request = mock(NotificationRequest.class);
        NotificationResponse response = mock(NotificationResponse.class);

        when(notificationService.createNotification(request)).thenReturn(response);

        assertEquals(response, controller.createNotification(request));
    }

    @Test
    void getUserNotificationsTest() {
        List<NotificationResponse> response =
                List.of(mock(NotificationResponse.class));

        when(notificationService.getUserNotifications(1L)).thenReturn(response);

        assertEquals(response, controller.getUserNotifications(1L));
    }

    @Test
    void markAsReadTest() {
        NotificationResponse response = mock(NotificationResponse.class);

        when(notificationService.markAsRead(1L)).thenReturn(response);

        assertEquals(response, controller.markAsRead(1L));
    }

    @Test
    void deleteNotificationTest() {
        String result = controller.deleteNotification(1L);

        verify(notificationService).deleteNotification(1L);
        assertEquals("Notification deleted successfully", result);
    }
}