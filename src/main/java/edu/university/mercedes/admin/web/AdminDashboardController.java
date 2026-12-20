package edu.university.mercedes.admin.web;

import edu.university.mercedes.admin.application.AdminDashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminDashboardController {
    private final AdminDashboardService dashboard;
    public AdminDashboardController(AdminDashboardService dashboard) { this.dashboard = dashboard; }
    @GetMapping("/api/v1/admin/dashboard")
    public AdminDashboardService.Statistics statistics(Authentication auth) { return dashboard.statistics(auth); }
}
