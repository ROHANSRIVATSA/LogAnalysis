package com.logs.log_analyzer.parser;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Specialized parser that handles log files in JSON format.
 * Takes messy JSON logs and turns them into structured data we can analyze.
 */
@Component
public class JsonLogParser implements LogFormatParser {
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Takes raw JSON log content and extracts all the important information.
     *
     * @param content The JSON string from the log file
     * @return Analysis results with counts and messages organized by severity
     * @throws Exception If the JSON is malformed or can't be parsed
     */
    @Override
    public LogAnalysisResult parse(String content) throws Exception {
        JsonNode rootNode = mapper.readTree(content);
        List<String> infoMessages = new ArrayList<>();
        List<String> warningMessages = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        // JSON logs can be arrays of log entries - we handle that case
        if (rootNode.isArray()) {
            for (JsonNode node : rootNode) {
                // Extract the log level (default to empty string if missing)
                String level = node.path("level").asText("").toUpperCase();
                String message = node.toString();

                // Sort messages into different buckets based on severity
                switch (level) {
                    case "INFO":
                        infoMessages.add(message);
                        break;
                    case "WARNING":
                        warningMessages.add(message);
                        break;
                    case "ERROR":
                        errorMessages.add(message);
                        break;
                }
            }
        }

        // Package everything up neatly for the rest of the system
        return new LogAnalysisResult(
                infoMessages.size(),
                warningMessages.size(),
                errorMessages.size(),
                infoMessages,
                warningMessages,
                errorMessages
        );
    }

    /**
     * Tells the system whether this parser can handle a given log format.
     *
     * @param format The log format name (like "json" or "syslog")
     * @return True if this is the JSON parser they're looking for
     */
    @Override
    public boolean supports(String format) {
        // We only handle JSON format - case insensitive check
        return "json".equalsIgnoreCase(format);
    }
}