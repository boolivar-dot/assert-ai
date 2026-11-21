package org.bool.assertai;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ResourceLoader {

    private final Function<String, InputStream> source;

    public ResourceLoader(Class<?> target) {
        this(target::getResourceAsStream);
    }

    public ResourceLoader(Function<String, InputStream> source) {
        this.source = source;
    }

    public String loadResource(String name) {
        try (InputStream input = source.apply(name)) {
            if (input == null) {
                throw new IllegalArgumentException("Resource not found: " + name);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read resource: " + name, e);
        }
    }
}
