package com.logs.log_analyzer.services;

import com.logs.log_analyzer.parser.LogAnalysisResult;
import org.springframework.stereotype.Service;

/**
 * Handler class responsible for processing "ERROR" level alerts.
 * This class checks if there are any errors in the log analysis result and processes them accordingly.
 * If there are any remaining handlers in the chain, the alert is passed to the next handler.
 */
@Service
public class ErrorAlertHandler extends AlertHandler {

    /**
     * Handles the "ERROR" alert by checking the error count in the log analysis result.
     * If errors are found, it prints an alert message to the console.
     *
     * After handling the alert, if there are any subsequent handlers in the chain,
     * the alert is passed on to the next handler for further processing.
     *
     * @param result The result of the log analysis, containing error information.
     */
    @Override
    public void handleAlert(LogAnalysisResult result) {
        // Check if there are any errors in the log analysis result
        if (result.getErrorCount() > 0) {
            System.out.println("ERROR Alert: There are " + result.getErrorCount() + " ERROR messages.");
        }

        // If there is a next handler in the chain, pass the alert to the next handler
        if (nextHandler != null) {
            nextHandler.handleAlert(result);
        }
    }
}