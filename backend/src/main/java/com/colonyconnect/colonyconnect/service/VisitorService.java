package com.colonyconnect.colonyconnect.service;

import com.colonyconnect.colonyconnect.dto.CreateVisitorRequest;
import com.colonyconnect.colonyconnect.dto.VisitorResponse;
import com.colonyconnect.colonyconnect.model.Building;
import com.colonyconnect.colonyconnect.model.Community;
import com.colonyconnect.colonyconnect.model.User;
import com.colonyconnect.colonyconnect.model.Visitor;
import com.colonyconnect.colonyconnect.repository.BuildingRepository;
import com.colonyconnect.colonyconnect.repository.CommunityRepository;
import com.colonyconnect.colonyconnect.repository.UserRepository;
import com.colonyconnect.colonyconnect.repository.VisitorRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class VisitorService {

    private static final String EXPECTED = "EXPECTED";
    private static final String CHECKED_IN = "CHECKED_IN";
    private static final String CHECKED_OUT = "CHECKED_OUT";
    private static final String REJECTED = "REJECTED";
    private static final String RESIDENT = "RESIDENT";
    private static final String SECURITY_GUARD = "SECURITY_GUARD";

    private final VisitorRepository visitorRepository;
    private final CommunityRepository communityRepository;
    private final BuildingRepository buildingRepository;
    private final UserRepository userRepository;

    public VisitorService(
            VisitorRepository visitorRepository,
            CommunityRepository communityRepository,
            BuildingRepository buildingRepository,
            UserRepository userRepository
    ) {
        this.visitorRepository = visitorRepository;
        this.communityRepository = communityRepository;
        this.buildingRepository = buildingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public VisitorResponse createVisitor(CreateVisitorRequest request, Authentication authentication) {
        User actor = findAuthenticatedUser(authentication);
        Community community = findCommunity(request.getCommunityId());
        Building building = buildingRepository.findByIdAndCommunity_Id(
                        request.getBuildingId(), community.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Building does not belong to the selected community"));
        enforceGuardScope(actor, community, building);

        User residentHost = null;
        if (request.getResidentHostId() != null) {
            residentHost = userRepository.findById(request.getResidentHostId())
                    .orElseThrow(() -> new NoSuchElementException("Resident host not found"));
            if (!RESIDENT.equalsIgnoreCase(residentHost.getRole())) {
                throw new IllegalArgumentException("Resident host must have role RESIDENT");
            }
            if (!community.getId().equals(residentHost.getCommunityId())
                    || !building.getId().equals(residentHost.getBuildingId())) {
                throw new IllegalArgumentException(
                        "Resident host does not belong to the selected community and building");
            }
        }

        Visitor visitor = new Visitor();
        visitor.setName(request.getName().trim());
        visitor.setPhoneNumber(request.getPhoneNumber().trim());
        visitor.setPurpose(request.getPurpose().trim());
        visitor.setCommunity(community);
        visitor.setBuilding(building);
        visitor.setResidentHost(residentHost);
        visitor.setStatus(EXPECTED);
        return VisitorResponse.fromVisitor(visitorRepository.save(visitor));
    }

    @Transactional(readOnly = true)
    public List<VisitorResponse> getAllVisitors() {
        return toResponses(visitorRepository.findAll());
    }

    @Transactional(readOnly = true)
    public VisitorResponse getVisitorById(Long id) {
        return VisitorResponse.fromVisitor(findVisitor(id));
    }

    @Transactional(readOnly = true)
    public List<VisitorResponse> getVisitorsByCommunity(Long communityId) {
        findCommunity(communityId);
        return toResponses(visitorRepository.findByCommunity_Id(communityId));
    }

    @Transactional(readOnly = true)
    public List<VisitorResponse> getVisitorsByBuilding(Long buildingId) {
        findBuilding(buildingId);
        return toResponses(visitorRepository.findByBuilding_Id(buildingId));
    }

    @Transactional(readOnly = true)
    public List<VisitorResponse> getMyVisitors(Authentication authentication) {
        User resident = findAuthenticatedUser(authentication);
        if (!RESIDENT.equalsIgnoreCase(resident.getRole())) {
            throw new AccessDeniedException("Only residents can view their visitors");
        }
        return toResponses(visitorRepository.findByResidentHost_Id(resident.getId()));
    }

    @Transactional
    public VisitorResponse checkIn(Long id, Authentication authentication) {
        Visitor visitor = findVisitor(id);
        enforceGuardScope(authentication, visitor);
        requireStatus(visitor, EXPECTED, "Only expected visitors can be checked in");
        visitor.setStatus(CHECKED_IN);
        visitor.setCheckInTime(LocalDateTime.now());
        return VisitorResponse.fromVisitor(visitorRepository.save(visitor));
    }

    @Transactional
    public VisitorResponse checkOut(Long id, Authentication authentication) {
        Visitor visitor = findVisitor(id);
        enforceGuardScope(authentication, visitor);
        requireStatus(visitor, CHECKED_IN, "Only checked-in visitors can be checked out");
        visitor.setStatus(CHECKED_OUT);
        visitor.setCheckOutTime(LocalDateTime.now());
        return VisitorResponse.fromVisitor(visitorRepository.save(visitor));
    }

    @Transactional
    public VisitorResponse reject(Long id, Authentication authentication) {
        Visitor visitor = findVisitor(id);
        enforceGuardScope(authentication, visitor);
        requireStatus(visitor, EXPECTED, "Only expected visitors can be rejected");
        visitor.setStatus(REJECTED);
        return VisitorResponse.fromVisitor(visitorRepository.save(visitor));
    }

    @Transactional
    public void deleteVisitor(Long id) {
        visitorRepository.delete(findVisitor(id));
    }

    private void requireStatus(Visitor visitor, String expectedStatus, String message) {
        if (!expectedStatus.equals(visitor.getStatus())) {
            throw new IllegalArgumentException(message);
        }
    }

    private User findAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    private void enforceGuardScope(User actor, Community community, Building building) {
        if (SECURITY_GUARD.equalsIgnoreCase(actor.getRole())) {
            if (actor.getCommunityId() != null
                    && !actor.getCommunityId().equals(community.getId())) {
                throw new AccessDeniedException("Visitor is outside the guard's community");
            }
            if (actor.getBuildingId() != null
                    && !actor.getBuildingId().equals(building.getId())) {
                throw new AccessDeniedException("Visitor is outside the guard's building");
            }
        }
    }

    private void enforceGuardScope(Authentication authentication, Visitor visitor) {
        User actor = findAuthenticatedUser(authentication);
        enforceGuardScope(actor, visitor.getCommunity(), visitor.getBuilding());
    }

    private Community findCommunity(Long id) {
        return communityRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Community not found"));
    }

    private Building findBuilding(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Building not found"));
    }

    private Visitor findVisitor(Long id) {
        return visitorRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Visitor not found"));
    }

    private List<VisitorResponse> toResponses(List<Visitor> visitors) {
        return visitors.stream()
                .map(VisitorResponse::fromVisitor)
                .collect(Collectors.toList());
    }
}
