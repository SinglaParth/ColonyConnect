package com.colonyconnect.colonyconnect.service;

import com.colonyconnect.colonyconnect.dto.CommunityResponse;
import com.colonyconnect.colonyconnect.dto.CreateCommunityRequest;
import com.colonyconnect.colonyconnect.dto.UpdateCommunityRequest;
import com.colonyconnect.colonyconnect.model.Community;
import com.colonyconnect.colonyconnect.repository.CommunityRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class CommunityService {

    private final CommunityRepository communityRepository;

    public CommunityService(CommunityRepository communityRepository) {
        this.communityRepository = communityRepository;
    }

    public CommunityResponse createCommunity(CreateCommunityRequest request) {
        Community community = new Community();
        applyFields(community, request.getName(), request.getAddress(), request.getCity(),
                request.getState(), request.getPincode());
        return CommunityResponse.fromCommunity(communityRepository.save(community));
    }

    public List<CommunityResponse> getAllCommunities() {
        return communityRepository.findAll()
                .stream()
                .map(CommunityResponse::fromCommunity)
                .collect(Collectors.toList());
    }

    public CommunityResponse getCommunityById(Long id) {
        return CommunityResponse.fromCommunity(findCommunity(id));
    }

    public CommunityResponse updateCommunity(Long id, UpdateCommunityRequest request) {
        Community community = findCommunity(id);
        applyFields(community, request.getName(), request.getAddress(), request.getCity(),
                request.getState(), request.getPincode());
        return CommunityResponse.fromCommunity(communityRepository.save(community));
    }

    public void deleteCommunity(Long id) {
        if (!communityRepository.existsById(id)) {
            throw new NoSuchElementException("Community not found");
        }
        communityRepository.deleteById(id);
    }

    private Community findCommunity(Long id) {
        return communityRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Community not found"));
    }

    private void applyFields(
            Community community,
            String name,
            String address,
            String city,
            String state,
            String pincode
    ) {
        community.setName(name);
        community.setAddress(address);
        community.setCity(city);
        community.setState(state);
        community.setPincode(pincode);
    }
}
