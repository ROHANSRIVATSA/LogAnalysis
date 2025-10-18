package com.logs.log_analyzer.services;

import com.logs.log_analyzer.parser.LogAnalysisResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps track of all log analysis results and provides
 * summary statistics for the dashboard display.
 * Like a historian recording all log processing activity.
 */
@Service
public class DashboardService {
    private final Map<LocalDateTime, LogAnalysisResult> analysisHistory = new ConcurrentHashMap<>();

    /**
     * Stores a new analysis result with the current timestamp.
     * Thread-safe to handle multiple simultaneous log processing requests.
     *
     * @param result The analyzed log data to store
     */
    public synchronized void saveAnalysisResult(LogAnalysisResult result) {
        analysisHistory.put(LocalDateTime.now(), result);
    }

    /**
     * Calculates the big-picture statistics from all stored analyses:
     * - Total number of analyses performed
     * - Combined count of errors, warnings, and info messages
     *
     * @return A snapshot of key metrics for dashboard display
     */
    public Map<String, Integer> getSummaryStatistics() {
        synchronized (analysisHistory) {
            Map<String, Integer> stats = new HashMap<>();
            int totalErrors = 0;
            int totalWarnings = 0;
            int totalInfos = 0;

            for (LogAnalysisResult result : analysisHistory.values()) {
                totalErrors += result.getErrorCount();
                totalWarnings += result.getWarningCount();
                totalInfos += result.getInfoCount();
            }

            stats.put("totalAnalyses", analysisHistory.size());
            stats.put("totalErrors", totalErrors);
            stats.put("totalWarnings", totalWarnings);
            stats.put("totalInfos", totalInfos);

            return stats;
        }
    }

    /**
     * Gets the complete history of all log analyses performed.
     * Useful for showing trends over time.
     *
     * @return All stored analysis results (without timestamps)
     */
    public List<LogAnalysisResult> getAnalysisHistory() {
        return new ArrayList<>(analysisHistory.values());
    }
}