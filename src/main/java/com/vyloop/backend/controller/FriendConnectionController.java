
package com.vyloop.backend.controller;

import com.vyloop.backend.dto.FriendConnectionResponse;
import com.vyloop.backend.dto.FriendUserResponse;
import com.vyloop.backend.service.FriendConnectionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/friends")
public class FriendConnectionController {

    private final FriendConnectionService friendService;

    public FriendConnectionController(FriendConnectionService friendService) {
        this.friendService = friendService;
    }

    @GetMapping("/search")
    public List<FriendUserResponse> searchUsers(
            @RequestParam String q,
            Authentication authentication
    ) {
        return friendService.searchUsers(q, authentication.getName());
    }

    @PostMapping("/requests/{userId}")
    public FriendConnectionResponse sendRequest(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        return friendService.sendRequest(userId, authentication.getName());
    }

    @GetMapping("/requests/incoming")
    public List<FriendConnectionResponse> incomingRequests(
            Authentication authentication
    ) {
        return friendService.getIncomingRequests(authentication.getName());
    }

    @GetMapping("/requests/outgoing")
    public List<FriendConnectionResponse> outgoingRequests(
            Authentication authentication
    ) {
        return friendService.getOutgoingRequests(authentication.getName());
    }

    @PatchMapping("/requests/{requestId}/accept")
    public FriendConnectionResponse acceptRequest(
            @PathVariable Long requestId,
            Authentication authentication
    ) {
        return friendService.acceptRequest(requestId, authentication.getName());
    }

    @PatchMapping("/requests/{requestId}/reject")
    public ResponseEntity<Map<String, String>> rejectRequest(
            @PathVariable Long requestId,
            Authentication authentication
    ) {
        friendService.rejectRequest(requestId, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Request rejected"));
    }

    @GetMapping
    public List<FriendConnectionResponse> getFriends(
            Authentication authentication
    ) {
        return friendService.getFriends(authentication.getName());
    }

    @DeleteMapping("/{connectionId}")
    public ResponseEntity<Map<String, String>> removeFriend(
            @PathVariable Long connectionId,
            Authentication authentication
    ) {
        friendService.removeFriend(connectionId, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Friend removed"));
    }
}
