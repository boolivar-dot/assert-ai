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
    void testQuestionEvaluation() {
        assertThat(evaluator.evaluate("Is it the year 2500 now?"))
            .describedAs("Today is not the year 2500. Right?")
            .isFalse();
        assertThat(evaluator.evaluate("Is 300 greater than 50?"))
            .describedAs("300 > 50")
            .isTrue();
        assertThat(evaluator.evaluate("Is Egypt in Africa?"))
            .describedAs("Egypt is in Africa")
            .isTrue();
        assertThat(evaluator.evaluate("Did Newton invent a light bulb?"))
            .describedAs("Edison is known for inventing the light bulb")
            .isFalse();
    }
}