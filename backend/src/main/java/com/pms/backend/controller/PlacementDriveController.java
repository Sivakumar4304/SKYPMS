
package com.pms.backend.controller;

import com.pms.backend.dto.PlacementDriveRequest;
import com.pms.backend.entity.PlacementDrive;
import com.pms.backend.enums.Branch;
import com.pms.backend.service.PlacementDriveService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/drives")
@RequiredArgsConstructor
public class PlacementDriveController {

    private final PlacementDriveService driveService;

    @PostMapping
    public ResponseEntity<PlacementDrive> createDrive(
            @Valid @RequestBody PlacementDriveRequest request) {

        return new ResponseEntity<>(
                driveService.createDrive(request),
                HttpStatus.CREATED
        );
    }

    // Module 13: Search, filters, and pagination
    @GetMapping
    public ResponseEntity<Page<PlacementDrive>> getAllDrives(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String location,
            @RequestParam(name = "package", required = false)
            String packageText,
            @RequestParam(required = false)
            LocalDateTime deadlineBefore,
            @RequestParam(required = false)
            LocalDateTime deadlineAfter,
            @RequestParam(required = false) Integer graduationYear,
            @RequestParam(required = false) Branch branch) {

        return ResponseEntity.ok(
                driveService.searchDrives(
                        page,
                        size,
                        company,
                        role,
                        location,
                        packageText,
                        deadlineBefore,
                        deadlineAfter,
                        graduationYear,
                        branch
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlacementDrive> getDriveById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                driveService.getDriveById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlacementDrive> updateDrive(
            @PathVariable Long id,
            @Valid @RequestBody PlacementDriveRequest request) {

        return ResponseEntity.ok(
                driveService.updateDrive(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDrive(
            @PathVariable Long id) {

        driveService.deleteDrive(id);

        return ResponseEntity.ok(
                "Placement Drive deleted successfully."
        );
    }
}
