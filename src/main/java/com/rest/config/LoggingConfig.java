package com.rest.config;

import ch.qos.logback.classic.*;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.ConsoleAppender;
import com.rest.models.config.Logging;
import net.logstash.logback.encoder.LogstashEncoder;
import net.logstash.logback.fieldnames.LogstashFieldNames;
import org.slf4j.LoggerFactory;
import com.rest.enums.LogLevel;

public final class LoggingConfig {

    private static final String DEFAULT_PATTERN = "%d{yyyy-MM-dd'T'HH:mm:ss.SSS'Z', UTC} [%thread] [%X{pid}] %-5level %logger{36} - %msg %kvp %n";
    private LoggingConfig() {}

    private static LogstashFieldNames createLogstashFieldNames() {
        LogstashFieldNames fieldNames = new LogstashFieldNames();
        fieldNames.setTimestamp("ts");
        fieldNames.setVersion(null);               // Remove it
        fieldNames.setMessage("message");
        fieldNames.setLogger("logger");
        fieldNames.setThread("thread");
        fieldNames.setLevel("level");
        fieldNames.setLevelValue(null);            // Remove numeric level
        fieldNames.setStackTrace("stack_trace");
        return fieldNames;
    }

    public static void configure(Logging cfg) {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();

        // Reset existing configuration
        context.reset();

        // Create console appender
        ConsoleAppender<ILoggingEvent> appender = new ConsoleAppender<>();
        appender.setContext(context);

        // Choose encoder
        switch (cfg.format) {
            case JSON -> {
                LogstashEncoder encoder = new LogstashEncoder();
                encoder.setContext(context);
                encoder.setFieldNames(createLogstashFieldNames());
                encoder.setTimestampPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
                encoder.setTimeZone("UTC");
                encoder.start();
                appender.setEncoder(encoder);
            }
            case PLAIN -> {
                PatternLayoutEncoder encoder = new PatternLayoutEncoder();
                encoder.setPattern((cfg.pattern.isBlank()) ? DEFAULT_PATTERN : cfg.pattern);
                encoder.setContext(context);
                encoder.start();
                appender.setEncoder(encoder);
            }
        }

        appender.start();

        // Root logger
        Logger root = context.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(toLogbackLevel(cfg.level));
        root.addAppender(appender);

        // Package-specific loggers
        cfg.loggers.forEach((loggerName, level) -> {
           Logger logger = context.getLogger(loggerName);
            logger.setLevel(toLogbackLevel(level));
        });
    }

    private static Level toLogbackLevel(LogLevel level) {
        return switch (level) {
            case DEBUG -> Level.DEBUG;
            case INFO  -> Level.INFO;
            case WARN  -> Level.WARN;
            case ERROR -> Level.ERROR;
        };
    }
}
