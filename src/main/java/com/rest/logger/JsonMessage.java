package com.rest.logger;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonMessage {
    private String event;
    private final Map<String, Object> keys;
    private Throwable cause;
    public JsonMessage() {
        this.keys = new LinkedHashMap<>();
    }

    public JsonMessage withEvent(String value) {
        this.event = value;
        return this;
    }

    public String getEvent() {
        return this.event;
    }

    public JsonMessage withKey(String key, Object value) {
        this.keys.put(key, value);
        return this;
    }

    public JsonMessage withMap(String key, Map<String, Object> value) {
        this.keys.put(key, value);
        return this;
    }

    public JsonMessage withList(String key, List<Object> value) {
        this.keys.put(key, value);
        return this;
    }

    public JsonMessage withThrowable(Throwable throwble) {
        this.cause = throwble;
        return this;
    }

    public Throwable getThrowable() {
        return this.cause;
    }

    public Map<String, Object> getKeys() {
        return this.keys;
    }

}