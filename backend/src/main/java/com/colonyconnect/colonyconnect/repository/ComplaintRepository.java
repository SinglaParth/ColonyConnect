package com.colonyconnect.colonyconnect.repository;

import com.colonyconnect.colonyconnect.model.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByResident_Id(Long residentId);

    List<Complaint> findByCommunity_Id(Long communityId);

    List<Complaint> findByBuilding_Id(Long buildingId);

    long countByStatus(String status);
    long countByCommunity_IdAndStatus(Long communityId, String status);
    long countByBuilding_IdAndStatus(Long buildingId, String status);
    long countByResident_IdAndStatus(Long residentId, String status);
}
