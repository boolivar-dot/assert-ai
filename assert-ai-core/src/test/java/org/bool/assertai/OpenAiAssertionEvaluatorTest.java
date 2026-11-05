package org.bool.assertai;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenAiAssertionEvaluatorTest {

    static {
        System.setProperty("openai.baseUrl", "http://localhost:11434/v1");
        System.setProperty("openai.apiKey", "...");
    }

    private final OpenAiAssertionEvaluator evaluator = new OpenAiAssertionEvaluator();

    @Test
    void testEvaluation() {
        assertThat(evaluator.evaluate("Is it year 2500 now?"))
            .isFalse();
    }
}