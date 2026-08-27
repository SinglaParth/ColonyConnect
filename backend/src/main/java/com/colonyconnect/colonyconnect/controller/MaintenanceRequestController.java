package com.colonyconnect.colonyconnect.controller;

import com.colonyconnect.colonyconnect.dto.CreateMaintenanceRequest;
import com.colonyconnect.colonyconnect.dto.MaintenanceRequestResponse;
import com.colonyconnect.colonyconnect.dto.UpdateMaintenanceRequest;
import com.colonyconnect.colonyconnect.dto.UpdateMaintenanceStatusRequest;
import com.colonyconnect.colonyconnect.service.MaintenanceRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MaintenanceRequestController {

    private final MaintenanceRequestService maintenanceRequestService;

    public MaintenanceRequestController(MaintenanceRequestService maintenanceRequestService) {
        this.maintenanceRequestService = maintenanceRequestService;
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @PostMapping("/maintenance-requests")
    public ResponseEntity<MaintenanceRequestResponse> createRequest(
            @Valid @RequestBody CreateMaintenanceRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(maintenanceRequestService.createRequest(request, authentication));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/maintenance-requests")
    public List<MaintenanceRequestResponse> getAllRequests() {
        return maintenanceRequestService.getAllRequests();
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @GetMapping("/maintenance-requests/my")
    public List<MaintenanceRequestResponse> getMyRequests(Authentication authentication) {
        return maintenanceRequestService.getMyRequests(authentication);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN','RESIDENT')")
    @GetMapping("/maintenance-requests/{id}")
    public MaintenanceRequestResponse getRequestById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return maintenanceRequestService.getRequestById(id, authentication);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')")
    @GetMapping("/communities/{communityId}/maintenance-requests")
    public List<MaintenanceRequestResponse> getRequestsByCommunity(@PathVariable Long communityId) {
        return maintenanceRequestService.getRequestsByCommunity(communityId);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/buildings/{buildingId}/maintenance-requests")
    public List<MaintenanceRequestResponse> getRequestsByBuilding(@PathVariable Long buildingId) {
        return maintenanceRequestService.getRequestsByBuilding(buildingId);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @PatchMapping("/maintenance-requests/{id}/status")
    public MaintenanceRequestResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMaintenanceStatusRequest request
    ) {
        return maintenanceRequestService.updateStatus(id, request);
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @PatchMapping("/maintenance-requests/{id}")
    public MaintenanceRequestResponse updateDetails(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMaintenanceRequest request,
            Authentication authentication
    ) {
        return maintenanceRequestService.updateDetails(id, request, authentication);
    }

    @PreAuthorize("hasAnyRole('RESIDENT','SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @PatchMapping("/maintenance-requests/{id}/cancel")
    public MaintenanceRequestResponse cancel(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return maintenanceRequestService.cancel(id, authentication);
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @DeleteMapping("/maintenance-requests/{id}")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long id) {
        maintenanceRequestService.deleteRequest(id);
        return ResponseEntity.noContent().build();
    }
}
