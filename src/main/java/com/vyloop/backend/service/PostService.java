
package com.vyloop.backend.service;

import com.vyloop.backend.dto.PostResponse;
import com.vyloop.backend.model.Post;
import com.vyloop.backend.model.PostLike;
import com.vyloop.backend.model.PostComment;
import com.vyloop.backend.model.User;
import com.vyloop.backend.model.FriendRequestStatus;
import com.vyloop.backend.model.FriendConnection;

import com.vyloop.backend.repository.PostRepository;
import com.vyloop.backend.repository.PostLikeRepository;
import com.vyloop.backend.repository.PostCommentRepository;
import com.vyloop.backend.repository.UserRepository;
import com.vyloop.backend.repository.FriendConnectionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final PostLikeRepository likeRepository;
    private final PostCommentRepository commentRepository;
    private final UserRepository userRepository;
    private final FriendConnectionRepository friendRepository;
    private final NotificationService notificationService;

    public PostService(
            PostRepository postRepository,
            PostLikeRepository likeRepository,
            PostCommentRepository commentRepository,
            UserRepository userRepository,
            FriendConnectionRepository friendRepository,
            NotificationService notificationService) {

        this.postRepository = postRepository;
        this.likeRepository = likeRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.friendRepository = friendRepository;
        this.notificationService = notificationService;
    }

    private LocalDateTime expiryCutoff() {
        return LocalDateTime.now().minusHours(24);
    }

    // Add streaks without changing points.
    private void addStreaks(User user, int amount) {
        int current = user.getStreaks() == null
                ? 0 : user.getStreaks();

        user.setStreaks(current + amount);
        userRepository.save(user);
    }

    // Create a new post and notify people who can view it.
    @Transactional
    public PostResponse createPost(
            String email,
            String caption,
            String imageUrl,
            Post.Audience audience,
            Set<Long> recipientIds) {

        User owner = findUser(email);

        Post post = new Post();
        post.setUser(owner);
        post.setCaption(caption == null ? "" : caption.trim());
        post.setImageUrl(imageUrl);
        post.setAudience(audience);

        if (audience == Post.Audience.SELECTED_FRIENDS) {

            if (recipientIds == null || recipientIds.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Select at least one friend");
            }

            Set<User> recipients = new HashSet<>();

            for (Long recipientId : recipientIds) {

                User recipient = userRepository.findById(recipientId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Friend not found"));

                boolean accepted =
                        friendRepository.existsBySenderIdAndReceiverIdAndStatus(
                                owner.getId(),
                                recipientId,
                                FriendRequestStatus.ACCEPTED)
                        || friendRepository.existsBySenderIdAndReceiverIdAndStatus(
                                recipientId,
                                owner.getId(),
                                FriendRequestStatus.ACCEPTED);

                if (!accepted) {
                    throw new ResponseStatusException(
                            HttpStatus.FORBIDDEN,
                            "You can only share with accepted friends");
                }

                recipients.add(recipient);
            }

            post.setRecipients(recipients);
        }

        // Save post before awarding streaks.
        Post saved = postRepository.save(post);

        // Find everyone eligible to receive this photo.
        Set<User> notificationRecipients = new HashSet<>();

        if (audience == Post.Audience.SELECTED_FRIENDS) {

            notificationRecipients.addAll(saved.getRecipients());

        } else {

            List<FriendConnection> connections =
                    friendRepository.findAllForUser(
                            owner.getId(),
                            FriendRequestStatus.ACCEPTED);

            for (FriendConnection connection : connections) {

                User friend = connection.getSender()
                        .getId().equals(owner.getId())
                        ? connection.getReceiver()
                        : connection.getSender();

                notificationRecipients.add(friend);
            }
        }

        // Owner receives +2 for sharing a photo.
        addStreaks(owner, 2);

        // Each eligible recipient receives +1.
        for (User recipient : notificationRecipients) {

            if (!recipient.getId().equals(owner.getId())) {
                addStreaks(recipient, 1);
            }

            notificationService.createPostNotification(
                    recipient,
                    owner,
                    "POST",
                    saved.getId(),
                    owner.getName() + " shared a new photo."
            );
        }

        return toResponse(saved, owner.getId());
    }

    // Get posts visible to the logged-in user.
    @Transactional(readOnly = true)
    public Page<PostResponse> getFeed(String email, Pageable pageable) {

        User viewer = findUser(email);
        Page<Post> feed = postRepository.findVisiblePosts(
                viewer.getId(), expiryCutoff(), pageable);

        if (feed.isEmpty()) {
            return feed.map(post -> toResponse(post, viewer.getId()));
        }

        List<Long> postIds = new ArrayList<>();
        for (Post post : feed.getContent()) {
            if (post != null && post.getId() != null) {
                postIds.add(post.getId());
            }
        }

        Map<Long, Long> likeCounts = new HashMap<>();
        for (PostLikeRepository.PostLikeCount count
                : likeRepository.countByPostIds(postIds)) {
            if (count != null
                    && count.getPostId() != null
                    && count.getLikeCount() != null) {
                likeCounts.put(count.getPostId(), count.getLikeCount());
            }
        }

        Map<Long, Long> commentCounts = new HashMap<>();
        for (PostCommentRepository.PostCommentCount count
                : commentRepository.countByPostIds(postIds)) {
            if (count != null
                    && count.getPostId() != null
                    && count.getCommentCount() != null) {
                commentCounts.put(
                        count.getPostId(), count.getCommentCount());
            }
        }

        Set<Long> likedPostIds = Set.copyOf(
                likeRepository.findLikedPostIds(postIds, viewer.getId()));

        return feed.map(post -> toResponse(
                post,
                likeCounts.getOrDefault(post.getId(), 0L),
                likedPostIds.contains(post.getId()),
                commentCounts.getOrDefault(post.getId(), 0L)));
    }

    // Get an image only if the user can view its post.
    @Transactional(readOnly = true)
    public String getVisiblePostImage(String email, Long postId) {

        User viewer = findUser(email);
        Post post = findVisiblePost(viewer.getId(), postId);

        return post.getImageUrl();
    }

    // Like a post and notify its owner.
    @Transactional
    public void likePost(String email, Long postId) {

        User user = findUser(email);
        Post post = findVisiblePost(user.getId(), postId);

        if (likeRepository.existsByPostIdAndUserId(
                postId, user.getId())) {
            return;
        }

        PostLike like = new PostLike();
        like.setPost(post);
        like.setUser(user);

        likeRepository.save(like);

        notificationService.createPostNotification(
                post.getUser(),
                user,
                "LIKE",
                post.getId(),
                user.getName() + " liked your photo."
        );
    }

    // Unlike a post.
    @Transactional
    public void unlikePost(String email, Long postId) {

        User user = findUser(email);
        findVisiblePost(user.getId(), postId);

        likeRepository.deleteByPostIdAndUserId(
                postId, user.getId());
    }

    // Add a comment and notify the post owner.
    @Transactional
    public CommentResponse addComment(
            String email,
            Long postId,
            String content) {

        User user = findUser(email);
        Post post = findVisiblePost(user.getId(), postId);

        if (content == null || content.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Comment cannot be empty");
        }

        if (content.trim().length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Comment cannot exceed 500 characters");
        }

        PostComment comment = new PostComment();
        comment.setPost(post);
        comment.setUser(user);
        comment.setContent(content.trim());

        PostComment saved = commentRepository.save(comment);

        String notificationMessage =
                user.getName() + " commented on your photo: "
                        + saved.getContent();

        if (notificationMessage.length() > 500) {
            notificationMessage =
                    notificationMessage.substring(0, 497) + "...";
        }

        notificationService.createPostNotification(
                post.getUser(),
                user,
                "COMMENT",
                post.getId(),
                notificationMessage
        );

        return toCommentResponse(saved);
    }

    // Get comments for a visible post.
    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(
            String email,
            Long postId) {

        User user = findUser(email);
        findVisiblePost(user.getId(), postId);

        return commentRepository
                .findByPostIdOrderByCreatedAtAsc(postId)
                .stream()
                .map(this::toCommentResponse)
                .toList();
    }

    // Delete a post. Only its owner can delete it.
    @Transactional
    public String deletePost(String email, Long postId) {

        User user = findUser(email);

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Post not found"));

        if (!post.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the post owner can delete this post");
        }

        String imageUrl = post.getImageUrl();

        postRepository.delete(post);

        return imageUrl;
    }

    // Find a user by email.
    private User findUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));
    }

    // Check whether a user is allowed to view a post.
    private Post findVisiblePost(Long userId, Long postId) {

        return postRepository.findVisiblePostById(
                        userId, postId, expiryCutoff())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Post is unavailable or you do not have permission"));
    }

    // Convert a post into its API response.
    private PostResponse toResponse(Post post, Long viewerId) {
        return toResponse(
                post,
                likeRepository.countByPostId(post.getId()),
                likeRepository.existsByPostIdAndUserId(
                        post.getId(), viewerId),
                commentRepository.countByPostId(post.getId()));
    }

    private PostResponse toResponse(
            Post post,
            long likeCount,
            boolean likedByViewer,
            long commentCount) {

        User owner = post.getUser();

        List<Long> recipientIds = new ArrayList<>();
        for (User recipient : post.getRecipients()) {
            if (recipient != null
                    && recipient.getId() != null) {
                recipientIds.add(recipient.getId());
            }
        }

        return new PostResponse(
                post.getId(),
                owner.getId(),
                owner.getName(),
                owner.getProfilePictureUrl(),
                post.getCaption(),
                "/api/posts/" + post.getId() + "/image",
                post.getAudience().name(),
                post.getCreatedAt(),
                recipientIds,
                likeCount,
                likedByViewer,
                commentCount
        );
    }

    // Convert a comment into its API response.
    private CommentResponse toCommentResponse(PostComment comment) {

        return new CommentResponse(
                comment.getId(),
                comment.getUser().getId(),
                comment.getUser().getName(),
                comment.getContent(),
                comment.getCreatedAt()
        );
    }

    public record CommentResponse(
            Long id,
            Long userId,
            String userName,
            String content,
            LocalDateTime createdAt
    ) {
    }
}
