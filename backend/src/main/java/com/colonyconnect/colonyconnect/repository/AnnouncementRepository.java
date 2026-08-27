package com.colonyconnect.colonyconnect.repository;

import com.colonyconnect.colonyconnect.model.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    List<Announcement> findByCommunity_IdAndBuildingIsNull(Long communityId);

    List<Announcement> findByCommunity_IdAndBuilding_Id(Long communityId, Long buildingId);

    List<Announcement> findByCommunity_Id(Long communityId);

    List<Announcement> findByBuilding_Id(Long buildingId);

    long countByCommunity_Id(Long communityId);
    long countByCommunity_IdAndBuildingIsNull(Long communityId);
    long countByCommunity_IdAndBuilding_Id(Long communityId, Long buildingId);
    long countByBuilding_Id(Long buildingId);
}
