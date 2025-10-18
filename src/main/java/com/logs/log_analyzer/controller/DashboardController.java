package com.logs.log_analyzer.controller;

import com.logs.log_analyzer.services.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Handles all requests for the dashboard overview - the main screen
 * that shows key metrics and statistics about the logs.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Creates the controller and connects it to the dashboard service
     * that does the actual number crunching.
     *
     * @param dashboardService The backend service that calculates all the statistics
     */
    @Autowired
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * Gets the main statistics shown on the dashboard, like:
     * - Total log entries
     * - Error counts
     * - System warnings
     * - Other key metrics
     *
     * @return A simple map of statistic names to their current values
     */
    @GetMapping("/stats")
    public Map<String, Integer> getStats() {
        return dashboardService.getSummaryStatistics();
    }
}