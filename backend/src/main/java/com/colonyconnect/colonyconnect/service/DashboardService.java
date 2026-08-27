package com.colonyconnect.colonyconnect.service;

import com.colonyconnect.colonyconnect.dto.DashboardResponse;
import com.colonyconnect.colonyconnect.model.Building;
import com.colonyconnect.colonyconnect.model.User;
import com.colonyconnect.colonyconnect.repository.AnnouncementRepository;
import com.colonyconnect.colonyconnect.repository.BuildingRepository;
import com.colonyconnect.colonyconnect.repository.CommunityRepository;
import com.colonyconnect.colonyconnect.repository.ComplaintRepository;
import com.colonyconnect.colonyconnect.repository.MaintenanceRequestRepository;
import com.colonyconnect.colonyconnect.repository.UserRepository;
import com.colonyconnect.colonyconnect.repository.VisitorRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class DashboardService {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";
    private static final String COMMUNITY_ADMIN = "COMMUNITY_ADMIN";
    private static final String BUILDING_ADMIN = "BUILDING_ADMIN";
    private static final String RESIDENT = "RESIDENT";
    private static final String SECURITY_GUARD = "SECURITY_GUARD";

    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final BuildingRepository buildingRepository;
    private final ComplaintRepository complaintRepository;
    private final AnnouncementRepository announcementRepository;
    private final VisitorRepository visitorRepository;
    private final MaintenanceRequestRepository maintenanceRequestRepository;

    public DashboardService(
            UserRepository userRepository,
            CommunityRepository communityRepository,
            BuildingRepository buildingRepository,
            ComplaintRepository complaintRepository,
            AnnouncementRepository announcementRepository,
            VisitorRepository visitorRepository,
            MaintenanceRequestRepository maintenanceRequestRepository
    ) {
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.buildingRepository = buildingRepository;
        this.complaintRepository = complaintRepository;
        this.announcementRepository = announcementRepository;
        this.visitorRepository = visitorRepository;
        this.maintenanceRequestRepository = maintenanceRequestRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Authentication authentication) {
        User user = findAuthenticatedUser(authentication);
        String role = normalizeRole(user.getRole());

        return switch (role) {
            case SUPER_ADMIN -> buildSystemDashboard();
            case COMMUNITY_ADMIN -> buildCommunityDashboard(user);
            case BUILDING_ADMIN -> buildBuildingDashboard(user);
            case RESIDENT -> buildResidentDashboard(user);
            case SECURITY_GUARD -> buildGuardDashboard(user);
            default -> throw new AccessDeniedException("Unsupported dashboard role");
        };
    }

    private DashboardResponse buildSystemDashboard() {
        Map<String, Long> stats = new LinkedHashMap<>();
        addComplaintStats(stats, null, null);
        addVisitorStats(stats, null, null);
        addMaintenanceStats(stats, null, null);
        stats.put("totalUsers", userRepository.count());
        stats.put("totalCommunities", communityRepository.count());
        stats.put("totalBuildings", buildingRepository.count());
        stats.put("totalResidents", userRepository.countByRole(RESIDENT));
        stats.put("totalAnnouncements", announcementRepository.count());
        return response(SUPER_ADMIN, null, null, null, null, stats);
    }

    private DashboardResponse buildCommunityDashboard(User user) {
        Long communityId = requireCommunity(user);
        communityRepository.findById(communityId)
                .orElseThrow(() -> new NoSuchElementException("Assigned community not found"));

        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("totalBuildings", buildingRepository.countByCommunity_Id(communityId));
        stats.put("totalResidents", userRepository.countByRoleAndCommunityId(RESIDENT, communityId));
        addComplaintStats(stats, communityId, null);
        addVisitorStats(stats, communityId, null);
        addMaintenanceStats(stats, communityId, null);
        stats.put("totalAnnouncements", announcementRepository.countByCommunity_Id(communityId));
        return response(COMMUNITY_ADMIN, communityId, null, null, null, stats);
    }

    private DashboardResponse buildBuildingDashboard(User user) {
        Long communityId = requireCommunity(user);
        Long buildingId = requireBuilding(user);
        Building building = buildingRepository.findByIdAndCommunity_Id(buildingId, communityId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Assigned building does not belong to the assigned community"));

        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("totalResidents", userRepository.countByRoleAndBuildingId(RESIDENT, building.getId()));
        addComplaintStats(stats, null, buildingId);
        addVisitorStats(stats, null, buildingId);
        addMaintenanceStats(stats, null, buildingId);
        stats.put("totalRelevantAnnouncements", announcementRepository.countByCommunity_IdAndBuildingIsNull(communityId)
                + announcementRepository.countByCommunity_IdAndBuilding_Id(communityId, buildingId));
        return response(BUILDING_ADMIN, communityId, buildingId, null, null, stats);
    }

    private DashboardResponse buildResidentDashboard(User user) {
        Long communityId = requireCommunity(user);
        Long buildingId = requireBuilding(user);
        buildingRepository.findByIdAndCommunity_Id(buildingId, communityId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Resident building does not belong to the resident's community"));

        Map<String, Long> stats = new LinkedHashMap<>();
        addComplaintStatsForResident(stats, user.getId());
        addMaintenanceStatsForResident(stats, user.getId());
        stats.put("expectedVisitors", visitorRepository.countByResidentHost_IdAndStatus(user.getId(), "EXPECTED"));
        stats.put("currentlyCheckedInVisitors",
                visitorRepository.countByResidentHost_IdAndStatus(user.getId(), "CHECKED_IN"));
        stats.put("relevantAnnouncementCount",
                announcementRepository.countByCommunity_IdAndBuildingIsNull(communityId)
                        + announcementRepository.countByCommunity_IdAndBuilding_Id(communityId, buildingId));
        return response(RESIDENT, communityId, buildingId, user.getId(), user.getName(), stats);
    }

    private DashboardResponse buildGuardDashboard(User user) {
        Long communityId = requireCommunity(user);
        Long buildingId = user.getBuildingId();
        if (buildingId != null) {
            buildingRepository.findByIdAndCommunity_Id(buildingId, communityId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Assigned building does not belong to the assigned community"));
        } else {
            communityRepository.findById(communityId)
                    .orElseThrow(() -> new NoSuchElementException("Assigned community not found"));
        }

        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        Map<String, Long> stats = new LinkedHashMap<>();
        if (buildingId == null) {
            stats.put("expectedVisitors", visitorRepository.countByCommunity_IdAndStatus(communityId, "EXPECTED"));
            stats.put("checkedInVisitors", visitorRepository.countByCommunity_IdAndStatus(communityId, "CHECKED_IN"));
            stats.put("checkedOutToday",
                    visitorRepository.countByCommunity_IdAndStatusAndCheckOutTimeBetween(
                            communityId, "CHECKED_OUT", start, end));
        } else {
            stats.put("expectedVisitors", visitorRepository.countByBuilding_IdAndStatus(buildingId, "EXPECTED"));
            stats.put("checkedInVisitors", visitorRepository.countByBuilding_IdAndStatus(buildingId, "CHECKED_IN"));
            stats.put("checkedOutToday",
                    visitorRepository.countByBuilding_IdAndStatusAndCheckOutTimeBetween(
                            buildingId, "CHECKED_OUT", start, end));
        }
        return response(SECURITY_GUARD, communityId, buildingId, null, null, stats);
    }

    private void addComplaintStats(Map<String, Long> stats, Long communityId, Long buildingId) {
        stats.put("totalComplaints", countComplaint(communityId, buildingId, null));
        stats.put("openComplaints", countComplaint(communityId, buildingId, "OPEN"));
        stats.put("inProgressComplaints", countComplaint(communityId, buildingId, "IN_PROGRESS"));
        stats.put("resolvedComplaints", countComplaint(communityId, buildingId, "RESOLVED"));
        stats.put("closedComplaints", countComplaint(communityId, buildingId, "CLOSED"));
    }

    private long countComplaint(Long communityId, Long buildingId, String status) {
        if (communityId == null && buildingId == null) {
            return status == null ? complaintRepository.count() : complaintRepository.countByStatus(status);
        }
        if (buildingId != null) {
            return status == null
                    ? complaintRepository.countByBuilding_IdAndStatus(buildingId, "OPEN")
                            + complaintRepository.countByBuilding_IdAndStatus(buildingId, "IN_PROGRESS")
                            + complaintRepository.countByBuilding_IdAndStatus(buildingId, "RESOLVED")
                            + complaintRepository.countByBuilding_IdAndStatus(buildingId, "CLOSED")
                    : complaintRepository.countByBuilding_IdAndStatus(buildingId, status);
        }
        return status == null
                ? complaintRepository.countByCommunity_IdAndStatus(communityId, "OPEN")
                        + complaintRepository.countByCommunity_IdAndStatus(communityId, "IN_PROGRESS")
                        + complaintRepository.countByCommunity_IdAndStatus(communityId, "RESOLVED")
                        + complaintRepository.countByCommunity_IdAndStatus(communityId, "CLOSED")
                : complaintRepository.countByCommunity_IdAndStatus(communityId, status);
    }

    private void addComplaintStatsForResident(Map<String, Long> stats, Long residentId) {
        stats.put("totalComplaints", countResidentComplaint(residentId, null));
        stats.put("openComplaints", countResidentComplaint(residentId, "OPEN"));
        stats.put("inProgressComplaints", countResidentComplaint(residentId, "IN_PROGRESS"));
        stats.put("resolvedComplaints", countResidentComplaint(residentId, "RESOLVED"));
        stats.put("closedComplaints", countResidentComplaint(residentId, "CLOSED"));
    }

    private long countResidentComplaint(Long residentId, String status) {
        if (status != null) return complaintRepository.countByResident_IdAndStatus(residentId, status);
        return countResidentComplaint(residentId, "OPEN") + countResidentComplaint(residentId, "IN_PROGRESS")
                + countResidentComplaint(residentId, "RESOLVED") + countResidentComplaint(residentId, "CLOSED");
    }

    private void addVisitorStats(Map<String, Long> stats, Long communityId, Long buildingId) {
        stats.put("totalVisitors", countVisitor(communityId, buildingId, null));
        stats.put("expectedVisitors", countVisitor(communityId, buildingId, "EXPECTED"));
        stats.put("checkedInVisitors", countVisitor(communityId, buildingId, "CHECKED_IN"));
        stats.put("checkedOutVisitors", countVisitor(communityId, buildingId, "CHECKED_OUT"));
    }

    private long countVisitor(Long communityId, Long buildingId, String status) {
        if (buildingId != null) {
            return status == null ? visitorRepository.countByBuilding_IdAndStatus(buildingId, "EXPECTED")
                    + visitorRepository.countByBuilding_IdAndStatus(buildingId, "CHECKED_IN")
                    + visitorRepository.countByBuilding_IdAndStatus(buildingId, "CHECKED_OUT")
                    + visitorRepository.countByBuilding_IdAndStatus(buildingId, "REJECTED")
                    : visitorRepository.countByBuilding_IdAndStatus(buildingId, status);
        }
        if (communityId != null) {
            return status == null ? visitorRepository.countByCommunity_IdAndStatus(communityId, "EXPECTED")
                    + visitorRepository.countByCommunity_IdAndStatus(communityId, "CHECKED_IN")
                    + visitorRepository.countByCommunity_IdAndStatus(communityId, "CHECKED_OUT")
                    + visitorRepository.countByCommunity_IdAndStatus(communityId, "REJECTED")
                    : visitorRepository.countByCommunity_IdAndStatus(communityId, status);
        }
        return status == null ? visitorRepository.count() : visitorRepository.countByStatus(status);
    }

    private void addMaintenanceStats(Map<String, Long> stats, Long communityId, Long buildingId) {
        stats.put("totalMaintenanceRequests", countMaintenance(communityId, buildingId, null));
        stats.put("openMaintenanceRequests", countMaintenance(communityId, buildingId, "OPEN"));
        stats.put("assignedMaintenanceRequests", countMaintenance(communityId, buildingId, "ASSIGNED"));
        stats.put("inProgressMaintenanceRequests", countMaintenance(communityId, buildingId, "IN_PROGRESS"));
        stats.put("completedMaintenanceRequests", countMaintenance(communityId, buildingId, "COMPLETED"));
        stats.put("cancelledMaintenanceRequests", countMaintenance(communityId, buildingId, "CANCELLED"));
    }

    private long countMaintenance(Long communityId, Long buildingId, String status) {
        if (buildingId != null) {
            return status == null ? maintenanceRequestRepository.countByBuilding_IdAndStatus(buildingId, "OPEN")
                    + maintenanceRequestRepository.countByBuilding_IdAndStatus(buildingId, "ASSIGNED")
                    + maintenanceRequestRepository.countByBuilding_IdAndStatus(buildingId, "IN_PROGRESS")
                    + maintenanceRequestRepository.countByBuilding_IdAndStatus(buildingId, "COMPLETED")
                    + maintenanceRequestRepository.countByBuilding_IdAndStatus(buildingId, "CANCELLED")
                    : maintenanceRequestRepository.countByBuilding_IdAndStatus(buildingId, status);
        }
        if (communityId != null) {
            return status == null ? maintenanceRequestRepository.countByCommunity_IdAndStatus(communityId, "OPEN")
                    + maintenanceRequestRepository.countByCommunity_IdAndStatus(communityId, "ASSIGNED")
                    + maintenanceRequestRepository.countByCommunity_IdAndStatus(communityId, "IN_PROGRESS")
                    + maintenanceRequestRepository.countByCommunity_IdAndStatus(communityId, "COMPLETED")
                    + maintenanceRequestRepository.countByCommunity_IdAndStatus(communityId, "CANCELLED")
                    : maintenanceRequestRepository.countByCommunity_IdAndStatus(communityId, status);
        }
        return status == null ? maintenanceRequestRepository.count() : maintenanceRequestRepository.countByStatus(status);
    }

    private void addMaintenanceStatsForResident(Map<String, Long> stats, Long residentId) {
        stats.put("totalMaintenanceRequests", countResidentMaintenance(residentId, null));
        stats.put("openMaintenanceRequests", countResidentMaintenance(residentId, "OPEN"));
        stats.put("assignedMaintenanceRequests", countResidentMaintenance(residentId, "ASSIGNED"));
        stats.put("inProgressMaintenanceRequests", countResidentMaintenance(residentId, "IN_PROGRESS"));
        stats.put("completedMaintenanceRequests", countResidentMaintenance(residentId, "COMPLETED"));
        stats.put("cancelledMaintenanceRequests", countResidentMaintenance(residentId, "CANCELLED"));
    }

    private long countResidentMaintenance(Long residentId, String status) {
        if (status != null) return maintenanceRequestRepository.countByResident_IdAndStatus(residentId, status);
        return countResidentMaintenance(residentId, "OPEN") + countResidentMaintenance(residentId, "ASSIGNED")
                + countResidentMaintenance(residentId, "IN_PROGRESS") + countResidentMaintenance(residentId, "COMPLETED")
                + countResidentMaintenance(residentId, "CANCELLED");
    }

    private Long requireCommunity(User user) {
        if (user.getCommunityId() == null) {
            throw new IllegalArgumentException("User has no assigned community");
        }
        return user.getCommunityId();
    }

    private Long requireBuilding(User user) {
        if (user.getBuildingId() == null) {
            throw new IllegalArgumentException("User has no assigned building");
        }
        return user.getBuildingId();
    }

    private DashboardResponse response(
            String role, Long communityId, Long buildingId,
            Long residentId, String residentName, Map<String, Long> stats
    ) {
        return new DashboardResponse(role, communityId, buildingId, residentId, residentName, stats);
    }

    private User findAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    private String normalizeRole(String role) {
        return role == null ? "" : role.trim().toUpperCase();
    }
}
