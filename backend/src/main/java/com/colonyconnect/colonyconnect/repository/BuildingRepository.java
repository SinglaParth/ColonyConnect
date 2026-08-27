package com.colonyconnect.colonyconnect.repository;

import com.colonyconnect.colonyconnect.model.Building;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BuildingRepository extends JpaRepository<Building, Long> {

    List<Building> findByCommunity_Id(Long communityId);

    Optional<Building> findByIdAndCommunity_Id(Long id, Long communityId);

    long countByCommunity_Id(Long communityId);
}
