package com.vyloop.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class MediaStorageServiceTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void acceptsOnlyGeneratedUploadFilenamesInExpectedFolder() {

        MediaStorageService service =
                new MediaStorageService(
                        "",
                        "",
                        "",
                        "uploads",
                        "local");

        assertEquals(
                "posts/123e4567-e89b-12d3-a456-426614174000.jpg",
                service.keyFromUploadUrl(
                        "/uploads/posts/123e4567-e89b-12d3-a456-426614174000.jpg",
                        "posts"));

        assertThrows(
                ResponseStatusException.class,
                () -> service.keyFromUploadUrl(
                        "/uploads/profile-pictures/123e4567-e89b-12d3-a456-426614174000.jpg",
                        "posts"));

        assertThrows(
                ResponseStatusException.class,
                () -> service.keyFromUploadUrl(
                        "/uploads/posts/../private.jpg",
                        "posts"));
    }

    @Test
    void storesAndDeletesMediaLocallyInLocalMode() throws Exception {

        MediaStorageService service =
                new MediaStorageService(
                        "",
                        "",
                        "",
                        temporaryDirectory.toString(),
                        "local");

        String objectKey =
                "posts/123e4567-e89b-12d3-a456-426614174000.jpg";

        byte[] content = "image".getBytes();

        Path storedFile = temporaryDirectory.resolve(objectKey);

        service.store(
                objectKey,
                new ByteArrayInputStream(content),
                "image/jpeg");

        assertTrue(Files.exists(storedFile));

        assertEquals(
                content.length,
                service.read(objectKey).content().length);

        service.delete(objectKey);

        assertFalse(Files.exists(storedFile));
    }
}