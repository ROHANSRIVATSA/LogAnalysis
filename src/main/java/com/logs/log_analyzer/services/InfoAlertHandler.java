package com.logs.log_analyzer.services;

import com.logs.log_analyzer.parser.LogAnalysisResult;
import org.springframework.stereotype.Service;

/**
 * Handles routine informational alerts from log files.
 * These aren't typically urgent - just keeping you in the loop
 * about normal system activity.
 */
@Service
public class InfoAlertHandler extends AlertHandler {

    /**
     * Processes informational log messages and passes the results
     * down the alert handling chain.
     *
     * @param result Contains all the analyzed log information
     */
    @Override
    public void handleAlert(LogAnalysisResult result) {
        // Only notify if we actually have info messages
        if (result.getInfoCount() > 0) {
            System.out.println("INFO Alert: There are " + result.getInfoCount() + " INFO messages.");
        }

        // Pass along to the next handler in the chain (if there is one)
        if (nextHandler != null) {
            nextHandler.handleAlert(result);
        }
    }
}