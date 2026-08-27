package com.colonyconnect.colonyconnect.dto;

import com.colonyconnect.colonyconnect.model.Community;

import java.time.LocalDateTime;

public class CommunityResponse {

    private Long id;
    private String name;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private LocalDateTime createdAt;

    public CommunityResponse(
            Long id,
            String name,
            String address,
            String city,
            String state,
            String pincode,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
        this.createdAt = createdAt;
    }

    public static CommunityResponse fromCommunity(Community community) {
        return new CommunityResponse(
                community.getId(),
                community.getName(),
                community.getAddress(),
                community.getCity(),
                community.getState(),
                community.getPincode(),
                community.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPincode() {
        return pincode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
