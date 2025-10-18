package com.logs.log_analyzer;

import com.logs.log_analyzer.parser.LogAnalysisResult;
import com.logs.log_analyzer.services.AlertManager;
import com.logs.log_analyzer.services.PersistentAlertHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * Tests that the AlertManager correctly processes different types of alerts.
 * Verifies that messages are properly categorized and forwarded to the alert handler.
 */
public class AlertManagerTest {

    @Mock
    private PersistentAlertHandler alertHandler; // Our mock alert handler

    @InjectMocks
    private AlertManager alertManager; // The system under test

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this); // Initialize our mocks
    }

    /**
     * Tests that empty log results don't trigger any alerts.
     * The handler shouldn't be called when there's nothing to process.
     */
    @Test
    public void testProcessAlerts_NoAlerts() {
        // Setup - empty log results
        List<String> infoMessages = new ArrayList<>();
        List<String> warningMessages = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        LogAnalysisResult result = new LogAnalysisResult(0, 0, 0,
                infoMessages, warningMessages, errorMessages);

        // Execute
        alertManager.processAlerts(result);

        // Verify - no alerts should be saved
        verify(alertHandler, never()).saveAlert(anyString());
    }

    /**
     * Tests that error-level messages are properly processed.
     * Verifies critical errors trigger exactly one alert each.
     */
    @Test
    public void testProcessAlerts_ErrorAlert() {
        // Setup - one error message
        List<String> infoMessages = new ArrayList<>();
        List<String> warningMessages = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();
        errorMessages.add("ERROR: Critical failure");

        LogAnalysisResult result = new LogAnalysisResult(0, 0, 1,
                infoMessages, warningMessages, errorMessages);

        // Execute
        alertManager.processAlerts(result);

        // Verify - the error was saved exactly once
        verify(alertHandler, times(1)).saveAlert("ERROR: Critical failure");
    }

    /**
     * Tests that warning-level messages are properly processed.
     * Verifies non-critical warnings trigger alerts.
     */
    @Test
    public void testProcessAlerts_WarningAlert() {
        // Setup - one warning message
        List<String> infoMessages = new ArrayList<>();
        List<String> warningMessages = new ArrayList<>();
        warningMessages.add("WARNING: Disk space low");
        List<String> errorMessages = new ArrayList<>();

        LogAnalysisResult result = new LogAnalysisResult(0, 1, 0,
                infoMessages, warningMessages, errorMessages);

        // Execute
        alertManager.processAlerts(result);

        // Verify - the warning was saved exactly once
        verify(alertHandler, times(1)).saveAlert("WARNING: Disk space low");
    }

    /**
     * Tests handling of multiple mixed alerts in one log result.
     * Verifies all message types are processed independently.
     */
    @Test
    public void testProcessAlerts_MultipleAlerts() {
        // Setup - mixed messages (2 warnings, 1 error)
        List<String> infoMessages = new ArrayList<>();
        List<String> warningMessages = new ArrayList<>();
        warningMessages.add("WARNING: Disk space low");
        warningMessages.add("WARNING: High memory usage");
        List<String> errorMessages = new ArrayList<>();
        errorMessages.add("ERROR: Critical failure");

        LogAnalysisResult result = new LogAnalysisResult(0, 2, 1,
                infoMessages, warningMessages, errorMessages);

        // Execute
        alertManager.processAlerts(result);

        // Verify - each message was saved exactly once
        verify(alertHandler, times(1)).saveAlert("ERROR: Critical failure");
        verify(alertHandler, times(1)).saveAlert("WARNING: Disk space low");
        verify(alertHandler, times(1)).saveAlert("WARNING: High memory usage");
    }
}