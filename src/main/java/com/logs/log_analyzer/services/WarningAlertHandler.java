package com.logs.log_analyzer.services;

import com.logs.log_analyzer.parser.LogAnalysisResult;
import org.springframework.stereotype.Service;

/**
 * Handler class for processing warning alerts.
 * This class checks if there are any warning messages in the log analysis result.
 * If warnings are found, it prints a warning alert and passes the request to the next handler in the chain.
 */
@Service
public class WarningAlertHandler extends AlertHandler {

    /**
     * Handles the alert based on the number of warning messages in the log analysis result.
     * If the number of warnings is greater than zero, it prints a warning alert.
     * Then, it passes the handling request to the next handler in the chain, if any.
     *
     * @param result The result of the log analysis, containing counts and messages of warnings.
     */
    @Override
    public void handleAlert(LogAnalysisResult result) {
        // Check if there are any warnings
        if (result.getWarningCount() > 0) {
            System.out.println("WARNING Alert: There are " + result.getWarningCount() + " WARNING messages.");
        }
        // Pass the handling to the next handler, if one exists
        if (nextHandler != null) {
            nextHandler.handleAlert(result);
        }
    }
}