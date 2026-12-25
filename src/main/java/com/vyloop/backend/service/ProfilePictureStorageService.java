
package com.vyloop.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;

@Service
public class ProfilePictureStorageService {

    private final MediaStorageService mediaStorageService;

    public ProfilePictureStorageService(
            MediaStorageService mediaStorageService) {
        this.mediaStorageService = mediaStorageService;
    }

    private static final Set<String> ALLOWED_TYPES =
            Set.of("image/jpeg", "image/png");

    public String store(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select an image");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Image size must be 5MB or less");
        }

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException(
                    "Only JPG and PNG images are allowed");
        }

        BufferedImage image;
        try (var input = file.getInputStream()) {
            image = ImageIO.read(input);
        }

        if (image == null ||
                image.getWidth() > 6000 ||
                image.getHeight() > 6000) {
            throw new IllegalArgumentException("Invalid image file");
        }

        String extension = file.getContentType().equals("image/png")
                ? ".png" : ".jpg";

        String filename = UUID.randomUUID() + extension;

        mediaStorageService.store(
                "profile-pictures/" + filename,
                file.getInputStream(),
                file.getContentType());

        return "/uploads/profile-pictures/" + filename;
    }
}
