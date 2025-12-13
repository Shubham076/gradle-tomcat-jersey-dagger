package com.rest.models.config;

import java.util.HashMap;
import java.util.Map;
import com.rest.enums.LogFormat;
import com.rest.enums.LogLevel;

public class Logging {
    public Logging() {}

    public LogLevel level = LogLevel.ERROR;
    public LogFormat format = LogFormat.PLAIN;
    public String pattern = "%d{yyyy-MM-dd'T'HH:mm:ss.SSS'Z', UTC} [%thread] [%X{pid}] %-5level %logger{36} - %msg%n";
    public Map<String, LogLevel> loggers = new HashMap<>();
}
