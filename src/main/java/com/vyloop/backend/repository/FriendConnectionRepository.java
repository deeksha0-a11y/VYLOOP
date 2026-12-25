
package com.vyloop.backend.repository;

import com.vyloop.backend.model.FriendConnection;
import com.vyloop.backend.model.FriendRequestStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendConnectionRepository
        extends JpaRepository<FriendConnection, Long> {

    boolean existsBySenderIdAndReceiverIdAndStatus(
            Long senderId,
            Long receiverId,
            FriendRequestStatus status
    );

    @Query("""
        SELECT f FROM FriendConnection f
        WHERE
            (f.sender.id = :userId OR f.receiver.id = :userId)
            AND f.status = :status
        ORDER BY f.createdAt DESC
    """)
    List<FriendConnection> findAllForUser(
            @Param("userId") Long userId,
            @Param("status") FriendRequestStatus status
    );

    @Query("""
        SELECT f FROM FriendConnection f
        WHERE f.id = :requestId
        AND f.receiver.id = :userId
        AND f.status = :status
    """)
    Optional<FriendConnection> findIncomingRequest(
            @Param("requestId") Long requestId,
            @Param("userId") Long userId,
            @Param("status") FriendRequestStatus status
    );

    @Query("""
        SELECT f FROM FriendConnection f
        WHERE f.id = :requestId
        AND f.status = :status
        AND (f.sender.id = :userId OR f.receiver.id = :userId)
    """)
    Optional<FriendConnection> findConnectionForUser(
            @Param("requestId") Long requestId,
            @Param("userId") Long userId,
            @Param("status") FriendRequestStatus status
    );
}
