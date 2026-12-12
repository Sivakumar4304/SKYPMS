package com.pms.backend.controller;

import com.pms.backend.dto.response.SavedDriveResponse;
import com.pms.backend.service.SavedDriveService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SavedDriveControllerTest {

    @Mock
    private SavedDriveService savedDriveService;

    @InjectMocks
    private SavedDriveController controller;

    @Test
    void saveDriveTest() {
        SavedDriveResponse response = mock(SavedDriveResponse.class);
        when(savedDriveService.saveDrive(1L)).thenReturn(response);

        ResponseEntity<SavedDriveResponse> result = controller.saveDrive(1L);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void getSavedDrivesTest() {
        List<SavedDriveResponse> response =
                List.of(mock(SavedDriveResponse.class));
        when(savedDriveService.getSavedDrives()).thenReturn(response);

        ResponseEntity<List<SavedDriveResponse>> result =
                controller.getSavedDrives();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void removeSavedDriveTest() {
        ResponseEntity<Void> result = controller.removeSavedDrive(1L);

        verify(savedDriveService).removeSavedDrive(1L);
        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
    }

    @Test
    void isDriveSavedTest() {
        when(savedDriveService.isDriveSaved(1L)).thenReturn(true);

        ResponseEntity<Boolean> result = controller.isDriveSaved(1L);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(true, result.getBody());
    }
}