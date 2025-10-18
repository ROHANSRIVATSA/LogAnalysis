// src/test/java/com/logs/log_analyzer/JsonLogParserTest.java
package com.logs.log_analyzer;

import com.logs.log_analyzer.parser.JsonLogParser;
import com.logs.log_analyzer.parser.LogAnalysisResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the JSON log parser to ensure it correctly extracts
 * and counts log messages by severity level.
 */
public class JsonLogParserTest {
    // The parser we're testing
    private JsonLogParser parser = new JsonLogParser();

    /**
     * Verifies the parser can correctly identify and count
     * different log levels in a JSON array of log entries.
     */
    @Test
    public void testParseJsonLog() throws Exception {
        // Setup - create test JSON with one INFO and one ERROR message
        String jsonContent = "["
                + "{\"level\":\"INFO\",\"message\":\"System started\"},"
                + "{\"level\":\"ERROR\",\"message\":\"Disk full\"}"
                + "]";

        // Execute - parse the test JSON
        LogAnalysisResult result = parser.parse(jsonContent);

        // Verify - check counts match expected values
        assertEquals(1, result.getInfoCount(), "Should find one INFO message");
        assertEquals(1, result.getErrorCount(), "Should find one ERROR message");
        assertEquals(0, result.getWarningCount(), "Should find no WARNING messages");
    }
}