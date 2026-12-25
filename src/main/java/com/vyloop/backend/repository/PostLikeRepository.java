
package com.vyloop.backend.repository;

import com.vyloop.backend.model.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface PostLikeRepository
        extends JpaRepository<PostLike, Long> {

    boolean existsByPostIdAndUserId(Long postId, Long userId);

    long countByPostId(Long postId);

    void deleteByPostIdAndUserId(Long postId, Long userId);

    List<PostLike> findByPostId(Long postId);

    @Query("""
        SELECT l.post.id AS postId, COUNT(l) AS likeCount
        FROM PostLike l
        WHERE l.post.id IN :postIds
        GROUP BY l.post.id
        """)
    List<PostLikeCount> countByPostIds(
            @Param("postIds") Collection<Long> postIds);

    @Query("""
        SELECT l.post.id
        FROM PostLike l
        WHERE l.post.id IN :postIds AND l.user.id = :userId
        """)
    List<Long> findLikedPostIds(
            @Param("postIds") Collection<Long> postIds,
            @Param("userId") Long userId);

    interface PostLikeCount {
        Long getPostId();
        Long getLikeCount();
    }
}
