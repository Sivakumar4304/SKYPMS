
package com.pms.backend.controller;

import com.pms.backend.dto.PlacementDriveRequest;
import com.pms.backend.entity.PlacementDrive;
import com.pms.backend.enums.Branch;
import com.pms.backend.service.PlacementDriveService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlacementDriveControllerTest {

    @Mock
    private PlacementDriveService driveService;

    @InjectMocks
    private PlacementDriveController controller;

    @Test
    void createDriveTest() {
        PlacementDriveRequest request = mock(PlacementDriveRequest.class);
        PlacementDrive drive = mock(PlacementDrive.class);

        when(driveService.createDrive(request)).thenReturn(drive);

        ResponseEntity<PlacementDrive> response =
                controller.createDrive(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(drive, response.getBody());
        verify(driveService).createDrive(request);
    }

    @Test
    void getAllDrivesTest() {
        Page<PlacementDrive> page =
                new PageImpl<>(List.of(mock(PlacementDrive.class)));

        when(driveService.searchDrives(
                0, 10, null, null, null, null,
                null, null, null, null
        )).thenReturn(page);

        ResponseEntity<Page<PlacementDrive>> response =
                controller.getAllDrives(
                        0, 10, null, null, null, null,
                        null, null, null, null
                );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(page, response.getBody());

        verify(driveService).searchDrives(
                0, 10, null, null, null, null,
                null, null, null, null
        );
    }

    @Test
    void getDriveByIdTest() {
        PlacementDrive drive = mock(PlacementDrive.class);

        when(driveService.getDriveById(1L)).thenReturn(drive);

        ResponseEntity<PlacementDrive> response =
                controller.getDriveById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(drive, response.getBody());
        verify(driveService).getDriveById(1L);
    }

    @Test
    void updateDriveTest() {
        PlacementDriveRequest request = mock(PlacementDriveRequest.class);
        PlacementDrive drive = mock(PlacementDrive.class);

        when(driveService.updateDrive(1L, request)).thenReturn(drive);

        ResponseEntity<PlacementDrive> response =
                controller.updateDrive(1L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(drive, response.getBody());
        verify(driveService).updateDrive(1L, request);
    }

    @Test
    void deleteDriveTest() {
        ResponseEntity<String> response = controller.deleteDrive(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Placement Drive deleted successfully.",
                response.getBody());

        verify(driveService).deleteDrive(1L);
    }
}
