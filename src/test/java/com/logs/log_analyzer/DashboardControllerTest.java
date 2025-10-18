package com.logs.log_analyzer;

import com.logs.log_analyzer.controller.DashboardController;
import com.logs.log_analyzer.services.DashboardService;
import com.logs.log_analyzer.services.PersistentAlertHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/**
 * Tests the DashboardController to ensure it properly retrieves and returns
 * log statistics from the service layer.
 */
@ExtendWith(MockitoExtension.class)
public class DashboardControllerTest {

    @Mock
    private DashboardService dashboardService; // Mock service that provides statistics

    @Mock
    private PersistentAlertHandler alertHandler; // Mock alert handler (not used in this test)

    @InjectMocks
    private DashboardController dashboardController; // The controller we're testing

    /**
     * Tests that the controller correctly returns statistics
     * from the dashboard service without modification.
     */
    @Test
    public void testGetStats() {
        // Setup - tell our mock service what to return
        when(dashboardService.getSummaryStatistics())
                .thenReturn(Map.of(
                        "totalAnalyses", 10,   // 10 log files processed
                        "totalErrors", 5,      // 5 error messages found
                        "totalWarnings", 3,    // 3 warnings found
                        "totalInfos", 2        // 2 info messages found
                ));

        // Execute - call the controller method
        Map<String, Integer> result = dashboardController.getStats();

        // Verify - check each statistic matches what we expect
        assertEquals(10, result.get("totalAnalyses"), "Should return correct analysis count");
        assertEquals(5, result.get("totalErrors"), "Should return correct error count");
        assertEquals(3, result.get("totalWarnings"), "Should return correct warning count");
        assertEquals(2, result.get("totalInfos"), "Should return correct info count");
    }
}