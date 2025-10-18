package com.logs.log_analyzer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The main entry point for the Log Analyzer application.
 * This class starts the Spring Boot application by running the SpringApplication with the main application class.
 * It is responsible for initializing the application context and starting the embedded server.
 */
@SpringBootApplication
public class LogAnalyzerApplication {

	/**
	 * The main method that launches the Spring Boot application.
	 * It calls the run method of SpringApplication to start the application.
	 *
	 * @param args Command-line arguments passed to the application.
	 */
	public static void main(String[] args) {
		SpringApplication.run(LogAnalyzerApplication.class, args);
	}
}