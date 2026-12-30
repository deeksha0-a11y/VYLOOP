
package com.vyloop.backend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

@Service
public class MediaStorageService {

    private final Optional<Cloudinary> cloudinary;
    private final Path localRoot;

    public MediaStorageService(
            @Value("${CLOUDINARY_CLOUD_NAME:}") String cloudName,
            @Value("${CLOUDINARY_API_KEY:}") String apiKey,
            @Value("${CLOUDINARY_API_SECRET:}") String apiSecret,
            @Value("${vyloop.upload.dir:uploads}") String uploadDirectory,
            @Value("${vyloop.storage.mode:cloud}") String storageMode) {

        if ("local".equals(storageMode)) {
            this.cloudinary = Optional.empty();

        } else if ("cloud".equals(storageMode)) {

            if (cloudName.isBlank()
                    || apiKey.isBlank()
                    || apiSecret.isBlank()) {
                throw new IllegalStateException(
                        "Cloudinary credentials are missing. "
                        + "Check CLOUDINARY variables.");
            }

            Cloudinary client = new Cloudinary(
                    ObjectUtils.asMap(
                            "cloud_name", cloudName,
                            "api_key", apiKey,
                            "api_secret", apiSecret,
                            "secure", true
                    )
            );

            this.cloudinary = Optional.of(client);

        } else {
            throw new IllegalArgumentException(
                    "Unsupported media storage mode: " + storageMode);
        }

        this.localRoot = Paths.get(uploadDirectory)
                .toAbsolutePath()
                .normalize();
    }

    public void store(
            String objectKey,
            InputStream content,
            String contentType) throws IOException {

        validateKey(objectKey);

        try (InputStream input = content) {

            if (cloudinary.isPresent()) {

                try {
                    // Read the uploaded image into a byte array.
                    // Cloudinary supports byte[] as an upload parameter.
                    byte[] imageBytes = input.readAllBytes();

                    if (imageBytes.length == 0) {
                        throw new IOException("Uploaded image is empty");
                    }

                    cloudinary.get().uploader().upload(
                            imageBytes,
                            ObjectUtils.asMap(
                                    "public_id", publicId(objectKey),
                                    "asset_folder", assetFolder(objectKey),
                                    "resource_type", "image",
                                    "overwrite", true
                            )
                    );

                } catch (Exception exception) {
                    throw new IOException(
                            "Failed to upload image to Cloudinary",
                            exception);
                }

            } else {
                Path localPath = localPath(objectKey);

                Files.createDirectories(localPath.getParent());

                Files.copy(
                        input,
                        localPath,
                        StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    public StoredMedia read(String objectKey) throws IOException {

        validateKey(objectKey);

        if (cloudinary.isPresent()) {

            String imageUrl = cloudinary.get()
                    .url()
                    .secure(true)
                    .resourceType("image")
                    .type("upload")
                    .generate(publicId(objectKey));

            HttpURLConnection connection =
                    (HttpURLConnection) new URL(imageUrl)
                            .openConnection();

            connection.setConnectTimeout(10000);
            connection.setReadTimeout(20000);

            try {
                int status = connection.getResponseCode();

                if (status >= 200 && status < 300) {
                    String contentType = connection.getContentType();

                    try (InputStream input = connection.getInputStream()) {
                        return new StoredMedia(
                                input.readAllBytes(),
                                contentType);
                    }
                }

                if (status != HttpURLConnection.HTTP_NOT_FOUND) {
                    throw new IOException(
                            "Cloudinary image request failed: " + status);
                }

            } finally {
                connection.disconnect();
            }
        }

        // Keep local images available as a fallback.
        Path legacyPath = localPath(objectKey);

        if (Files.isRegularFile(legacyPath)) {
            return new StoredMedia(
                    Files.readAllBytes(legacyPath),
                    Files.probeContentType(legacyPath));
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Image not found");
    }

    public void delete(String objectKey) throws IOException {

        validateKey(objectKey);

        if (cloudinary.isPresent()) {
            try {
                cloudinary.get().uploader().destroy(
                        publicId(objectKey),
                        ObjectUtils.asMap(
                                "resource_type", "image",
                                "invalidate", true
                        )
                );

            } catch (Exception exception) {
                throw new IOException(
                        "Failed to delete image from Cloudinary",
                        exception);
            }
        }

        Files.deleteIfExists(localPath(objectKey));
    }

    public String keyFromUploadUrl(
            String uploadUrl,
            String expectedFolder) {

        String prefix = "/uploads/" + expectedFolder + "/";

        if (uploadUrl == null || !uploadUrl.startsWith(prefix)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid image path");
        }

        String filename = uploadUrl.substring(prefix.length());

        if (!filename.matches(
                "[0-9a-fA-F-]{36}\\.(jpg|jpeg|png|webp|gif)")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid image filename");
        }

        return expectedFolder + "/" + filename;
    }

    private String publicId(String objectKey) {

        int slash = objectKey.lastIndexOf('/');
        int dot = objectKey.lastIndexOf('.');

        return dot > slash
                ? objectKey.substring(slash + 1, dot)
                : objectKey.substring(slash + 1);
    }

    private String assetFolder(String objectKey) {

        if (objectKey.startsWith("posts/")) {
            return "vyloop/posts";
        }

        if (objectKey.startsWith("profile-pictures/")) {
            return "vyloop/profile-pictures";
        }

        throw new IllegalArgumentException(
                "Unsupported image folder: " + objectKey);
    }

    private void validateKey(String objectKey) {

        if (objectKey == null || objectKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid image path");
        }

        Path normalized = Paths.get(objectKey).normalize();

        if (normalized.isAbsolute()
                || normalized.startsWith("..")
                || !normalized.toString().replace('\\', '/')
                        .equals(objectKey)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid image path");
        }
    }

    private Path localPath(String objectKey) {

        Path path = localRoot.resolve(objectKey).normalize();

        if (!path.startsWith(localRoot)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid image path");
        }

        return path;
    }

    public record StoredMedia(byte[] content, String contentType) {
    }
}
