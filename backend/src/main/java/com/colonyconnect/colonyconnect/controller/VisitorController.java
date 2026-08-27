package com.colonyconnect.colonyconnect.controller;

import com.colonyconnect.colonyconnect.dto.CreateVisitorRequest;
import com.colonyconnect.colonyconnect.dto.VisitorResponse;
import com.colonyconnect.colonyconnect.service.VisitorService;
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
public class VisitorController {

    private final VisitorService visitorService;

    public VisitorController(VisitorService visitorService) {
        this.visitorService = visitorService;
    }

    @PreAuthorize("hasAnyRole('SECURITY_GUARD','BUILDING_ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN')")
    @PostMapping("/visitors")
    public ResponseEntity<VisitorResponse> createVisitor(
            @Valid @RequestBody CreateVisitorRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(visitorService.createVisitor(request, authentication));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN','SECURITY_GUARD')")
    @GetMapping("/visitors")
    public List<VisitorResponse> getAllVisitors() {
        return visitorService.getAllVisitors();
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @GetMapping("/visitors/my")
    public List<VisitorResponse> getMyVisitors(Authentication authentication) {
        return visitorService.getMyVisitors(authentication);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN','SECURITY_GUARD')")
    @GetMapping("/visitors/{id}")
    public VisitorResponse getVisitorById(@PathVariable Long id) {
        return visitorService.getVisitorById(id);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN','SECURITY_GUARD')")
    @GetMapping("/communities/{communityId}/visitors")
    public List<VisitorResponse> getVisitorsByCommunity(@PathVariable Long communityId) {
        return visitorService.getVisitorsByCommunity(communityId);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN','SECURITY_GUARD')")
    @GetMapping("/buildings/{buildingId}/visitors")
    public List<VisitorResponse> getVisitorsByBuilding(@PathVariable Long buildingId) {
        return visitorService.getVisitorsByBuilding(buildingId);
    }

    @PreAuthorize("hasAnyRole('SECURITY_GUARD','BUILDING_ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN')")
    @PatchMapping("/visitors/{id}/check-in")
    public VisitorResponse checkIn(@PathVariable Long id, Authentication authentication) {
        return visitorService.checkIn(id, authentication);
    }

    @PreAuthorize("hasAnyRole('SECURITY_GUARD','BUILDING_ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN')")
    @PatchMapping("/visitors/{id}/check-out")
    public VisitorResponse checkOut(@PathVariable Long id, Authentication authentication) {
        return visitorService.checkOut(id, authentication);
    }

    @PreAuthorize("hasAnyRole('SECURITY_GUARD','BUILDING_ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN')")
    @PatchMapping("/visitors/{id}/reject")
    public VisitorResponse reject(@PathVariable Long id, Authentication authentication) {
        return visitorService.reject(id, authentication);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')")
    @DeleteMapping("/visitors/{id}")
    public ResponseEntity<Void> deleteVisitor(@PathVariable Long id) {
        visitorService.deleteVisitor(id);
        return ResponseEntity.noContent().build();
    }
}
