package com.vyloop.backend.service;

import com.google.cloud.storage.Bucket;
import com.google.firebase.cloud.StorageClient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MediaStorageServiceTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void acceptsOnlyGeneratedUploadFilenamesInExpectedFolder() {
        StorageClient storageClient = mock(StorageClient.class);
        when(storageClient.bucket()).thenReturn(mock(Bucket.class));
        MediaStorageService service =
                new MediaStorageService(
                        Optional.of(storageClient), "uploads", "cloud");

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
                        Optional.empty(),
                        temporaryDirectory.toString(),
                        "local");
        String objectKey =
                "posts/123e4567-e89b-12d3-a456-426614174000.jpg";
        byte[] content = "image".getBytes();
        Path storedFile = temporaryDirectory.resolve(objectKey);

        service.store(objectKey, new ByteArrayInputStream(content), "image/jpeg");

        assertTrue(Files.exists(storedFile));
        assertEquals(content.length, service.read(objectKey).content().length);

        service.delete(objectKey);

        assertFalse(Files.exists(storedFile));
    }
}
