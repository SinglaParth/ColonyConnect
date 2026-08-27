package com.colonyconnect.colonyconnect.dto;

import com.colonyconnect.colonyconnect.model.User;

public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private String role;
    private Long communityId;
    private Long buildingId;

    public UserResponse() {}

    public UserResponse(Long id, String name, String email, String role, Long communityId, Long buildingId) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.communityId = communityId;
        this.buildingId = buildingId;
    }

    public static UserResponse fromUser(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCommunityId(),
                user.getBuildingId()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Long getCommunityId() {
        return communityId;
    }

    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }

    public Long getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(Long buildingId) {
        this.buildingId = buildingId;
    }
}