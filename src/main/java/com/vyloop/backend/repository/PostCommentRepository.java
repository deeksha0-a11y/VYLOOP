
package com.vyloop.backend.repository;

import com.vyloop.backend.model.PostComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface PostCommentRepository
        extends JpaRepository<PostComment, Long> {

    @EntityGraph(attributePaths = "user")
    List<PostComment> findByPostIdOrderByCreatedAtAsc(Long postId);

    long countByPostId(Long postId);

    void deleteByPostId(Long postId);

    @Query("""
        SELECT c.post.id AS postId, COUNT(c) AS commentCount
        FROM PostComment c
        WHERE c.post.id IN :postIds
        GROUP BY c.post.id
        """)
    List<PostCommentCount> countByPostIds(
            @Param("postIds") Collection<Long> postIds);

    interface PostCommentCount {
        Long getPostId();
        Long getCommentCount();
    }
}
