package com.rest.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Map;

public final class AppConfigLoader {

    private static final String DEFAULT_RESOURCE = "application.yml";
    // Matches ${VAR} or ${VAR:default}
    private static final Pattern ENV_PATTERN = Pattern.compile("\\$\\{([^:}]+)(?::([^}]+))?}");
    private AppConfigLoader() {}

    public static String substitute(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        Map<String, String> env = System.getenv();
        Matcher matcher = ENV_PATTERN.matcher(input);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String key = matcher.group(1);
            String defaultValue = matcher.group(2);

            String value = env.get(key);

            if (value == null) {
                if (defaultValue != null) {
                    value = defaultValue;
                } else {
                    throw new IllegalStateException(
                            "required environment variable '" + key + "' is not set"
                    );
                }
            }

            // Escape replacement to avoid regex surprises ($, \)
            matcher.appendReplacement(
                    result,
                    Matcher.quoteReplacement(value)
            );
        }

        matcher.appendTail(result);
        return result.toString();
    }

    public static AppConfig load() {
        return load(DEFAULT_RESOURCE);
    }

    public static AppConfig load(String resourceName) {
        try (InputStream in = AppConfigLoader.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (in == null) {
                return new AppConfig();
            }

            String rawYaml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            String substitutedYaml = substitute(rawYaml);
            ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            AppConfig cfg = mapper.readValue(substitutedYaml, AppConfig.class);
            return cfg != null ? cfg : new AppConfig();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load config from " + resourceName, e);
        }
    }
}
