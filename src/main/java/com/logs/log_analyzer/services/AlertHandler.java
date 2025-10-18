package com.logs.log_analyzer.services;

import com.logs.log_analyzer.parser.LogAnalysisResult;

/**
 * Abstract class that defines a handler in the chain of responsibility for alert handling.
 * This class is intended to be extended by specific alert handlers that will process
 * alerts based on the log analysis results.
 */
public abstract class AlertHandler {

    /**
     * The next handler in the chain of responsibility.
     * This is used to pass the alert to the next handler if the current handler
     * cannot handle the alert.
     */
    protected AlertHandler nextHandler;

    /**
     * Sets the next handler in the chain of responsibility.
     *
     * @param nextHandler The next handler that will process the alert if the
     *                    current handler cannot handle it.
     */
    public void setNextHandler(AlertHandler nextHandler) {
        this.nextHandler = nextHandler;
    }

    /**
     * Abstract method that must be implemented by concrete handlers to handle the
     * alert based on the log analysis result. If the current handler cannot process
     * the alert, it should pass it on to the next handler in the chain.
     *
     * @param result The result of the log analysis that contains the information
     *               about the log messages and their severity.
     */
    public abstract void handleAlert(LogAnalysisResult result);
}