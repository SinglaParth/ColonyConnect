package com.colonyconnect.colonyconnect.dto;

import com.colonyconnect.colonyconnect.model.Building;

import java.time.LocalDateTime;

public class BuildingResponse {

    private Long id;
    private String name;
    private Long communityId;
    private String communityName;
    private LocalDateTime createdAt;

    public BuildingResponse(
            Long id,
            String name,
            Long communityId,
            String communityName,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.name = name;
        this.communityId = communityId;
        this.communityName = communityName;
        this.createdAt = createdAt;
    }

    public static BuildingResponse fromBuilding(Building building) {
        return new BuildingResponse(
                building.getId(),
                building.getName(),
                building.getCommunity().getId(),
                building.getCommunity().getName(),
                building.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Long getCommunityId() {
        return communityId;
    }

    public String getCommunityName() {
        return communityName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
