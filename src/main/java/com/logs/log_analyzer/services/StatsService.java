package com.logs.log_analyzer.services;

import com.logs.log_analyzer.parser.LogAnalysisResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Keeps a running tally of all log analysis metrics.
 * Like a scoreboard that tracks how many of each type of log message we've seen.
 */
@Service
public class StatsService {
    private static final Logger logger = LoggerFactory.getLogger(StatsService.class);

    // Our counters - thread-safe through synchronized methods
    private int totalAnalyses = 0;    // Total log files processed
    private int totalErrors = 0;      // All error messages counted
    private int totalWarnings = 0;    // All warning messages counted
    private int totalInfos = 0;       // All info messages counted

    /**
     * Updates our counters with new log analysis results.
     * Thread-safe to handle concurrent log processing.
     *
     * @param result The latest analysis to incorporate into our stats
     */
    public synchronized void updateStatistics(LogAnalysisResult result) {
        totalAnalyses++;
        totalErrors += result.getErrorCount();
        totalWarnings += result.getWarningCount();
        totalInfos += result.getInfoCount();

        logger.info("Updated statistics - Analyses: {}, Errors: {}, Warnings: {}, Infos: {}",
                totalAnalyses, totalErrors, totalWarnings, totalInfos);
    }

    /**
     * Gets a snapshot of the current statistics.
     *
     * @return An immutable package of all current counts
     */
    public synchronized DashboardStats getStatistics() {
        logger.debug("Retrieving current statistics");
        return new DashboardStats(totalAnalyses, totalErrors, totalWarnings, totalInfos);
    }

    /**
     * A read-only package of statistics that can be safely shared.
     * Contains totals as of when it was created.
     */
    public static class DashboardStats {
        private final int totalAnalyses;   // Total analyses performed
        private final int totalErrors;     // Cumulative error count
        private final int totalWarnings;   // Cumulative warning count
        private final int totalInfos;      // Cumulative info count

        public DashboardStats(int totalAnalyses, int totalErrors,
                              int totalWarnings, int totalInfos) {
            this.totalAnalyses = totalAnalyses;
            this.totalErrors = totalErrors;
            this.totalWarnings = totalWarnings;
            this.totalInfos = totalInfos;
        }

        public int getTotalAnalyses() { return totalAnalyses; }
        public int getTotalErrors() { return totalErrors; }
        public int getTotalWarnings() { return totalWarnings; }
        public int getTotalInfos() { return totalInfos; }
    }
}