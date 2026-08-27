package com.colonyconnect.colonyconnect.repository;

import com.colonyconnect.colonyconnect.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByRole(String role);

    Optional<User> findByIdAndRole(Long id, String role);

    List<User> findByRoleAndCommunityId(String role, Long communityId);

    List<User> findByRoleAndBuildingId(String role, Long buildingId);

    long countByRole(String role);

    long countByRoleAndCommunityId(String role, Long communityId);

    long countByRoleAndBuildingId(String role, Long buildingId);

}