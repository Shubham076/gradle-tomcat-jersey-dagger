package com.rest.logger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.spi.LoggingEventBuilder;

import java.util.function.Consumer;

public class AppLogger {
    private final Logger logger;

    public AppLogger(Class<?> name) {
        this.logger = LoggerFactory.getLogger(name);
    }

    private void log(LoggingEventBuilder builder, Consumer<Message> consumer) {
        Message msg = new Message();
        consumer.accept(msg);
        builder.setMessage(msg.getEvent());
        builder.setCause(msg.getThrowable());
        msg.getKeys().forEach((String key, Object value) -> builder.addKeyValue(key, value));
        builder.log();
    }

    public void debug(Consumer<Message> message) {
        if (this.logger.isDebugEnabled()) {
            this.log(this.logger.atDebug(), message);
        }
    }

    public void info(Consumer<Message> message) {
        if (this.logger.isInfoEnabled()) {
            this.log(this.logger.atInfo(), message);
        }
    }

    public void warn(Consumer<Message> message) {
        if (this.logger.isWarnEnabled()) {
            this.log(this.logger.atWarn(), message);
        }
    }

    public void error(Consumer<Message> message) {
        if (this.logger.isErrorEnabled()) {
            this.log(this.logger.atError(), message);
        }
    }
}