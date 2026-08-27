package com.colonyconnect.colonyconnect.controller;

import com.colonyconnect.colonyconnect.dto.DashboardResponse;
import com.colonyconnect.colonyconnect.service.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard(Authentication authentication) {
        return dashboardService.getDashboard(authentication);
    }
}
