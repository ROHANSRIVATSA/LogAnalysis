package com.logs.log_analyzer;

import com.logs.log_analyzer.parser.LogAnalysisResult;
import com.logs.log_analyzer.parser.LogParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Let's put our {@link LogParser} through its paces!
 * This test class contains various unit tests to ensure that our log parsing logic correctly
 * identifies and categorizes log entries from different formats (text, JSON, XML) as INFO, WARNING, or ERROR.
 * We'll also check how it handles empty logs, mixed log levels, case sensitivity, and invalid formats.
 */
class LogParserTest {

    /**
     * This is the instance of the {@link LogParser} we'll be testing.
     * We'll initialize it in the {@link @BeforeEach} method so that each test gets a fresh instance.
     */
    private LogParser logParser;

    /**
     * This setup method, annotated with {@link @BeforeEach}, runs before each test method.
     * It ensures that we have a new {@link LogParser} instance ready for each test case,
     * preventing any state from one test from affecting another.
     */
    @BeforeEach
    public void setUp() {
        logParser = new LogParser();
    }

    /**
     * What happens when we try to parse an empty log file?
     * This test verifies that the parser correctly identifies zero INFO, WARNING, and ERROR messages in an empty text log.
     */
    @Test
    public void testParseTextLog_EmptyLog() throws Exception {
        String logContent = "";
        LogAnalysisResult result = logParser.parseLogContent(logContent, "text");

        assertEquals(0, result.getInfoCount());
        assertEquals(0, result.getWarningCount());
        assertEquals(0, result.getErrorCount());
    }

    /**
     * Let's test a text log that contains one entry for each log level (INFO, WARNING, ERROR).
     * We'll check if the parser correctly counts them and extracts the log messages.
     */
    @Test
    public void testParseTextLog_SingleLogLevel() throws Exception {
        String logContent = "[INFO] This is an info message\n" +
                "[WARNING] This is a warning message\n" +
                "[ERROR] This is an error message";

        LogAnalysisResult result = logParser.parseLogContent(logContent, "text");

        assertEquals(1, result.getInfoCount());
        assertEquals(1, result.getWarningCount());
        assertEquals(1, result.getErrorCount());

        assertTrue(result.getInfoMessages().contains("[INFO] This is an info message"));
        assertTrue(result.getWarningMessages().contains("[WARNING] This is a warning message"));
        assertTrue(result.getErrorMessages().contains("[ERROR] This is an error message"));
    }

    /**
     * This test checks a more realistic scenario where a text log might contain a mix of different log levels,
     * including some that we don't explicitly track (like DEBUG). We want to ensure that the parser correctly
     * counts only the INFO, WARNING, and ERROR levels.
     */
    @Test
    public void testParseTextLog_MixedLogLevels() throws Exception {
        String logContent = "[INFO] Info message 1\n" +
                "[DEBUG] Debug message\n" +
                "[WARNING] Warning message\n" +
                "[ERROR] Error message";

        LogAnalysisResult result = logParser.parseLogContent(logContent, "text");

        assertEquals(1, result.getInfoCount());
        assertEquals(1, result.getWarningCount());
        assertEquals(1, result.getErrorCount());
    }

    /**
     * Log levels might not always be consistently capitalized.
     * This test ensures that our parser is case-insensitive when identifying log levels in a text log.
     */
    @Test
    public void testParseTextLog_CaseInsensitive() throws Exception {
        String logContent = "[info] Info message\n" +
                "[warning] Warning message\n" +
                "[error] Error message";

        LogAnalysisResult result = logParser.parseLogContent(logContent, "text");

        assertEquals(1, result.getInfoCount());
        assertEquals(1, result.getWarningCount());
        assertEquals(1, result.getErrorCount());
    }

    /**
     * Now let's move on to parsing logs in JSON format.
     * This test provides a simple JSON log structure and verifies that the parser correctly extracts the log level and message from each JSON object.
     */
    @Test
    public void testParseJsonLog() throws Exception {
        String logContent = "[{\"level\":\"INFO\",\"message\":\"System started\"}," +
                "{\"level\":\"WARNING\",\"message\":\"Low disk space\"}," +
                "{\"level\":\"ERROR\",\"message\":\"Failed to connect\"}]";

        LogAnalysisResult result = logParser.parseLogContent(logContent, "json");

        assertEquals(1, result.getInfoCount());
        assertEquals(1, result.getWarningCount());
        assertEquals(1, result.getErrorCount());

        assertTrue(result.getInfoMessages().contains("System started"));
        assertTrue(result.getWarningMessages().contains("Low disk space"));
        assertTrue(result.getErrorMessages().contains("Failed to connect"));
    }

    /**
     * Our parser should also be able to handle logs in XML format.
     * This test provides a basic XML log structure and checks if the parser can correctly identify the log level and message from the XML elements.
     */
    @Test
    public void testParseXmlLog() throws Exception {
        String logContent = "<logs>" +
                "<log><level>INFO</level><message>System started</message></log>" +
                "<log><level>WARNING</level><message>Low disk space</message></log>" +
                "<log><level>ERROR</level><message>Failed to connect</message></log>" +
                "</logs>";

        LogAnalysisResult result = logParser.parseLogContent(logContent, "xml");

        assertEquals(1, result.getInfoCount());
        assertEquals(1, result.getWarningCount());
        assertEquals(1, result.getErrorCount());

        assertTrue(result.getInfoMessages().contains("System started"));
        assertTrue(result.getWarningMessages().contains("Low disk space"));
        assertTrue(result.getErrorMessages().contains("Failed to connect"));
    }

    /**
     * Finally, let's see how our parser behaves when it's asked to parse a log in an unsupported format.
     * We expect it to throw an exception, indicating that it doesn't know how to handle the given format.
     */
    @Test
    public void testParseLogContent_InvalidFormat() {
        String logContent = "Some log content";
        assertThrows(Exception.class, () -> {
            logParser.parseLogContent(logContent, "invalid");
        });
    }
}