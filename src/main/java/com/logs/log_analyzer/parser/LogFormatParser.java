package com.logs.log_analyzer.parser;

/**
 * The blueprint for all log parsers in our system.
 * Any parser that knows how to read a specific log format should follow these rules.
 */
public interface LogFormatParser {
    /**
     * Takes raw log content and turns it into structured data we can analyze.
     *
     * @param content The raw log text to be parsed
     * @return Organized log information with counts and messages by severity
     * @throws Exception If the log format is unexpected or content can't be parsed
     */
    LogAnalysisResult parse(String content) throws Exception;

    /**
     * Checks if this parser understands a given log format.
     * Like asking "Do you speak this log's language?"
     *
     * @param format The log format name (like "json" or "nginx")
     * @return True if this parser can handle this format, false otherwise
     */
    boolean supports(String format);
}