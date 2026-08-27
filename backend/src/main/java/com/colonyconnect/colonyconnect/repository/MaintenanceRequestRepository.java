package com.colonyconnect.colonyconnect.repository;

import com.colonyconnect.colonyconnect.model.MaintenanceRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {
    List<MaintenanceRequest> findByResident_Id(Long residentId);
    List<MaintenanceRequest> findByCommunity_Id(Long communityId);
    List<MaintenanceRequest> findByBuilding_Id(Long buildingId);

    long countByStatus(String status);
    long countByCommunity_IdAndStatus(Long communityId, String status);
    long countByBuilding_IdAndStatus(Long buildingId, String status);
    long countByResident_IdAndStatus(Long residentId, String status);
}
