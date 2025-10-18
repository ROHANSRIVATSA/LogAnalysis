package com.logs.log_analyzer.services;

import com.logs.log_analyzer.parser.LogAnalysisResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * The traffic cop for alerts - decides where different types
 * of log messages should go and makes sure they get handled properly.
 * Works with a team of specialized handlers for each alert level.
 */
@Service
public class AlertManager {
    private final PersistentAlertHandler persistentAlertHandler;
    private InfoAlertHandler infoAlertHandler;
    private WarningAlertHandler warningAlertHandler;
    private ErrorAlertHandler errorAlertHandler;

    /**
     * Creates the alert manager with its most important handler -
     * the one that makes sure alerts get saved no matter what.
     *
     * @param persistentAlertHandler The must-have handler that saves all alerts
     */
    @Autowired
    public AlertManager(PersistentAlertHandler persistentAlertHandler) {
        this.persistentAlertHandler = persistentAlertHandler;
    }

    /**
     * Adds the info message specialist to our team.
     */
    @Autowired
    public void setInfoAlertHandler(InfoAlertHandler infoAlertHandler) {
        this.infoAlertHandler = infoAlertHandler;
    }

    /**
     * Adds the warning specialist to our team.
     */
    @Autowired
    public void setWarningAlertHandler(WarningAlertHandler warningAlertHandler) {
        this.warningAlertHandler = warningAlertHandler;
    }

    /**
     * Adds the error specialist to our team.
     */
    @Autowired
    public void setErrorAlertHandler(ErrorAlertHandler errorAlertHandler) {
        this.errorAlertHandler = errorAlertHandler;
    }

    /**
     * Takes freshly analyzed log results and routes them to the
     * appropriate handlers. Makes sure:
     * - All alerts get saved
     * - Special handlers get notified about their specific alert types
     * - Nothing breaks if some handlers aren't available
     *
     * @param result The analyzed log data containing messages to process
     */
    public void processAlerts(LogAnalysisResult result) {
        if (result == null || persistentAlertHandler == null) {
            return;
        }

        if (result.getErrorCount() > 0 && result.getErrorMessages() != null) {
            result.getErrorMessages().forEach(persistentAlertHandler::saveAlert);
            if (errorAlertHandler != null) {
                errorAlertHandler.handleAlert(result);
            }
        }

        if (result.getWarningCount() > 0 && result.getWarningMessages() != null) {
            result.getWarningMessages().forEach(persistentAlertHandler::saveAlert);
            if (warningAlertHandler != null) {
                warningAlertHandler.handleAlert(result);
            }
        }

        if (result.getInfoCount() > 0 && result.getInfoMessages() != null) {
            result.getInfoMessages().forEach(persistentAlertHandler::saveAlert);
            if (infoAlertHandler != null) {
                infoAlertHandler.handleAlert(result);
            }
        }
    }
}