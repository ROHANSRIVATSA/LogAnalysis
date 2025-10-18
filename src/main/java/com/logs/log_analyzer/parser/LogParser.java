package com.logs.log_analyzer.parser;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * The brain of log processing - knows how to read logs in different formats
 * and extract the important information. Think of it as a multilingual translator
 * that understands JSON, XML, and plain text logs.
 */
@Component
public class LogParser {
    private static final Logger logger = LoggerFactory.getLogger(LogParser.class);

    // Patterns to identify different log levels in text logs
    private static final Pattern INFO_PATTERN = Pattern.compile(".*\\[INFO\\].*", Pattern.CASE_INSENSITIVE);
    private static final Pattern WARNING_PATTERN = Pattern.compile(".*\\[WARNING\\].*", Pattern.CASE_INSENSITIVE);
    private static final Pattern ERROR_PATTERN = Pattern.compile(".*\\[ERROR\\].*", Pattern.CASE_INSENSITIVE);

    // Our JSON helper that converts strings to Java objects
    private final ObjectMapper jsonMapper = new ObjectMapper();

    /**
     * The main entry point - takes raw log content and figures out how to parse it.
     *
     * @param logContent The raw log data as a string
     * @param format What format the log is in (json, xml, or text)
     * @return Organized analysis results with counts and messages
     * @throws Exception If the log can't be parsed or format is unsupported
     */
    public LogAnalysisResult parseLogContent(String logContent, String format) throws Exception {
        logger.debug("Parsing log content as format: {}", format);

        // Basic sanity checks
        if (logContent == null || format == null) {
            throw new IllegalArgumentException("Log content and format cannot be null");
        }

        // Route to the appropriate parser based on format
        switch (format.toLowerCase()) {
            case "json":
                return parseJsonLog(logContent);
            case "xml":
                return parseXmlLog(logContent);
            case "text":
                return parseTextLog(logContent);
            default:
                throw new IllegalArgumentException("Unsupported format: " + format);
        }
    }

    /**
     * Handles plain text logs (the most basic format).
     * Looks for [INFO], [WARNING], [ERROR] tags in each line.
     */
    private LogAnalysisResult parseTextLog(String logContent) {
        List<String> infoMessages = new ArrayList<>();
        List<String> warningMessages = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        if (logContent != null && !logContent.trim().isEmpty()) {
            String[] lines = logContent.split("\\r?\\n");

            for (String line : lines) {
                if (line.trim().isEmpty()) continue; // Skip empty lines

                // Sort each line into the appropriate severity bucket
                if (ERROR_PATTERN.matcher(line).matches()) {
                    errorMessages.add(line);
                } else if (WARNING_PATTERN.matcher(line).matches()) {
                    warningMessages.add(line);
                } else if (INFO_PATTERN.matcher(line).matches()) {
                    infoMessages.add(line);
                }
            }
        }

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
     * Parses JSON formatted logs - expects an array of log entries
     * with "level" and "message" fields.
     */
    private LogAnalysisResult parseJsonLog(String jsonContent) throws Exception {
        // Convert JSON string to Java objects
        List<Map<String, String>> logEntries = jsonMapper.readValue(
                jsonContent,
                new TypeReference<List<Map<String, String>>>() {}
        );

        List<String> infoMessages = new ArrayList<>();
        List<String> warningMessages = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        // Process each log entry in the JSON array
        for (Map<String, String> entry : logEntries) {
            String level = entry.getOrDefault("level", "").toUpperCase();
            String message = entry.getOrDefault("message", "");

            // Categorize based on log level
            switch (level) {
                case "ERROR":
                    errorMessages.add(message);
                    break;
                case "WARNING":
                    warningMessages.add(message);
                    break;
                case "INFO":
                    infoMessages.add(message);
                    break;
            }
        }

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
     * Parses XML logs - expects <log> entries containing
     * <level> and <message> elements.
     * Includes security protections against XXE attacks.
     */
    private LogAnalysisResult parseXmlLog(String xmlContent) throws Exception {
        List<String> infoMessages = new ArrayList<>();
        List<String> warningMessages = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        // Set up secure XML parser (protects against malicious documents)
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);

        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new ByteArrayInputStream(xmlContent.getBytes()));


        NodeList logEntries = document.getElementsByTagName("log");
        for (int i = 0; i < logEntries.getLength(); i++) {
            Element logEntry = (Element) logEntries.item(i);
            String level = logEntry.getElementsByTagName("level").item(0).getTextContent().toUpperCase();
            String message = logEntry.getElementsByTagName("message").item(0).getTextContent();

            // Sort into appropriate lists
            switch (level) {
                case "ERROR":
                    errorMessages.add(message);
                    break;
                case "WARNING":
                    warningMessages.add(message);
                    break;
                case "INFO":
                    infoMessages.add(message);
                    break;
            }
        }

        return new LogAnalysisResult(
                infoMessages.size(),
                warningMessages.size(),
                errorMessages.size(),
                infoMessages,
                warningMessages,
                errorMessages
        );
    }
}