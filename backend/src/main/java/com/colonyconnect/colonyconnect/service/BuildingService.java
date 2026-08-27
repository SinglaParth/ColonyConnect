package com.colonyconnect.colonyconnect.service;

import com.colonyconnect.colonyconnect.dto.BuildingResponse;
import com.colonyconnect.colonyconnect.dto.CreateBuildingRequest;
import com.colonyconnect.colonyconnect.dto.UpdateBuildingRequest;
import com.colonyconnect.colonyconnect.model.Building;
import com.colonyconnect.colonyconnect.model.Community;
import com.colonyconnect.colonyconnect.repository.BuildingRepository;
import com.colonyconnect.colonyconnect.repository.CommunityRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class BuildingService {

    private final BuildingRepository buildingRepository;
    private final CommunityRepository communityRepository;

    public BuildingService(
            BuildingRepository buildingRepository,
            CommunityRepository communityRepository
    ) {
        this.buildingRepository = buildingRepository;
        this.communityRepository = communityRepository;
    }

    public BuildingResponse createBuilding(CreateBuildingRequest request) {
        Building building = new Building();
        building.setName(request.getName());
        building.setCommunity(findCommunity(request.getCommunityId()));
        return BuildingResponse.fromBuilding(buildingRepository.save(building));
    }

    public List<BuildingResponse> getAllBuildings() {
        return buildingRepository.findAll()
                .stream()
                .map(BuildingResponse::fromBuilding)
                .collect(Collectors.toList());
    }

    public BuildingResponse getBuildingById(Long id) {
        return BuildingResponse.fromBuilding(findBuilding(id));
    }

    public List<BuildingResponse> getBuildingsByCommunity(Long communityId) {
        findCommunity(communityId);
        return buildingRepository.findByCommunity_Id(communityId)
                .stream()
                .map(BuildingResponse::fromBuilding)
                .collect(Collectors.toList());
    }

    public BuildingResponse updateBuilding(Long id, UpdateBuildingRequest request) {
        Building building = findBuilding(id);
        building.setName(request.getName());
        building.setCommunity(findCommunity(request.getCommunityId()));
        return BuildingResponse.fromBuilding(buildingRepository.save(building));
    }

    public void deleteBuilding(Long id) {
        if (!buildingRepository.existsById(id)) {
            throw new NoSuchElementException("Building not found");
        }
        buildingRepository.deleteById(id);
    }

    private Building findBuilding(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Building not found"));
    }

    private Community findCommunity(Long id) {
        return communityRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Community not found"));
    }
}
