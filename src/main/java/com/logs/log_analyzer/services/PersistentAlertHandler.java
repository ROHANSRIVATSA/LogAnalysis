package com.logs.log_analyzer.services;

import com.logs.log_analyzer.parser.LogAnalysisResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * The long-term memory for all alerts - saves every important log message
 * with its timestamp and severity level. Think of it as the black box recorder
 * for your application's log events.
 */
@Service
public class PersistentAlertHandler extends AlertHandler {
    private final List<AlertRecord> alertHistory = new ArrayList<>();

    @Autowired
    private DashboardService dashboardService;

    /**
     * Processes the analyzed logs, saving all messages with their severity level
     * and passing the results along the alert handling chain.
     *
     * @param result The analyzed log data containing messages to process
     */
    @Override
    public void handleAlert(LogAnalysisResult result) {
        LocalDateTime timestamp = LocalDateTime.now();

        if (result.getErrorCount() > 0 && result.getErrorMessages() != null) {
            result.getErrorMessages().forEach(msg ->
                    saveAlert("ERROR: " + msg));
        }

        if (result.getWarningCount() > 0 && result.getWarningMessages() != null) {
            result.getWarningMessages().forEach(msg ->
                    saveAlert("WARNING: " + msg));
        }

        if (result.getInfoCount() > 0 && result.getInfoMessages() != null) {
            result.getInfoMessages().forEach(msg ->
                    saveAlert("INFO: " + msg));
        }

        dashboardService.saveAnalysisResult(result);

        // Pass to next handler in chain if available
        if (nextHandler != null) {
            nextHandler.handleAlert(result);
        }
    }

    /**
     * Stores an individual alert message with its timestamp and severity level.
     *
     * @param alertMessage The complete alert message to store
     */
    public void saveAlert(String alertMessage) {
        if (alertMessage != null && !alertMessage.trim().isEmpty()) {
            LocalDateTime timestamp = LocalDateTime.now();
            // Extract severity level from message prefix
            String level = alertMessage.startsWith("ERROR") ? "ERROR" :
                    alertMessage.startsWith("WARNING") ? "WARNING" : "INFO";

            // Record the alert in our history
            alertHistory.add(new AlertRecord(timestamp, level, 1));
            System.out.println(level + " Alert: " + alertMessage);
        }
    }

    /**
     * Gets the complete history of all recorded alerts.
     *
     * @return A copy of all alert records (safe from modification)
     */
    public List<AlertRecord> getAlertHistory() {
        return new ArrayList<>(alertHistory);
    }

    /**
     * Represents a single recorded alert with its key details.
     * Immutable to ensure data integrity.
     */
    public static class AlertRecord {
        private final LocalDateTime timestamp;  // When the alert occurred
        private final String level;           // Severity (ERROR/WARNING/INFO)
        private final int count;               // Always 1 for single alerts

        public AlertRecord(LocalDateTime timestamp, String level, int count) {
            this.timestamp = timestamp;
            this.level = level;
            this.count = count;
        }

        // Simple getters
        public LocalDateTime getTimestamp() { return timestamp; }
        public String getLevel() { return level; }
        public int getCount() { return count; }
    }
}