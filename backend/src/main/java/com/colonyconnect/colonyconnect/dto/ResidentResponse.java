package com.colonyconnect.colonyconnect.dto;

import com.colonyconnect.colonyconnect.model.User;

public class ResidentResponse {

    private Long id;
    private String name;
    private String email;
    private String role;
    private Long communityId;
    private Long buildingId;

    public ResidentResponse(
            Long id,
            String name,
            String email,
            String role,
            Long communityId,
            Long buildingId
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.communityId = communityId;
        this.buildingId = buildingId;
    }

    public static ResidentResponse fromUser(User user) {
        return new ResidentResponse(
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

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public Long getCommunityId() {
        return communityId;
    }

    public Long getBuildingId() {
        return buildingId;
    }
}
