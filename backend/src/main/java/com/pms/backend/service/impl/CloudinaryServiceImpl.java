
package com.pms.backend.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.pms.backend.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CloudinaryServiceImpl implements CloudinaryService {

    private final Cloudinary cloudinary;

    @Override
    public String uploadImage(MultipartFile file) {
        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.emptyMap()
            );

            return result.get("secure_url").toString();

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image", e);
        }
    }

    @Override
    public String uploadResume(MultipartFile file) {
        try {
            String filename = file.getOriginalFilename();

            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "resource_type", "raw",
                            "folder", "pms/resumes",
                            "use_filename", true,
                            "unique_filename", true,
                            "public_id", filename,
                            "overwrite", true
                    )
            );

            return result.get("secure_url").toString();

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload resume", e);
        }
    }

    @Override
    public String uploadOfferLetter(MultipartFile file) {
        try {
            String publicId = UUID.randomUUID().toString();

            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "resource_type", "raw",
                            "folder", "pms/offer-letters",
                            "public_id", publicId,
                            "overwrite", false
                    )
            );

            return result.get("secure_url").toString();

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to upload offer letter", e
            );
        }
    }

    @Override
    public void deleteFile(String url, String resourceType) {
        try {
            if (url == null || url.isBlank()) {
                return;
            }

            String marker = "/upload/";
            int uploadIndex = url.indexOf(marker);

            if (uploadIndex == -1) {
                throw new IllegalArgumentException(
                        "Invalid Cloudinary URL"
                );
            }

            String publicId = url.substring(
                    uploadIndex + marker.length()
            );

            // Remove version, for example v1784457420/
            publicId = publicId.replaceFirst("^v\\d+/", "");

            // Remove query parameters
            int queryIndex = publicId.indexOf("?");
            if (queryIndex != -1) {
                publicId = publicId.substring(0, queryIndex);
            }

            // Image public IDs normally exclude their extension.
            if ("image".equals(resourceType)) {
                publicId = publicId.replaceFirst("\\.[^.]+$", "");
            }

            Map<?, ?> result = cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap(
                            "resource_type", resourceType
                    )
            );

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to delete file from Cloudinary", e
            );
        }
    }
}
