package com.logs.log_analyzer.parser;

import java.util.List;

/**
 * A container for all the important information we extract from log files.
 * Think of it as a neatly organized report card showing what happened in your logs.
 */
public class LogAnalysisResult {
    // The numbers
    private final int infoCount;          // How many routine info messages we found
    private final int warningCount;       // Count of potential issues to watch
    private final int errorCount;         // Count of serious problems that need attention

    // The actual messages
    private final List<String> infoMessages;      // All the INFO level log entries
    private final List<String> warningMessages;   // All the WARNING level entries
    private final List<String> errorMessages;     // All the ERROR level entries

    /**
     * Creates a new log analysis result with all the extracted data.
     *
     * @param infoCount      Number of INFO level messages
     * @param warningCount   Number of WARNING level messages
     * @param errorCount     Number of ERROR level messages
     * @param infoMessages   Complete INFO messages for reference
     * @param warningMessages Complete WARNING messages
     * @param errorMessages  Complete ERROR messages
     */
    public LogAnalysisResult(int infoCount, int warningCount, int errorCount,
                             List<String> infoMessages, List<String> warningMessages,
                             List<String> errorMessages) {
        this.infoCount = infoCount;
        this.warningCount = warningCount;
        this.errorCount = errorCount;
        this.infoMessages = infoMessages;
        this.warningMessages = warningMessages;
        this.errorMessages = errorMessages;
    }

    /** @return How many routine log messages were found */
    public int getInfoCount() {
        return infoCount;
    }

    /** @return Count of potential issues that might need checking */
    public int getWarningCount() {
        return warningCount;
    }

    /** @return Count of serious problems that need immediate attention */
    public int getErrorCount() {
        return errorCount;
    }

    /** @return The complete list of INFO level messages */
    public List<String> getInfoMessages() {
        return infoMessages;
    }

    /** @return The complete list of WARNING level messages */
    public List<String> getWarningMessages() {
        return warningMessages;
    }

    /** @return The complete list of ERROR level messages */
    public List<String> getErrorMessages() {
        return errorMessages;
    }
}