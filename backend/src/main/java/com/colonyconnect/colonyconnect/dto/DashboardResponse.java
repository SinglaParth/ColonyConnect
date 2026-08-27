package com.colonyconnect.colonyconnect.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardResponse {

    private final String role;
    private final Long communityId;
    private final Long buildingId;
    private final Long residentId;
    private final String residentName;
    private final Map<String, Long> statistics;

    public DashboardResponse(
            String role,
            Long communityId,
            Long buildingId,
            Long residentId,
            String residentName,
            Map<String, Long> statistics
    ) {
        this.role = role;
        this.communityId = communityId;
        this.buildingId = buildingId;
        this.residentId = residentId;
        this.residentName = residentName;
        this.statistics = new LinkedHashMap<>(statistics);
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

    public Long getResidentId() {
        return residentId;
    }

    public String getResidentName() {
        return residentName;
    }

    public Map<String, Long> getStatistics() {
        return statistics;
    }
}
