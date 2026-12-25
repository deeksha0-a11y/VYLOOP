package com.vyloop.backend.dto;

public class FriendUserResponse {

    private Long id;
    private String name;

    public FriendUserResponse() {
    }

    public FriendUserResponse(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}