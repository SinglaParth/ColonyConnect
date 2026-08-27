package com.colonyconnect.colonyconnect.service;

import com.colonyconnect.colonyconnect.dto.CreateUserRequest;
import com.colonyconnect.colonyconnect.dto.UpdateUserRequest;
import com.colonyconnect.colonyconnect.dto.UserResponse;
import com.colonyconnect.colonyconnect.exception.EmailAlreadyExistsException;
import com.colonyconnect.colonyconnect.model.User;
import com.colonyconnect.colonyconnect.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse createUser(CreateUserRequest request) {
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setCommunityId(request.getCommunityId());
        user.setBuildingId(request.getBuildingId());

        User saved = userRepository.save(user);
        return UserResponse.fromUser(saved);
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::fromUser)
                .collect(Collectors.toList());
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        return UserResponse.fromUser(user);
    }

    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(existing.getEmail())) {
            Optional<User> byEmail = userRepository.findByEmail(request.getEmail());
            if (byEmail.isPresent() && !byEmail.get().getId().equals(id)) {
                throw new EmailAlreadyExistsException("Email already exists");
            }
            existing.setEmail(request.getEmail());
        }

        if (request.getName() != null) {
            existing.setName(request.getName());
        }

        if (request.getRole() != null) {
            existing.setRole(request.getRole());
        }

        if (request.getCommunityId() != null) {
            existing.setCommunityId(request.getCommunityId());
        }

        if (request.getBuildingId() != null) {
            existing.setBuildingId(request.getBuildingId());
        }

        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            existing.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        User saved = userRepository.save(existing);
        return UserResponse.fromUser(saved);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new NoSuchElementException("User not found");
        }

        userRepository.deleteById(id);
    }
}