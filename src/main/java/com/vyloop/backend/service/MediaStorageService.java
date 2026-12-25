package com.vyloop.backend.service;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.Bucket;
import com.google.firebase.cloud.StorageClient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

@Service
public class MediaStorageService {

    private final Optional<Bucket> bucket;
    private final Path localRoot;

    public MediaStorageService(
            Optional<StorageClient> storageClient,
            @Value("${vyloop.upload.dir:uploads}") String uploadDirectory,
            @Value("${vyloop.storage.mode:cloud}") String storageMode) {
        if ("local".equals(storageMode)) {
            this.bucket = Optional.empty();
        } else if ("cloud".equals(storageMode)) {
            this.bucket = Optional.of(storageClient
                    .orElseThrow(() -> new IllegalStateException(
                            "Firebase Storage is required in cloud mode"))
                    .bucket());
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
            if (bucket.isPresent()) {
                bucket.get().create(objectKey, input, contentType);
            } else {
                Path localPath = localPath(objectKey);
                Files.createDirectories(localPath.getParent());
                Files.copy(input, localPath,
                        StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    public StoredMedia read(String objectKey) throws IOException {
        validateKey(objectKey);

        if (bucket.isPresent()) {
            Blob blob = bucket.get().get(objectKey);
            if (blob != null) {
                return new StoredMedia(
                        blob.getContent(),
                        blob.getContentType());
            }
        }

        Path legacyPath = localPath(objectKey);
        if (Files.isRegularFile(legacyPath)) {
            return new StoredMedia(
                    Files.readAllBytes(legacyPath),
                    Files.probeContentType(legacyPath));
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Image not found");
    }

    public void delete(String objectKey) throws IOException {
        validateKey(objectKey);
        if (bucket.isPresent()) {
            bucket.get().getStorage().delete(
                    bucket.get().getName(), objectKey);
        }

        Files.deleteIfExists(localPath(objectKey));
    }

    public String keyFromUploadUrl(
            String uploadUrl,
            String expectedFolder) {

        String prefix = "/uploads/" + expectedFolder + "/";
        if (uploadUrl == null || !uploadUrl.startsWith(prefix)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid image path");
        }

        String filename = uploadUrl.substring(prefix.length());
        if (!filename.matches(
                "[0-9a-fA-F-]{36}\\.(jpg|png|webp|gif)")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid image filename");
        }

        return expectedFolder + "/" + filename;
    }

    private void validateKey(String objectKey) {
        if (objectKey == null || objectKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid image path");
        }

        Path normalized = Paths.get(objectKey).normalize();
        if (normalized.isAbsolute()
                || normalized.startsWith("..")
                || !normalized.toString().replace('\\', '/')
                        .equals(objectKey)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid image path");
        }
    }

    private Path localPath(String objectKey) {
        Path path = localRoot.resolve(objectKey).normalize();
        if (!path.startsWith(localRoot)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid image path");
        }
        return path;
    }

    public record StoredMedia(byte[] content, String contentType) {
    }
}
