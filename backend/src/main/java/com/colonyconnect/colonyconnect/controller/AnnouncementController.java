package com.colonyconnect.colonyconnect.controller;

import com.colonyconnect.colonyconnect.dto.AnnouncementResponse;
import com.colonyconnect.colonyconnect.dto.CreateAnnouncementRequest;
import com.colonyconnect.colonyconnect.dto.UpdateAnnouncementRequest;
import com.colonyconnect.colonyconnect.service.AnnouncementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @PostMapping("/announcements")
    public ResponseEntity<AnnouncementResponse> createAnnouncement(
            @Valid @RequestBody CreateAnnouncementRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(announcementService.createAnnouncement(request, authentication));
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/announcements")
    public List<AnnouncementResponse> getAllAnnouncements() {
        return announcementService.getAllAnnouncements();
    }

    @PreAuthorize("hasAnyRole('RESIDENT','SECURITY_GUARD')")
    @GetMapping("/announcements/my")
    public List<AnnouncementResponse> getMyAnnouncements(Authentication authentication) {
        return announcementService.getMyAnnouncements(authentication);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN','RESIDENT','SECURITY_GUARD')")
    @GetMapping("/announcements/{id}")
    public AnnouncementResponse getAnnouncementById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return announcementService.getAnnouncementById(id, authentication);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/communities/{communityId}/announcements")
    public List<AnnouncementResponse> getAnnouncementsByCommunity(@PathVariable Long communityId) {
        return announcementService.getAnnouncementsByCommunity(communityId);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @GetMapping("/buildings/{buildingId}/announcements")
    public List<AnnouncementResponse> getAnnouncementsByBuilding(@PathVariable Long buildingId) {
        return announcementService.getAnnouncementsByBuilding(buildingId);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN','BUILDING_ADMIN')")
    @PutMapping("/announcements/{id}")
    public AnnouncementResponse updateAnnouncement(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAnnouncementRequest request
    ) {
        return announcementService.updateAnnouncement(id, request);
    }

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')")
    @DeleteMapping("/announcements/{id}")
    public ResponseEntity<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.noContent().build();
    }
}
