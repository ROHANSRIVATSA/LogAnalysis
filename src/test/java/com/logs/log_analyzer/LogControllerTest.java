package com.logs.log_analyzer;

import com.logs.log_analyzer.controller.LogController;
import com.logs.log_analyzer.parser.LogParser;
import com.logs.log_analyzer.parser.LogAnalysisResult;
import com.logs.log_analyzer.services.AlertManager;
import com.logs.log_analyzer.services.StatsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Let's dive into testing the brain of our log analysis system - the {@link LogController}!
 * This class contains all the unit tests that make sure our controller is behaving exactly as we expect.
 * We're checking everything from successful log uploads to gracefully handling empty files and unexpected errors.
 */
@ExtendWith(MockitoExtension.class)
public class LogControllerTest {

    /**
     * We're bringing in the {@link LogController} to the testing arena.
     * {@link InjectMocks} helps us automatically inject the mock dependencies into this controller instance.
     */
    @InjectMocks
    private LogController logController;

    /**
     * This is our trusty mock for the {@link LogParser}. Instead of the real parser,
     * we'll use this controlled double to simulate its behavior and isolate our controller's logic.
     */
    @Mock
    private LogParser logParser;

    /**
     * Similarly, we're mocking the {@link AlertManager}. We want to ensure our controller correctly
     * tells the alert manager to do its job without actually triggering any real alerts during testing.
     */
    @Mock
    private AlertManager alertManager;

    /**
     * And here's the mock for our {@link StatsService}. We'll use this to verify that the controller
     * correctly interacts with the statistics service to update and retrieve dashboard data.
     */
    @Mock
    private StatsService statsService;

    /**
     * These are some handy {@link MockMultipartFile} instances we'll use across our tests.
     * Having them set up here in {@link BeforeEach} means they'll be fresh and ready before each test runs.
     */
    private MockMultipartFile emptyFile;
    private MockMultipartFile validFile;

    /**
     * This setup method, annotated with {@link BeforeEach}, runs before each individual test method.
     * It's where we initialize the common test fixtures, like our empty and valid mock log files.
     */
    @BeforeEach
    public void setUp() {
        emptyFile = new MockMultipartFile("file", new byte[0]); // A file with no content.
        validFile = new MockMultipartFile("file", "testlog.txt", "text/plain", "[INFO] Test log".getBytes()); // A file with some simple log content.
    }

    /**
     * Let's see what happens when someone tries to upload a log file that's completely empty.
     * We expect our controller to recognize this and respond with a "Bad Request" status and a helpful message.
     */
    @Test
    public void testUploadLog_FileIsEmpty() {
        ResponseEntity<?> response = logController.uploadLog(emptyFile, "text");
        assertEquals("No file uploaded.", response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    /**
     * What if the file is uploaded, but it doesn't contain any actual log entries?
     * This test ensures that our controller handles this scenario gracefully as well, informing the user.
     */
    @Test
    public void testUploadLog_EmptyContent() {
        MockMultipartFile file = new MockMultipartFile("file", "empty.txt", "text/plain", "".getBytes());
        ResponseEntity<?> response = logController.uploadLog(file, "text");
        assertEquals("Uploaded log file is empty.", response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    /**
     * This is the happy path! We're testing a successful log file upload.
     * We'll mock the {@link LogParser} to return a successful analysis result and then verify that:
     * 1. The controller returns an "OK" status.
     * 2. The analysis result is included in the response.
     * 3. Both the {@link AlertManager} and {@link StatsService} were called to process the results.
     */
    @Test
    public void testUploadLog_Success() throws Exception {
        LogAnalysisResult mockResult = new LogAnalysisResult(1, 0, 0,
                List.of("[INFO] Test log"), List.of(), List.of());

        // We're telling our mock parser that when it receives any string content and "text" format,
        // it should return our `mockResult`.
        when(logParser.parseLogContent(anyString(), anyString())).thenReturn(mockResult);
        ResponseEntity<?> response = logController.uploadLog(validFile, "text");

        //response is as we expect: an "OK" status.
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResult, response.getBody());
        verify(alertManager).processAlerts(mockResult);
        verify(statsService).updateStatistics(mockResult);
    }

    /**
     * Our system should also be able to handle log files in JSON format.
     * This test uploads a JSON log file and verifies that the controller correctly tells the parser to handle it as JSON.
     */
    @Test
    public void testUploadLog_JsonFormat() throws Exception {
        MockMultipartFile jsonFile = new MockMultipartFile("file", "test.json", "application/json",
                "[{\"level\":\"INFO\",\"message\":\"Test log\"}]".getBytes());

        LogAnalysisResult mockResult = new LogAnalysisResult(1, 0, 0,
                List.of("Test log"), List.of(), List.of());

        // We expect the parser to be called with the "json" format.
        when(logParser.parseLogContent(anyString(), eq("json"))).thenReturn(mockResult);
        ResponseEntity<?> response = logController.uploadLog(jsonFile, "json");

        // We expect a successful response.
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(logParser).parseLogContent(anyString(), eq("json"));
    }

    /**
     * What happens if the log parser encounters an issue while trying to process the log file (e.g., a read error)?
     * This test simulates an {@link IOException} being thrown by the parser and checks that our controller handles it by returning an "Internal Server Error" and an informative message.
     */
    @Test
    public void testUploadLog_IOException() throws Exception {
        // We're telling our mock parser to throw an IOException when its `parseLogContent` method is called.
        when(logParser.parseLogContent(anyString(), anyString()))
                .thenThrow(new IOException("Test error"));

        ResponseEntity<?> response = logController.uploadLog(validFile, "text");

        // We expect an "Internal Server Error" status.
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("Test error"));
    }

    /**
     * Time to test fetching the dashboard statistics.
     * We'll mock the {@link StatsService} to return some sample statistics and verify that the controller returns them correctly with an "OK" status.
     */
    @Test
    public void testGetDashboardStats() {
        StatsService.DashboardStats mockStats = new StatsService.DashboardStats(5, 2, 1, 2);
        // We tell our mock stats service to return these stats when its `getStatistics` method is called.
        when(statsService.getStatistics()).thenReturn(mockStats);

        // Now we call the controller method to get the dashboard stats.
        ResponseEntity<StatsService.DashboardStats> response = logController.getDashboardStats();

        // We expect an "OK" status.
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockStats, response.getBody());
        assertEquals(5, response.getBody().getTotalAnalyses());
    }

    /**
     * What if the user provides an unsupported log format?
     * This test simulates the {@link LogParser} throwing an {@link IllegalArgumentException} for an invalid format and ensures that the controller handles this by returning an "Internal Server Error" with an appropriate message.
     */
    @Test
    public void testUploadLog_InvalidFormat() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", "content".getBytes());

        when(logParser.parseLogContent(anyString(), eq("invalid")))
                .thenThrow(new IllegalArgumentException("Unsupported format"));

        ResponseEntity<?> response = logController.uploadLog(file, "invalid");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("Unsupported format"));
    }
}