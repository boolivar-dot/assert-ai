package org.bool.assertai;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

public class AssertAiConfig {

    public static final AssertAiConfig SYSTEM = load();

    private final String model;

    private final String url;

    private final String apiKey;

    private final String systemPrompt;

    AssertAiConfig(Builder builder) {
        this.model = builder.model;
        this.url = builder.url;
        this.apiKey = builder.apiKey;
        this.systemPrompt = builder.systemPrompt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Builder configure() {
        return builder().model(model).url(url).apiKey(apiKey).systemPrompt(systemPrompt);
    }

    public String getModel() {
        return model;
    }

    public String getUrl() {
        return url;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    static AssertAiConfig load() {
        Properties properties = new Properties();
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader == null) {
            loader = AssertAiConfig.class.getClassLoader(); // NOPMD UseContextClassLoader - classloader fallback
        }
        try (InputStream input = loader.getResourceAsStream("assert-ai.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Error loading assert-ai.properties", e);
        }

        if (!properties.getProperty("apiKey", "").isEmpty()) {
            throw new IllegalArgumentException("[!] Security Alert: apiKey stored in assert-ai.properties!");
        }

        String model = resolve("model", properties);
        String url = resolve("url", properties);
        String apiKey = resolve("apiKey", properties);
        if (apiKey == null) {
            List<String> letters = Arrays.asList("p", "a", "s", "s", "w", "o", "r", "d");
            Collections.shuffle(letters);
            apiKey = String.join("", letters);
        }
        String systemPrompt = resolve("systemPrompt", properties);

        return builder().model(model).url(url).apiKey(apiKey).systemPrompt(systemPrompt).build();
    }

    private static String resolve(String key, Properties properties) {
        String value = System.getProperties().getProperty("assert-ai." + key);
        if (value == null) {
            value = System.getenv("ASSERT_AI_" + key.toUpperCase(Locale.ROOT));
        }
        return value == null ? properties.getProperty(key) : value;
    }

    @SuppressWarnings("PMD.AvoidFieldNameMatchingMethodName")
    public static class Builder {

        private String model;

        private String url;

        private String apiKey;

        private String systemPrompt;

        Builder() {
        }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder url(String url) {
            this.url = url;
            return this;
        }

        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        public Builder systemPrompt(String systemPrompt) {
            this.systemPrompt = systemPrompt;
            return this;
        }

        public AssertAiConfig build() {
            return new AssertAiConfig(this);
        }
    }
}
