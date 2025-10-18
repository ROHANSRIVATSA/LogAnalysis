package com.logs.log_analyzer.controller;

import com.logs.log_analyzer.parser.LogParser;
import com.logs.log_analyzer.parser.LogAnalysisResult;
import com.logs.log_analyzer.services.AlertManager;
import com.logs.log_analyzer.services.StatsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.charset.StandardCharsets;

/**
 * Handles everything related to log files - uploading them, analyzing them,
 * and getting statistics. This is the main entry point for log processing.
 */
@RestController
@RequestMapping("/api/logs")
@CrossOrigin(origins = "http://localhost:8081")
public class LogController {
    private static final Logger logger = LoggerFactory.getLogger(LogController.class);

    @Autowired private LogParser logParser;       // Takes raw logs and extracts meaningful data
    @Autowired private StatsService statsService; // Keeps track of all the numbers and metrics
    @Autowired private AlertManager alertManager; // Handles important notifications from logs

    /**
     * Uploads and processes a log file from the user.
     *
     * @param file The log file being uploaded
     * @param format The log format (like "nginx" or "syslog") so we know how to read it
     * @return Either the analysis results or an error message if something went wrong
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadLog(
            @RequestParam("file") MultipartFile file,
            @RequestParam("format") String format) {

        logger.info("File upload received: {} with format {}",
                file.getOriginalFilename(), format);

        // Catch the case where someone clicked upload without selecting a file
        if (file.isEmpty() && (file.getOriginalFilename() == null || file.getOriginalFilename().isEmpty())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("No file uploaded.");
        }

        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);

            // Don't waste time processing empty files
            if (content.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Uploaded log file is empty.");
            }

            // The real work happens here:
            LogAnalysisResult result = logParser.parseLogContent(content, format);
            statsService.updateStatistics(result);  // Update our numbers
            alertManager.processAlerts(result);    // Check for anything urgent

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error processing file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing file: " + e.getMessage());
        }
    }

    /**
     * Gets the current statistics showing the big picture of all processed logs.
     *
     * @return All the accumulated stats like total logs, error counts, etc.
     */
    @GetMapping("/stats")
    public ResponseEntity<StatsService.DashboardStats> getDashboardStats() {
        logger.info("Fetching dashboard statistics");
        return ResponseEntity.ok(statsService.getStatistics());
    }
}