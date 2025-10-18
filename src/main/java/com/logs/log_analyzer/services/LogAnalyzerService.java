package com.logs.log_analyzer.services;

import org.springframework.stereotype.Service;

/**
 * Service class for analyzing log content.
 * This class contains a method to analyze logs for specific keywords ("ERROR" and "WARNING").
 * It returns an appropriate message based on the presence of these keywords in the log content.
 */
@Service
public class LogAnalyzerService {

    /**
     * Analyzes the given log content for the presence of specific keywords ("ERROR" and "WARNING").
     * If an "ERROR" is found, it returns a message indicating that an error was found in the logs.
     * If a "WARNING" is found, it returns a message indicating that a warning was found.
     * If neither is found, it returns a message indicating that the logs are clean.
     *
     * @param logContent The content of the log to be analyzed.
     * @return A message indicating the result of the analysis.
     */
    public String analyzeLogs(String logContent) {
        if (logContent.contains("ERROR")) {
            return "Error found in logs!";
        }

        else if (logContent.contains("WARNING")) {
            return "Warning found in logs!";
        }

        return "Logs are clean.";
    }
}