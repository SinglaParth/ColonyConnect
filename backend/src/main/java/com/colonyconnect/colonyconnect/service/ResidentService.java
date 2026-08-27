package com.colonyconnect.colonyconnect.service;

import com.colonyconnect.colonyconnect.dto.CreateResidentRequest;
import com.colonyconnect.colonyconnect.dto.ResidentResponse;
import com.colonyconnect.colonyconnect.dto.UpdateResidentRequest;
import com.colonyconnect.colonyconnect.exception.EmailAlreadyExistsException;
import com.colonyconnect.colonyconnect.model.Building;
import com.colonyconnect.colonyconnect.model.Community;
import com.colonyconnect.colonyconnect.model.User;
import com.colonyconnect.colonyconnect.repository.BuildingRepository;
import com.colonyconnect.colonyconnect.repository.CommunityRepository;
import com.colonyconnect.colonyconnect.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class ResidentService {

    private static final String RESIDENT_ROLE = "RESIDENT";

    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final BuildingRepository buildingRepository;
    private final PasswordEncoder passwordEncoder;

    public ResidentService(
            UserRepository userRepository,
            CommunityRepository communityRepository,
            BuildingRepository buildingRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.buildingRepository = buildingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public ResidentResponse createResident(CreateResidentRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        validateCommunityAndBuilding(request.getCommunityId(), request.getBuildingId());

        User resident = new User();
        resident.setName(request.getName());
        resident.setEmail(request.getEmail().trim());
        resident.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        resident.setRole(RESIDENT_ROLE);
        resident.setCommunityId(request.getCommunityId());
        resident.setBuildingId(request.getBuildingId());

        return ResidentResponse.fromUser(userRepository.save(resident));
    }

    public List<ResidentResponse> getAllResidents() {
        return userRepository.findByRole(RESIDENT_ROLE)
                .stream()
                .map(ResidentResponse::fromUser)
                .collect(Collectors.toList());
    }

    public ResidentResponse getResidentById(Long id) {
        return ResidentResponse.fromUser(findResident(id));
    }

    public List<ResidentResponse> getResidentsByCommunity(Long communityId) {
        findCommunity(communityId);
        return userRepository.findByRoleAndCommunityId(RESIDENT_ROLE, communityId)
                .stream()
                .map(ResidentResponse::fromUser)
                .collect(Collectors.toList());
    }

    public List<ResidentResponse> getResidentsByBuilding(Long buildingId) {
        findBuilding(buildingId);
        return userRepository.findByRoleAndBuildingId(RESIDENT_ROLE, buildingId)
                .stream()
                .map(ResidentResponse::fromUser)
                .collect(Collectors.toList());
    }

    public ResidentResponse updateResident(Long id, UpdateResidentRequest request) {
        User resident = findResident(id);

        userRepository.findByEmail(request.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new EmailAlreadyExistsException("Email already exists");
                });

        validateCommunityAndBuilding(request.getCommunityId(), request.getBuildingId());

        resident.setName(request.getName());
        resident.setEmail(request.getEmail().trim());
        resident.setCommunityId(request.getCommunityId());
        resident.setBuildingId(request.getBuildingId());
        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            resident.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        return ResidentResponse.fromUser(userRepository.save(resident));
    }

    public void deleteResident(Long id) {
        User resident = findResident(id);
        userRepository.delete(resident);
    }

    private User findResident(Long id) {
        return userRepository.findByIdAndRole(id, RESIDENT_ROLE)
                .orElseThrow(() -> new NoSuchElementException("Resident not found"));
    }

    private Community findCommunity(Long communityId) {
        return communityRepository.findById(communityId)
                .orElseThrow(() -> new NoSuchElementException("Community not found"));
    }

    private Building findBuilding(Long buildingId) {
        return buildingRepository.findById(buildingId)
                .orElseThrow(() -> new NoSuchElementException("Building not found"));
    }

    private void validateCommunityAndBuilding(Long communityId, Long buildingId) {
        findCommunity(communityId);
        Building building = findBuilding(buildingId);
        if (!building.getCommunity().getId().equals(communityId)) {
            throw new IllegalArgumentException("Building does not belong to the selected community");
        }
    }
}
