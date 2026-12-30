
package com.vyloop.backend.service;

import com.vyloop.backend.dto.FriendConnectionResponse;
import com.vyloop.backend.dto.FriendUserResponse;
import com.vyloop.backend.model.FriendConnection;
import com.vyloop.backend.model.FriendRequestStatus;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.FriendConnectionRepository;
import com.vyloop.backend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class FriendConnectionService {

    private final FriendConnectionRepository friendRepository;
    private final UserRepository userRepository;

    public FriendConnectionService(
            FriendConnectionRepository friendRepository,
            UserRepository userRepository
    ) {
        this.friendRepository = friendRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));
    }

    @Transactional(readOnly = true)
    public List<FriendUserResponse> searchUsers(
            String query, String email
    ) {
        User currentUser = getCurrentUser(email);

        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        return userRepository
                .findTop20ByNameContainingIgnoreCaseAndIdNot(
                        query.trim(), currentUser.getId()
                )
                .stream()
                .map(user -> new FriendUserResponse(
                        user.getId(), user.getName()
                ))
                .toList();
    }

    @Transactional
    public FriendConnectionResponse sendRequest(
            Long receiverId, String email
    ) {
        User sender = getCurrentUser(email);

        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        if (sender.getId().equals(receiver.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot send a request to yourself"
            );
        }

        for (FriendRequestStatus status : List.of(
                FriendRequestStatus.PENDING,
                FriendRequestStatus.ACCEPTED
        )) {
            if (friendRepository.existsBySenderIdAndReceiverIdAndStatus(
                    sender.getId(), receiver.getId(), status)
                    || friendRepository.existsBySenderIdAndReceiverIdAndStatus(
                    receiver.getId(), sender.getId(), status)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A pending request or friendship already exists"
                );
            }
        }

        FriendConnection request = new FriendConnection();
        request.setSender(sender);
        request.setReceiver(receiver);
        request.setStatus(FriendRequestStatus.PENDING);

        FriendConnection saved = friendRepository.save(request);

        return toResponse(saved, receiver);
    }

    @Transactional(readOnly = true)
    public List<FriendConnectionResponse> getIncomingRequests(
            String email
    ) {
        User user = getCurrentUser(email);

        return friendRepository.findAllForUser(
                user.getId(), FriendRequestStatus.PENDING
        ).stream()
                .filter(f -> f.getReceiver().getId().equals(user.getId()))
                .map(f -> toResponse(f, f.getSender()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FriendConnectionResponse> getOutgoingRequests(
            String email
    ) {
        User user = getCurrentUser(email);

        return friendRepository.findAllForUser(
                user.getId(), FriendRequestStatus.PENDING
        ).stream()
                .filter(f -> f.getSender().getId().equals(user.getId()))
                .map(f -> toResponse(f, f.getReceiver()))
                .toList();
    }

    @Transactional
    public FriendConnectionResponse acceptRequest(
            Long requestId, String email
    ) {
        User user = getCurrentUser(email);

        FriendConnection request = friendRepository.findIncomingRequest(
                requestId, user.getId(), FriendRequestStatus.PENDING
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Incoming request not found"
        ));

        request.setStatus(FriendRequestStatus.ACCEPTED);

        FriendConnection saved = friendRepository.save(request);

        return toResponse(saved, saved.getSender());
    }

    @Transactional
    public void rejectRequest(Long requestId, String email) {
        User user = getCurrentUser(email);

        FriendConnection request = friendRepository.findIncomingRequest(
                requestId, user.getId(), FriendRequestStatus.PENDING
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Incoming request not found"
        ));

        request.setStatus(FriendRequestStatus.REJECTED);
        friendRepository.save(request);
    }

    @Transactional(readOnly = true)
    public List<FriendConnectionResponse> getFriends(String email) {
        User user = getCurrentUser(email);

        Map<Long, FriendConnectionResponse> uniqueFriends =
                new LinkedHashMap<>();

        for (FriendConnection connection : friendRepository.findAllForUser(
                user.getId(), FriendRequestStatus.ACCEPTED
        )) {
            User other = connection.getSender().getId().equals(user.getId())
                    ? connection.getReceiver()
                    : connection.getSender();

            uniqueFriends.putIfAbsent(
                    other.getId(),
                    toResponse(connection, other)
            );
        }

        return List.copyOf(uniqueFriends.values());
    }

    @Transactional
    public void removeFriend(Long connectionId, String email) {
        User user = getCurrentUser(email);

        FriendConnection connection =
                friendRepository.findConnectionForUser(
                        connectionId,
                        user.getId(),
                        FriendRequestStatus.ACCEPTED
                ).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Friend connection not found"
                ));

        friendRepository.delete(connection);
    }

    private FriendConnectionResponse toResponse(
            FriendConnection connection,
            User otherUser
    ) {
        return new FriendConnectionResponse(
                connection.getId(),
                otherUser.getId(),
                otherUser.getName(),
                otherUser.getProfilePictureUrl(),
                connection.getStatus(),
                connection.getCreatedAt()
        );
    }
}
