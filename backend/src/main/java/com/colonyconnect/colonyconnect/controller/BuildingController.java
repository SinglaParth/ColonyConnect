package com.colonyconnect.colonyconnect.controller;

import com.colonyconnect.colonyconnect.dto.BuildingResponse;
import com.colonyconnect.colonyconnect.dto.CreateBuildingRequest;
import com.colonyconnect.colonyconnect.dto.UpdateBuildingRequest;
import com.colonyconnect.colonyconnect.service.BuildingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class BuildingController {

    private final BuildingService buildingService;

    public BuildingController(BuildingService buildingService) {
        this.buildingService = buildingService;
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')")
    @PostMapping("/buildings")
    public ResponseEntity<BuildingResponse> createBuilding(
            @Valid @RequestBody CreateBuildingRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(buildingService.createBuilding(request));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/buildings")
    public List<BuildingResponse> getAllBuildings() {
        return buildingService.getAllBuildings();
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/buildings/{id}")
    public ResponseEntity<BuildingResponse> getBuildingById(@PathVariable Long id) {
        return ResponseEntity.ok(buildingService.getBuildingById(id));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/communities/{communityId}/buildings")
    public List<BuildingResponse> getBuildingsByCommunity(@PathVariable Long communityId) {
        return buildingService.getBuildingsByCommunity(communityId);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')")
    @PutMapping("/buildings/{id}")
    public ResponseEntity<BuildingResponse> updateBuilding(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBuildingRequest request
    ) {
        return ResponseEntity.ok(buildingService.updateBuilding(id, request));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')")
    @DeleteMapping("/buildings/{id}")
    public ResponseEntity<Void> deleteBuilding(@PathVariable Long id) {
        buildingService.deleteBuilding(id);
        return ResponseEntity.noContent().build();
    }
}
