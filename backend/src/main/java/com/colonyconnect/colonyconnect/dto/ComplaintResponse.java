package com.colonyconnect.colonyconnect.dto;

import com.colonyconnect.colonyconnect.model.Complaint;

import java.time.LocalDateTime;

public class ComplaintResponse {

    private Long id;
    private String title;
    private String description;
    private String category;
    private String status;
    private Long residentId;
    private String residentName;
    private Long communityId;
    private Long buildingId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ComplaintResponse(
            Long id,
            String title,
            String description,
            String category,
            String status,
            Long residentId,
            String residentName,
            Long communityId,
            Long buildingId,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.status = status;
        this.residentId = residentId;
        this.residentName = residentName;
        this.communityId = communityId;
        this.buildingId = buildingId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static ComplaintResponse fromComplaint(Complaint complaint) {
        return new ComplaintResponse(
                complaint.getId(),
                complaint.getTitle(),
                complaint.getDescription(),
                complaint.getCategory(),
                complaint.getStatus(),
                complaint.getResident().getId(),
                complaint.getResident().getName(),
                complaint.getCommunity().getId(),
                complaint.getBuilding().getId(),
                complaint.getCreatedAt(),
                complaint.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getStatus() {
        return status;
    }

    public Long getResidentId() {
        return residentId;
    }

    public String getResidentName() {
        return residentName;
    }

    public Long getCommunityId() {
        return communityId;
    }

    public Long getBuildingId() {
        return buildingId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
