package com.colonyconnect.colonyconnect.controller;

import com.colonyconnect.colonyconnect.dto.CreateResidentRequest;
import com.colonyconnect.colonyconnect.dto.ResidentResponse;
import com.colonyconnect.colonyconnect.dto.UpdateResidentRequest;
import com.colonyconnect.colonyconnect.service.ResidentService;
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
public class ResidentController {

    private final ResidentService residentService;

    public ResidentController(ResidentService residentService) {
        this.residentService = residentService;
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @PostMapping("/residents")
    public ResponseEntity<ResidentResponse> createResident(
            @Valid @RequestBody CreateResidentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(residentService.createResident(request));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/residents")
    public List<ResidentResponse> getAllResidents() {
        return residentService.getAllResidents();
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/residents/{id}")
    public ResponseEntity<ResidentResponse> getResidentById(@PathVariable Long id) {
        return ResponseEntity.ok(residentService.getResidentById(id));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/communities/{communityId}/residents")
    public List<ResidentResponse> getResidentsByCommunity(@PathVariable Long communityId) {
        return residentService.getResidentsByCommunity(communityId);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/buildings/{buildingId}/residents")
    public List<ResidentResponse> getResidentsByBuilding(@PathVariable Long buildingId) {
        return residentService.getResidentsByBuilding(buildingId);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @PutMapping("/residents/{id}")
    public ResponseEntity<ResidentResponse> updateResident(
            @PathVariable Long id,
            @Valid @RequestBody UpdateResidentRequest request
    ) {
        return ResponseEntity.ok(residentService.updateResident(id, request));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')")
    @DeleteMapping("/residents/{id}")
    public ResponseEntity<Void> deleteResident(@PathVariable Long id) {
        residentService.deleteResident(id);
        return ResponseEntity.noContent().build();
    }
}
