package com.vyloop.backend.controller;

import com.vyloop.backend.service.MediaStorageService;
import com.vyloop.backend.service.MediaStorageService.StoredMedia;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@RestController
public class ProfileMediaController {

    private final MediaStorageService mediaStorageService;

    public ProfileMediaController(MediaStorageService mediaStorageService) {
        this.mediaStorageService = mediaStorageService;
    }

    @GetMapping("/uploads/profile-pictures/{filename}")
    public ResponseEntity<byte[]> getProfilePicture(
            @PathVariable String filename) throws IOException {

        String key = mediaStorageService.keyFromUploadUrl(
                "/uploads/profile-pictures/" + filename,
                "profile-pictures");
        StoredMedia media = mediaStorageService.read(key);

        MediaType contentType = media.contentType() == null
                ? MediaType.APPLICATION_OCTET_STREAM
                : MediaType.parseMediaType(media.contentType());

        return ResponseEntity.ok()
                .contentType(contentType)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS)
                        .cachePublic())
                .header("X-Content-Type-Options", "nosniff")
                .body(media.content());
    }
}
