package com.colonyconnect.colonyconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UpdateBuildingRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Community ID is required")
    private Long communityId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCommunityId() {
        return communityId;
    }

    public void setCommunityId(Long communityId) {
        this.communityId = communityId;
    }
}
