package com.colonyconnect.colonyconnect.service;

import com.colonyconnect.colonyconnect.dto.ComplaintResponse;
import com.colonyconnect.colonyconnect.dto.CreateComplaintRequest;
import com.colonyconnect.colonyconnect.dto.UpdateComplaintStatusRequest;
import com.colonyconnect.colonyconnect.model.Building;
import com.colonyconnect.colonyconnect.model.Complaint;
import com.colonyconnect.colonyconnect.model.Community;
import com.colonyconnect.colonyconnect.model.User;
import com.colonyconnect.colonyconnect.repository.BuildingRepository;
import com.colonyconnect.colonyconnect.repository.ComplaintRepository;
import com.colonyconnect.colonyconnect.repository.CommunityRepository;
import com.colonyconnect.colonyconnect.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ComplaintService {

    private static final String RESIDENT_ROLE = "RESIDENT";
    private static final Set<String> CATEGORIES = Set.of(
            "PLUMBING", "ELECTRICITY", "CLEANLINESS", "SECURITY", "NOISE", "OTHER"
    );
    private static final Set<String> STATUSES = Set.of(
            "OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"
    );

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final BuildingRepository buildingRepository;

    public ComplaintService(
            ComplaintRepository complaintRepository,
            UserRepository userRepository,
            CommunityRepository communityRepository,
            BuildingRepository buildingRepository
    ) {
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.buildingRepository = buildingRepository;
    }

    @Transactional
    public ComplaintResponse createComplaint(
            CreateComplaintRequest request,
            Authentication authentication
    ) {
        User resident = findAuthenticatedResident(authentication);
        if (resident.getCommunityId() == null || resident.getBuildingId() == null) {
            throw new IllegalArgumentException("Resident must have a community and building");
        }

        Community community = communityRepository.findById(resident.getCommunityId())
                .orElseThrow(() -> new NoSuchElementException("Community not found"));
        Building building = buildingRepository
                .findByIdAndCommunity_Id(resident.getBuildingId(), resident.getCommunityId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Resident building does not belong to the resident's community"
                ));

        String category = normalizeAndValidate(request.getCategory(), CATEGORIES, "category");

        Complaint complaint = new Complaint();
        complaint.setTitle(request.getTitle().trim());
        complaint.setDescription(request.getDescription().trim());
        complaint.setCategory(category);
        complaint.setStatus("OPEN");
        complaint.setResident(resident);
        complaint.setCommunity(community);
        complaint.setBuilding(building);

        return ComplaintResponse.fromComplaint(complaintRepository.save(complaint));
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getAllComplaints() {
        return toResponses(complaintRepository.findAll());
    }

    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(Long id, Authentication authentication) {
        Complaint complaint = findComplaint(id);
        enforceComplaintAccess(complaint, authentication);
        return ComplaintResponse.fromComplaint(complaint);
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getMyComplaints(Authentication authentication) {
        User resident = findAuthenticatedResident(authentication);
        return toResponses(complaintRepository.findByResident_Id(resident.getId()));
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getComplaintsByCommunity(Long communityId) {
        findCommunity(communityId);
        return toResponses(complaintRepository.findByCommunity_Id(communityId));
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getComplaintsByBuilding(Long buildingId) {
        findBuilding(buildingId);
        return toResponses(complaintRepository.findByBuilding_Id(buildingId));
    }

    @Transactional
    public ComplaintResponse updateStatus(Long id, UpdateComplaintStatusRequest request) {
        Complaint complaint = findComplaint(id);
        complaint.setStatus(normalizeAndValidate(request.getStatus(), STATUSES, "status"));
        return ComplaintResponse.fromComplaint(complaintRepository.save(complaint));
    }

    @Transactional
    public void deleteComplaint(Long id) {
        Complaint complaint = findComplaint(id);
        complaintRepository.delete(complaint);
    }

    private User findAuthenticatedResident(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        if (!RESIDENT_ROLE.equalsIgnoreCase(user.getRole())) {
            throw new AccessDeniedException("Only residents can create or view their complaints");
        }
        return user;
    }

    private void enforceComplaintAccess(Complaint complaint, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        boolean resident = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_RESIDENT".equals(authority.getAuthority()));
        if (resident && !complaint.getResident().getEmail().equalsIgnoreCase(authentication.getName())) {
            throw new AccessDeniedException("Residents can only access their own complaints");
        }
    }

    private Complaint findComplaint(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found"));
    }

    private Community findCommunity(Long id) {
        return communityRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Community not found"));
    }

    private Building findBuilding(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Building not found"));
    }

    private List<ComplaintResponse> toResponses(List<Complaint> complaints) {
        return complaints.stream()
                .map(ComplaintResponse::fromComplaint)
                .collect(Collectors.toList());
    }

    private String normalizeAndValidate(
            String value,
            Set<String> allowedValues,
            String fieldName
    ) {
        String normalized = value.trim().toUpperCase();
        if (!allowedValues.contains(normalized)) {
            throw new IllegalArgumentException("Invalid " + fieldName);
        }
        return normalized;
    }
}
