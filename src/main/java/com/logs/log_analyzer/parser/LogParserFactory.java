package com.logs.log_analyzer.parser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * The matchmaker for log formats and their parsers.
 * When you have a log file, this finds the right "translator"
 * that can make sense of its particular format.
 */
@Component
public class LogParserFactory {
    private final List<LogFormatParser> parsers;

    /**
     * Creates the factory with all the parsers we know about.
     * Spring automatically gives us every available LogFormatParser.
     *
     * @param parsers The complete collection of format parsers
     */
    @Autowired
    public LogParserFactory(List<LogFormatParser> parsers) {
        this.parsers = parsers;
    }

    /**
     * Finds the right parser for a given log format.
     *
     * @param format The log format we need to parse (like "json" or "xml")
     * @return The parser that understands this format
     * @throws IllegalArgumentException if no parser supports this format
     */
    public LogFormatParser getParser(String format) {
        return parsers.stream()
                .filter(p -> p.supports(format))
                .findFirst()                     // Take the first compatible one
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported log format: " + format +
                                ". We only support: " + parsers.stream()
                                .map(p -> p.getClass().getSimpleName())
                                .toList()
                ));
    }
}