package org.bool.assertai;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

public class PromptTemplateEvaluator {

    private final PromptTemplate template;

    private final AiAssertionEvaluator evaluator;

    public PromptTemplateEvaluator(PromptTemplate template, AiAssertionEvaluator evaluator) {
        this.template = template;
        this.evaluator = evaluator;
    }

    public boolean evaluate(String templateName, Map<String, String> values) {
        return evaluateInline(loadTemplate(templateName), values);
    }

    boolean evaluateInline(String blueprint, Map<String, String> values) {
        return evaluator.evaluate(template.render(blueprint, values));
    }

    private String loadTemplate(String name) {
        try (InputStream input = getClass().getResourceAsStream(name)) {
            if (input == null) {
                throw new IllegalArgumentException("Template not found: " + name);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read prompt template: " + name, e);
        }
    }
}
