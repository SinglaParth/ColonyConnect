package com.colonyconnect.colonyconnect.dto;

import com.colonyconnect.colonyconnect.model.MaintenanceRequest;

import java.time.LocalDateTime;

public class MaintenanceRequestResponse {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String priority;
    private String status;
    private Long residentId;
    private String residentName;
    private Long communityId;
    private String communityName;
    private Long buildingId;
    private String buildingName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MaintenanceRequestResponse(
            Long id, String title, String description, String category, String priority,
            String status, Long residentId, String residentName, Long communityId,
            String communityName, Long buildingId, String buildingName,
            LocalDateTime createdAt, LocalDateTime updatedAt
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.status = status;
        this.residentId = residentId;
        this.residentName = residentName;
        this.communityId = communityId;
        this.communityName = communityName;
        this.buildingId = buildingId;
        this.buildingName = buildingName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static MaintenanceRequestResponse fromRequest(MaintenanceRequest request) {
        return new MaintenanceRequestResponse(
                request.getId(), request.getTitle(), request.getDescription(),
                request.getCategory(), request.getPriority(), request.getStatus(),
                request.getResident().getId(), request.getResident().getName(),
                request.getCommunity().getId(), request.getCommunity().getName(),
                request.getBuilding().getId(), request.getBuilding().getName(),
                request.getCreatedAt(), request.getUpdatedAt()
        );
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public Long getResidentId() { return residentId; }
    public String getResidentName() { return residentName; }
    public Long getCommunityId() { return communityId; }
    public String getCommunityName() { return communityName; }
    public Long getBuildingId() { return buildingId; }
    public String getBuildingName() { return buildingName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
