// src/main/java/com/logs/log_analyzer/parser/XmlLogParser.java
package com.logs.log_analyzer.parser;

import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Specialized parser that understands XML formatted logs.
 * Extracts log entries from XML tags and organizes them by severity level.
 */
@Component
public class XmlLogParser implements LogFormatParser {

    /**
     * Takes XML log content and extracts all the log entries,
     * sorting them into info, warnings, and errors.
     *
     * @param content The XML string containing log data
     * @return Analysis results with categorized log messages
     * @throws Exception If the XML is malformed or can't be parsed
     */
    @Override
    public LogAnalysisResult parse(String content) throws Exception {
        // Set up XML parser
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        // Parse the XML string into a document structure
        Document doc = builder.parse(new InputSource(new StringReader(content)));

        // Buckets to store different types of log messages
        List<String> infoMessages = new ArrayList<>();
        List<String> warningMessages = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        // Find all <log> entries in the XML
        NodeList logs = doc.getElementsByTagName("log");
        for (int i = 0; i < logs.getLength(); i++) {
            Element log = (Element) logs.item(i);
            String level = log.getAttribute("level").toUpperCase();
            String message = log.getTextContent();

            // Sort messages by their severity level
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

        // Package up all the results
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
     * Indicates whether this parser can handle a given log format.
     *
     * @param format The log format to check (case insensitive)
     * @return True only for "xml" format
     */
    @Override
    public boolean supports(String format) {
        return "xml".equalsIgnoreCase(format);
    }
}