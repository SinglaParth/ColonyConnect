package com.colonyconnect.colonyconnect.controller;

import com.colonyconnect.colonyconnect.dto.ComplaintResponse;
import com.colonyconnect.colonyconnect.dto.CreateComplaintRequest;
import com.colonyconnect.colonyconnect.dto.UpdateComplaintStatusRequest;
import com.colonyconnect.colonyconnect.service.ComplaintService;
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
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @PostMapping("/complaints")
    public ResponseEntity<ComplaintResponse> createComplaint(
            @Valid @RequestBody CreateComplaintRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(complaintService.createComplaint(request, authentication));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/complaints")
    public List<ComplaintResponse> getAllComplaints() {
        return complaintService.getAllComplaints();
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @GetMapping("/complaints/my")
    public List<ComplaintResponse> getMyComplaints(Authentication authentication) {
        return complaintService.getMyComplaints(authentication);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN','RESIDENT')")
    @GetMapping("/complaints/{id}")
    public ResponseEntity<ComplaintResponse> getComplaintById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(complaintService.getComplaintById(id, authentication));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')")
    @GetMapping("/communities/{communityId}/complaints")
    public List<ComplaintResponse> getComplaintsByCommunity(@PathVariable Long communityId) {
        return complaintService.getComplaintsByCommunity(communityId);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/buildings/{buildingId}/complaints")
    public List<ComplaintResponse> getComplaintsByBuilding(@PathVariable Long buildingId) {
        return complaintService.getComplaintsByBuilding(buildingId);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @PatchMapping("/complaints/{id}/status")
    public ResponseEntity<ComplaintResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateComplaintStatusRequest request
    ) {
        return ResponseEntity.ok(complaintService.updateStatus(id, request));
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @DeleteMapping("/complaints/{id}")
    public ResponseEntity<Void> deleteComplaint(@PathVariable Long id) {
        complaintService.deleteComplaint(id);
        return ResponseEntity.noContent().build();
    }
}
