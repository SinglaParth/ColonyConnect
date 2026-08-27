package com.colonyconnect.colonyconnect.service;

import com.colonyconnect.colonyconnect.dto.AnnouncementResponse;
import com.colonyconnect.colonyconnect.dto.CreateAnnouncementRequest;
import com.colonyconnect.colonyconnect.dto.UpdateAnnouncementRequest;
import com.colonyconnect.colonyconnect.model.Announcement;
import com.colonyconnect.colonyconnect.model.Building;
import com.colonyconnect.colonyconnect.model.Community;
import com.colonyconnect.colonyconnect.model.User;
import com.colonyconnect.colonyconnect.repository.AnnouncementRepository;
import com.colonyconnect.colonyconnect.repository.BuildingRepository;
import com.colonyconnect.colonyconnect.repository.CommunityRepository;
import com.colonyconnect.colonyconnect.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final BuildingRepository buildingRepository;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            UserRepository userRepository,
            CommunityRepository communityRepository,
            BuildingRepository buildingRepository
    ) {
        this.announcementRepository = announcementRepository;
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.buildingRepository = buildingRepository;
    }

    @Transactional
    public AnnouncementResponse createAnnouncement(
            CreateAnnouncementRequest request,
            Authentication authentication
    ) {
        User creator = findAuthenticatedUser(authentication);
        Community community = findCommunity(request.getCommunityId());
        Building building = findOptionalBuilding(request.getBuildingId(), community);

        Announcement announcement = new Announcement();
        announcement.setTitle(request.getTitle().trim());
        announcement.setMessage(request.getMessage().trim());
        announcement.setCommunity(community);
        announcement.setBuilding(building);
        announcement.setCreatedBy(creator);
        return AnnouncementResponse.fromAnnouncement(announcementRepository.save(announcement));
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getAllAnnouncements() {
        return toResponses(announcementRepository.findAll());
    }

    @Transactional(readOnly = true)
    public AnnouncementResponse getAnnouncementById(Long id, Authentication authentication) {
        Announcement announcement = findAnnouncement(id);
        enforceViewAccess(announcement, authentication);
        return AnnouncementResponse.fromAnnouncement(announcement);
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getMyAnnouncements(Authentication authentication) {
        User user = findAuthenticatedUser(authentication);
        if (user.getCommunityId() == null) {
            throw new AccessDeniedException("User is not assigned to a community");
        }

        List<Announcement> announcements = new ArrayList<>(
                announcementRepository.findByCommunity_IdAndBuildingIsNull(user.getCommunityId())
        );
        if (user.getBuildingId() != null) {
            announcements.addAll(announcementRepository.findByCommunity_IdAndBuilding_Id(
                    user.getCommunityId(), user.getBuildingId()
            ));
        }

        Map<Long, Announcement> uniqueAnnouncements = announcements.stream()
                .collect(Collectors.toMap(
                        Announcement::getId,
                        announcement -> announcement,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
        return toResponses(new ArrayList<>(uniqueAnnouncements.values()));
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getAnnouncementsByCommunity(Long communityId) {
        findCommunity(communityId);
        return toResponses(announcementRepository.findByCommunity_Id(communityId));
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getAnnouncementsByBuilding(Long buildingId) {
        findBuilding(buildingId);
        return toResponses(announcementRepository.findByBuilding_Id(buildingId));
    }

    @Transactional
    public AnnouncementResponse updateAnnouncement(Long id, UpdateAnnouncementRequest request) {
        Announcement announcement = findAnnouncement(id);
        Community community = findCommunity(request.getCommunityId());
        Building building = findOptionalBuilding(request.getBuildingId(), community);

        announcement.setTitle(request.getTitle().trim());
        announcement.setMessage(request.getMessage().trim());
        announcement.setCommunity(community);
        announcement.setBuilding(building);
        return AnnouncementResponse.fromAnnouncement(announcementRepository.save(announcement));
    }

    @Transactional
    public void deleteAnnouncement(Long id) {
        announcementRepository.delete(findAnnouncement(id));
    }

    private User findAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    private void enforceViewAccess(Announcement announcement, Authentication authentication) {
        User user = findAuthenticatedUser(authentication);
        String role = user.getRole() == null ? "" : user.getRole().toUpperCase();

        if ("RESIDENT".equals(role) || "SECURITY_GUARD".equals(role)) {
            if (user.getCommunityId() == null
                    || !user.getCommunityId().equals(announcement.getCommunity().getId())) {
                throw new AccessDeniedException("Announcement is outside the user's community");
            }
            if (announcement.getBuilding() != null
                    && !announcement.getBuilding().getId().equals(user.getBuildingId())) {
                throw new AccessDeniedException("Announcement is outside the user's building");
            }
        }
    }

    private Community findCommunity(Long id) {
        return communityRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Community not found"));
    }

    private Building findOptionalBuilding(Long buildingId, Community community) {
        if (buildingId == null) {
            return null;
        }
        return buildingRepository.findByIdAndCommunity_Id(buildingId, community.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Building does not belong to the selected community"
                ));
    }

    private Building findBuilding(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Building not found"));
    }

    private Announcement findAnnouncement(Long id) {
        return announcementRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Announcement not found"));
    }

    private List<AnnouncementResponse> toResponses(List<Announcement> announcements) {
        return announcements.stream()
                .map(AnnouncementResponse::fromAnnouncement)
                .collect(Collectors.toList());
    }
}
