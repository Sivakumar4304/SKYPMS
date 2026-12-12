package com.pms.backend.service;

import com.pms.backend.dto.response.SavedDriveResponse;
import java.util.List;

public interface SavedDriveService {

    SavedDriveResponse saveDrive(Long driveId);

    List<SavedDriveResponse> getSavedDrives();

    void removeSavedDrive(Long driveId);

    boolean isDriveSaved(Long driveId);
}