package com.pms.backend.controller;

import com.pms.backend.dto.response.SavedDriveResponse;
import com.pms.backend.service.SavedDriveService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/saved")
@RequiredArgsConstructor
public class SavedDriveController {

    private final SavedDriveService savedDriveService;

    @PostMapping("/{driveId}")
    public ResponseEntity<SavedDriveResponse> saveDrive(
            @PathVariable Long driveId) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedDriveService.saveDrive(driveId));
    }

    @GetMapping
    public ResponseEntity<List<SavedDriveResponse>> getSavedDrives() {

        return ResponseEntity.ok(savedDriveService.getSavedDrives());
    }

    @DeleteMapping("/{driveId}")
    public ResponseEntity<Void> removeSavedDrive(
            @PathVariable Long driveId) {

        savedDriveService.removeSavedDrive(driveId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{driveId}/exists")
    public ResponseEntity<Boolean> isDriveSaved(
            @PathVariable Long driveId) {

        return ResponseEntity.ok(
                savedDriveService.isDriveSaved(driveId));
    }
}
