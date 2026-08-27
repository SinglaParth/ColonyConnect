package com.colonyconnect.colonyconnect.dto;

import com.colonyconnect.colonyconnect.model.Visitor;

import java.time.LocalDateTime;

public class VisitorResponse {

    private Long id;
    private String name;
    private String phoneNumber;
    private String purpose;
    private String status;
    private Long communityId;
    private String communityName;
    private Long buildingId;
    private String buildingName;
    private Long residentHostId;
    private String residentHostName;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private LocalDateTime createdAt;

    public VisitorResponse(
            Long id,
            String name,
            String phoneNumber,
            String purpose,
            String status,
            Long communityId,
            String communityName,
            Long buildingId,
            String buildingName,
            Long residentHostId,
            String residentHostName,
            LocalDateTime checkInTime,
            LocalDateTime checkOutTime,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.purpose = purpose;
        this.status = status;
        this.communityId = communityId;
        this.communityName = communityName;
        this.buildingId = buildingId;
        this.buildingName = buildingName;
        this.residentHostId = residentHostId;
        this.residentHostName = residentHostName;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.createdAt = createdAt;
    }

    public static VisitorResponse fromVisitor(Visitor visitor) {
        return new VisitorResponse(
                visitor.getId(),
                visitor.getName(),
                visitor.getPhoneNumber(),
                visitor.getPurpose(),
                visitor.getStatus(),
                visitor.getCommunity().getId(),
                visitor.getCommunity().getName(),
                visitor.getBuilding().getId(),
                visitor.getBuilding().getName(),
                visitor.getResidentHost() == null ? null : visitor.getResidentHost().getId(),
                visitor.getResidentHost() == null ? null : visitor.getResidentHost().getName(),
                visitor.getCheckInTime(),
                visitor.getCheckOutTime(),
                visitor.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getStatus() {
        return status;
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

    public Long getResidentHostId() {
        return residentHostId;
    }

    public String getResidentHostName() {
        return residentHostName;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public LocalDateTime getCheckOutTime() {
        return checkOutTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
