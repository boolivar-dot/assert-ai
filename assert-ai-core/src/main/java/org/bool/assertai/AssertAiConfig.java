package org.bool.assertai;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.stream.Collectors;

public class AssertAiConfig {

    public static final AssertAiConfig SYSTEM = load();

    private final String model;

    private final String url;

    private final String apiKey;

    public AssertAiConfig(String model, String url, String apiKey) {
        this.model = model;
        this.url = url;
        this.apiKey = apiKey;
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

    static AssertAiConfig load() {
        Properties properties = new Properties();
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader == null) {
            loader = AssertAiConfig.class.getClassLoader();
        }
        try (InputStream input = loader.getResourceAsStream("assert-ai.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            System.err.println("Error loading assert-ai.properties: " + e.getMessage());
        }

        if (properties.containsKey("apiKey")) {
            throw new IllegalArgumentException("[!] Security Alert: apiKey stored in assert-ai.properties!");
        }

        String model = resolve("model", properties, "bespoke-minicheck");
        String url = resolve("url", properties, "http://localhost:11434/v1");
        String apiKey = resolve("apiKey", properties, null);
        if (apiKey == null) {
            List<String> random = Arrays.asList("r", "a", "n", "d", "o", "m");
            Collections.shuffle(random);
            apiKey = random.stream().collect(Collectors.joining());
        }

        return new AssertAiConfig(model, url, apiKey);
    }

    private static String resolve(String key, Properties properties, String fallback) {
        String value = System.getProperties().getProperty("assert-ai." + key);
        if (value == null) {
            value = System.getenv("ASSERT_AI_" + key.toUpperCase(Locale.ROOT));
        }
        return value == null ? properties.getProperty(key, fallback) : value;
    }
}
