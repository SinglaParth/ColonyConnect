package com.colonyconnect.colonyconnect.service;

import com.colonyconnect.colonyconnect.dto.CreateMaintenanceRequest;
import com.colonyconnect.colonyconnect.dto.MaintenanceRequestResponse;
import com.colonyconnect.colonyconnect.dto.UpdateMaintenanceRequest;
import com.colonyconnect.colonyconnect.dto.UpdateMaintenanceStatusRequest;
import com.colonyconnect.colonyconnect.model.Building;
import com.colonyconnect.colonyconnect.model.Community;
import com.colonyconnect.colonyconnect.model.MaintenanceRequest;
import com.colonyconnect.colonyconnect.model.User;
import com.colonyconnect.colonyconnect.repository.BuildingRepository;
import com.colonyconnect.colonyconnect.repository.CommunityRepository;
import com.colonyconnect.colonyconnect.repository.MaintenanceRequestRepository;
import com.colonyconnect.colonyconnect.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MaintenanceRequestService {

    private static final String RESIDENT = "RESIDENT";
    private static final Set<String> CATEGORIES = Set.of(
            "PLUMBING", "ELECTRICAL", "ELEVATOR", "CLEANING",
            "APPLIANCE", "COMMON_AREA", "OTHER"
    );
    private static final Set<String> PRIORITIES = Set.of("LOW", "MEDIUM", "HIGH", "URGENT");
    private static final Set<String> STATUSES = Set.of(
            "OPEN", "ASSIGNED", "IN_PROGRESS", "COMPLETED", "CANCELLED"
    );
    private static final Map<String, Set<String>> VALID_TRANSITIONS = Map.of(
            "OPEN", Set.of("ASSIGNED", "CANCELLED"),
            "ASSIGNED", Set.of("IN_PROGRESS", "CANCELLED"),
            "IN_PROGRESS", Set.of("COMPLETED"),
            "COMPLETED", Set.of(),
            "CANCELLED", Set.of()
    );

    private final MaintenanceRequestRepository maintenanceRequestRepository;
    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final BuildingRepository buildingRepository;

    public MaintenanceRequestService(
            MaintenanceRequestRepository maintenanceRequestRepository,
            UserRepository userRepository,
            CommunityRepository communityRepository,
            BuildingRepository buildingRepository
    ) {
        this.maintenanceRequestRepository = maintenanceRequestRepository;
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.buildingRepository = buildingRepository;
    }

    @Transactional
    public MaintenanceRequestResponse createRequest(
            CreateMaintenanceRequest request,
            Authentication authentication
    ) {
        User resident = findAuthenticatedResident(authentication);
        if (resident.getCommunityId() == null || resident.getBuildingId() == null) {
            throw new IllegalArgumentException("Resident must have a community and building");
        }

        Community community = communityRepository.findById(resident.getCommunityId())
                .orElseThrow(() -> new NoSuchElementException("Community not found"));
        Building building = buildingRepository.findByIdAndCommunity_Id(
                        resident.getBuildingId(), resident.getCommunityId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Resident building does not belong to the resident's community"));

        MaintenanceRequest maintenanceRequest = new MaintenanceRequest();
        maintenanceRequest.setTitle(request.getTitle().trim());
        maintenanceRequest.setDescription(request.getDescription().trim());
        maintenanceRequest.setCategory(normalizeAndValidate(request.getCategory(), CATEGORIES, "category"));
        maintenanceRequest.setPriority(request.getPriority() == null || request.getPriority().isBlank()
                ? "MEDIUM"
                : normalizeAndValidate(request.getPriority(), PRIORITIES, "priority"));
        maintenanceRequest.setStatus("OPEN");
        maintenanceRequest.setResident(resident);
        maintenanceRequest.setCommunity(community);
        maintenanceRequest.setBuilding(building);
        return toResponse(maintenanceRequestRepository.save(maintenanceRequest));
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRequestResponse> getAllRequests() {
        return toResponses(maintenanceRequestRepository.findAll());
    }

    @Transactional(readOnly = true)
    public MaintenanceRequestResponse getRequestById(Long id, Authentication authentication) {
        MaintenanceRequest request = findRequest(id);
        User user = findAuthenticatedUser(authentication);
        if (RESIDENT.equalsIgnoreCase(user.getRole()) && !request.getResident().getId().equals(user.getId())) {
            throw new AccessDeniedException("Residents can only access their own maintenance requests");
        }
        return toResponse(request);
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRequestResponse> getMyRequests(Authentication authentication) {
        User resident = findAuthenticatedResident(authentication);
        return toResponses(maintenanceRequestRepository.findByResident_Id(resident.getId()));
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRequestResponse> getRequestsByCommunity(Long communityId) {
        findCommunity(communityId);
        return toResponses(maintenanceRequestRepository.findByCommunity_Id(communityId));
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRequestResponse> getRequestsByBuilding(Long buildingId) {
        findBuilding(buildingId);
        return toResponses(maintenanceRequestRepository.findByBuilding_Id(buildingId));
    }

    @Transactional
    public MaintenanceRequestResponse updateStatus(
            Long id,
            UpdateMaintenanceStatusRequest request
    ) {
        MaintenanceRequest maintenanceRequest = findRequest(id);
        String nextStatus = normalizeAndValidate(request.getStatus(), STATUSES, "status");
        Set<String> validNextStatuses = VALID_TRANSITIONS.get(maintenanceRequest.getStatus());
        if (validNextStatuses == null || !validNextStatuses.contains(nextStatus)) {
            throw new IllegalArgumentException(
                    "Invalid status transition from " + maintenanceRequest.getStatus() + " to " + nextStatus);
        }
        maintenanceRequest.setStatus(nextStatus);
        return toResponse(maintenanceRequestRepository.save(maintenanceRequest));
    }

    @Transactional
    public MaintenanceRequestResponse updateDetails(
            Long id,
            UpdateMaintenanceRequest request,
            Authentication authentication
    ) {
        MaintenanceRequest maintenanceRequest = findRequest(id);
        User resident = findAuthenticatedResident(authentication);
        ensureOwner(maintenanceRequest, resident);
        if (!"OPEN".equals(maintenanceRequest.getStatus())) {
            throw new IllegalArgumentException(
                    "Maintenance request details can only be updated while status is OPEN");
        }

        maintenanceRequest.setTitle(request.getTitle().trim());
        maintenanceRequest.setDescription(request.getDescription().trim());
        maintenanceRequest.setCategory(normalizeAndValidate(request.getCategory(), CATEGORIES, "category"));
        maintenanceRequest.setPriority(request.getPriority() == null || request.getPriority().isBlank()
                ? "MEDIUM"
                : normalizeAndValidate(request.getPriority(), PRIORITIES, "priority"));
        return toResponse(maintenanceRequestRepository.save(maintenanceRequest));
    }

    @Transactional
    public MaintenanceRequestResponse cancel(Long id, Authentication authentication) {
        MaintenanceRequest maintenanceRequest = findRequest(id);
        User user = findAuthenticatedUser(authentication);
        if (RESIDENT.equalsIgnoreCase(user.getRole())) {
            ensureOwner(maintenanceRequest, user);
        }
        if (!"OPEN".equals(maintenanceRequest.getStatus())
                && !"ASSIGNED".equals(maintenanceRequest.getStatus())) {
            throw new IllegalArgumentException(
                    "Only OPEN or ASSIGNED maintenance requests can be cancelled");
        }
        maintenanceRequest.setStatus("CANCELLED");
        return toResponse(maintenanceRequestRepository.save(maintenanceRequest));
    }

    @Transactional
    public void deleteRequest(Long id) {
        maintenanceRequestRepository.delete(findRequest(id));
    }

    private User findAuthenticatedResident(Authentication authentication) {
        User user = findAuthenticatedUser(authentication);
        if (!RESIDENT.equalsIgnoreCase(user.getRole())) {
            throw new AccessDeniedException("Only residents can create or manage their maintenance requests");
        }
        return user;
    }

    private User findAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    private void ensureOwner(MaintenanceRequest request, User resident) {
        if (!request.getResident().getId().equals(resident.getId())) {
            throw new AccessDeniedException("Residents can only manage their own maintenance requests");
        }
    }

    private MaintenanceRequest findRequest(Long id) {
        return maintenanceRequestRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Maintenance request not found"));
    }

    private Community findCommunity(Long id) {
        return communityRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Community not found"));
    }

    private Building findBuilding(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Building not found"));
    }

    private MaintenanceRequestResponse toResponse(MaintenanceRequest request) {
        return MaintenanceRequestResponse.fromRequest(request);
    }

    private List<MaintenanceRequestResponse> toResponses(List<MaintenanceRequest> requests) {
        return requests.stream().map(this::toResponse).collect(Collectors.toList());
    }

    private String normalizeAndValidate(String value, Set<String> allowedValues, String fieldName) {
        String normalized = value.trim().toUpperCase();
        if (!allowedValues.contains(normalized)) {
            throw new IllegalArgumentException("Invalid " + fieldName);
        }
        return normalized;
    }
}
