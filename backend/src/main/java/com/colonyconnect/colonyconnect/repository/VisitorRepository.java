package com.colonyconnect.colonyconnect.repository;

import com.colonyconnect.colonyconnect.model.Visitor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDateTime;

public interface VisitorRepository extends JpaRepository<Visitor, Long> {

    List<Visitor> findByCommunity_Id(Long communityId);

    List<Visitor> findByBuilding_Id(Long buildingId);

    List<Visitor> findByResidentHost_Id(Long residentHostId);

    long countByStatus(String status);
    long countByCommunity_IdAndStatus(Long communityId, String status);
    long countByBuilding_IdAndStatus(Long buildingId, String status);
    long countByResidentHost_IdAndStatus(Long residentHostId, String status);
    long countByBuilding_IdAndStatusAndCheckOutTimeBetween(
            Long buildingId, String status, LocalDateTime start, LocalDateTime end);
    long countByCommunity_IdAndStatusAndCheckOutTimeBetween(
            Long communityId, String status, LocalDateTime start, LocalDateTime end);
}
