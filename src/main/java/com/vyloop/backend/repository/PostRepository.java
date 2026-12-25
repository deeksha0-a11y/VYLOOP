
package com.vyloop.backend.repository;

import com.vyloop.backend.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    @Query(value = """
        SELECT DISTINCT p FROM Post p
        LEFT JOIN p.recipients r
        WHERE p.createdAt > :cutoff
          AND (
               p.user.id = :userId

               OR (
                    p.audience =
                        com.vyloop.backend.model.Post.Audience.ALL_FRIENDS
                    AND EXISTS (
                        SELECT f.id FROM FriendConnection f
                        WHERE f.status =
                            com.vyloop.backend.model.FriendRequestStatus.ACCEPTED
                        AND (
                            (f.sender.id = :userId
                             AND f.receiver.id = p.user.id)
                            OR
                            (f.receiver.id = :userId
                             AND f.sender.id = p.user.id)
                        )
                    )
               )

               OR (
                    p.audience =
                        com.vyloop.backend.model.Post.Audience.SELECTED_FRIENDS
                    AND r.id = :userId
                    AND EXISTS (
                        SELECT f.id FROM FriendConnection f
                        WHERE f.status =
                            com.vyloop.backend.model.FriendRequestStatus.ACCEPTED
                        AND (
                            (f.sender.id = :userId
                             AND f.receiver.id = p.user.id)
                            OR
                            (f.receiver.id = :userId
                             AND f.sender.id = p.user.id)
                        )
                    )
               )
          )
        ORDER BY p.createdAt DESC
        """,
        countQuery = """
        SELECT COUNT(DISTINCT p.id) FROM Post p
        LEFT JOIN p.recipients r
        WHERE p.createdAt > :cutoff
          AND (
               p.user.id = :userId
               OR (
                    p.audience =
                        com.vyloop.backend.model.Post.Audience.ALL_FRIENDS
                    AND EXISTS (
                        SELECT f.id FROM FriendConnection f
                        WHERE f.status =
                            com.vyloop.backend.model.FriendRequestStatus.ACCEPTED
                        AND (
                            (f.sender.id = :userId
                             AND f.receiver.id = p.user.id)
                            OR
                            (f.receiver.id = :userId
                             AND f.sender.id = p.user.id)
                        )
                    )
               )
               OR (
                    p.audience =
                        com.vyloop.backend.model.Post.Audience.SELECTED_FRIENDS
                    AND r.id = :userId
                    AND EXISTS (
                        SELECT f.id FROM FriendConnection f
                        WHERE f.status =
                            com.vyloop.backend.model.FriendRequestStatus.ACCEPTED
                        AND (
                            (f.sender.id = :userId
                             AND f.receiver.id = p.user.id)
                            OR
                            (f.receiver.id = :userId
                             AND f.sender.id = p.user.id)
                        )
                    )
               )
          )
        """)
    @EntityGraph(attributePaths = "user")
    Page<Post> findVisiblePosts(
            @Param("userId") Long userId,
            @Param("cutoff") LocalDateTime cutoff,
            Pageable pageable
    );

    @Query("""
        SELECT DISTINCT p FROM Post p
        LEFT JOIN p.recipients r
        WHERE p.id = :postId
          AND p.createdAt > :cutoff
          AND (
               p.user.id = :userId
               OR (
                    p.audience =
                        com.vyloop.backend.model.Post.Audience.ALL_FRIENDS
                    AND EXISTS (
                        SELECT f.id FROM FriendConnection f
                        WHERE f.status =
                            com.vyloop.backend.model.FriendRequestStatus.ACCEPTED
                        AND (
                            (f.sender.id = :userId
                             AND f.receiver.id = p.user.id)
                            OR
                            (f.receiver.id = :userId
                             AND f.sender.id = p.user.id)
                        )
                    )
               )
               OR (
                    p.audience =
                        com.vyloop.backend.model.Post.Audience.SELECTED_FRIENDS
                    AND r.id = :userId
                    AND EXISTS (
                        SELECT f.id FROM FriendConnection f
                        WHERE f.status =
                            com.vyloop.backend.model.FriendRequestStatus.ACCEPTED
                        AND (
                            (f.sender.id = :userId
                             AND f.receiver.id = p.user.id)
                            OR
                            (f.receiver.id = :userId
                             AND f.sender.id = p.user.id)
                        )
                    )
               )
          )
        """)
    @EntityGraph(attributePaths = {"user", "recipients"})
    Optional<Post> findVisiblePostById(
            @Param("userId") Long userId,
            @Param("postId") Long postId,
            @Param("cutoff") LocalDateTime cutoff);
}
