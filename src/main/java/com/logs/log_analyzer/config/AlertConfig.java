package com.logs.log_analyzer.config;

import com.logs.log_analyzer.services.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Sets up all the alert-related components needed for the log analyzer.
 * This is where we wire together the different alert handlers that will
 * process various types of log messages.
 */
@Configuration
public class AlertConfig {

    /**
     * Creates the central alert manager that routes different types of alerts
     * to their appropriate handlers.
     *
     * @param persistentAlertHandler Handles alerts that need to be stored long-term
     * @param infoAlertHandler Takes care of routine informational messages
     * @param warningAlertHandler Processes warnings that might need attention
     * @param errorAlertHandler Deals with critical error conditions
     * @return A fully set up alert manager ready to handle all types of log alerts
     */
    @Bean
    public AlertManager alertManager(
            PersistentAlertHandler persistentAlertHandler,
            InfoAlertHandler infoAlertHandler,
            WarningAlertHandler warningAlertHandler,
            ErrorAlertHandler errorAlertHandler) {

        AlertManager manager = new AlertManager(persistentAlertHandler);
        manager.setInfoAlertHandler(infoAlertHandler);
        manager.setWarningAlertHandler(warningAlertHandler);
        manager.setErrorAlertHandler(errorAlertHandler);
        return manager;
    }
}