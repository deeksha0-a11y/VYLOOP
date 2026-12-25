
package com.vyloop.backend.controller;

import com.vyloop.backend.dto.PostResponse;
import com.vyloop.backend.dto.PageResponse;
import com.vyloop.backend.model.Post;
import com.vyloop.backend.service.MediaStorageService;
import com.vyloop.backend.service.MediaStorageService.StoredMedia;
import com.vyloop.backend.service.PostService;
import com.vyloop.backend.service.PostService.CommentResponse;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import com.vyloop.backend.util.PageRequests;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final MediaStorageService mediaStorageService;

    public PostController(
            PostService postService,
            MediaStorageService mediaStorageService) {
        this.postService = postService;
        this.mediaStorageService = mediaStorageService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponse createPost(
            Authentication authentication,
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "caption", required = false) String caption,
            @RequestParam("audience") Post.Audience audience,
            @RequestParam(value = "recipientIds", required = false)
                    Set<Long> recipientIds) throws IOException {

        if (image == null || image.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please select a photo");
        }

        if (image.getSize() > 10 * 1024 * 1024) {
            throw new ResponseStatusException(
                    HttpStatus.CONTENT_TOO_LARGE,
                    "Photo must be under 10 MB");
        }

        String contentType = image.getContentType();

        String extension = switch (contentType == null ? "" : contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported image format");
        };

        String filename = UUID.randomUUID() + extension;
        mediaStorageService.store(
                "posts/" + filename,
                image.getInputStream(),
                contentType);

        String imageUrl = "/uploads/posts/" + filename;

        try {
            return postService.createPost(
                    authentication.getName(),
                    caption,
                    imageUrl,
                    audience,
                    recipientIds
            );
        } catch (RuntimeException exception) {
            try {
                mediaStorageService.delete("posts/" + filename);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    @GetMapping
    public PageResponse<PostResponse> getFeed(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return PageResponse.from(postService.getFeed(
                authentication.getName(),
                PageRequests.of(page, size,
                        Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @GetMapping("/{postId}/image")
    public ResponseEntity<byte[]> getPostImage(
            Authentication authentication,
            @PathVariable Long postId) throws IOException {

        String imageUrl = postService.getVisiblePostImage(
                authentication.getName(), postId);

        String objectKey = mediaStorageService.keyFromUploadUrl(
                    imageUrl, "posts");
        StoredMedia media = mediaStorageService.read(objectKey);

        MediaType mediaType = media.contentType() == null
                ? MediaType.APPLICATION_OCTET_STREAM
                : MediaType.parseMediaType(media.contentType());

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                .header("X-Content-Type-Options", "nosniff")
                .body(media.content());
    }

    @PostMapping("/{postId}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void likePost(
            Authentication authentication,
            @PathVariable Long postId) {

        postService.likePost(authentication.getName(), postId);
    }

    @DeleteMapping("/{postId}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlikePost(
            Authentication authentication,
            @PathVariable Long postId) {

        postService.unlikePost(authentication.getName(), postId);
    }

    @PostMapping("/{postId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse addComment(
            Authentication authentication,
            @PathVariable Long postId,
            @RequestBody CommentRequest request) {

        return postService.addComment(
                authentication.getName(),
                postId,
                request.content()
        );
    }

    @GetMapping("/{postId}/comments")
    public List<CommentResponse> getComments(
            Authentication authentication,
            @PathVariable Long postId) {

        return postService.getComments(
                authentication.getName(), postId);
    }

    @DeleteMapping("/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(
            Authentication authentication,
            @PathVariable Long postId) throws IOException {

        String imageUrl = postService.deletePost(
                authentication.getName(), postId);

        String objectKey = mediaStorageService.keyFromUploadUrl(
            imageUrl, "posts");
        mediaStorageService.delete(objectKey);
    }

    public record CommentRequest(String content) {
    }
}
