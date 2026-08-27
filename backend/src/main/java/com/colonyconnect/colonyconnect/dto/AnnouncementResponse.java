package com.colonyconnect.colonyconnect.dto;

import com.colonyconnect.colonyconnect.model.Announcement;

import java.time.LocalDateTime;

public class AnnouncementResponse {

    private Long id;
    private String title;
    private String message;
    private Long communityId;
    private String communityName;
    private Long buildingId;
    private String buildingName;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public AnnouncementResponse(
            Long id,
            String title,
            String message,
            Long communityId,
            String communityName,
            Long buildingId,
            String buildingName,
            Long createdById,
            String createdByName,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.communityId = communityId;
        this.communityName = communityName;
        this.buildingId = buildingId;
        this.buildingName = buildingName;
        this.createdById = createdById;
        this.createdByName = createdByName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static AnnouncementResponse fromAnnouncement(Announcement announcement) {
        return new AnnouncementResponse(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getMessage(),
                announcement.getCommunity().getId(),
                announcement.getCommunity().getName(),
                announcement.getBuilding() == null ? null : announcement.getBuilding().getId(),
                announcement.getBuilding() == null ? null : announcement.getBuilding().getName(),
                announcement.getCreatedBy().getId(),
                announcement.getCreatedBy().getName(),
                announcement.getCreatedAt(),
                announcement.getUpdatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public Long getCommunityId() {
        return communityId;
    }

    public String getCommunityName() {
        return communityName;
    }

    public Long getBuildingId() {
        return buildingId;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
