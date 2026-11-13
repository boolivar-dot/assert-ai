package org.bool.assertai;

import org.junit.jupiter.api.Test;

import static org.bool.assertai.AiAssertions.assertAiThat;

class AiAssertionsTest extends OllamaContainerTest {

    static {
        System.setProperty("openai.baseUrl", "http://localhost:11434/v1");
        System.setProperty("openai.apiKey", "...");
    }

    @Test
    void test42Assertions() {
        assertAiThat("42")
            .isRelevantResponseTo("The Answer to the Ultimate Question of Life, the Universe, and Everything")
            .isRelevantResponseTo("6*7")
            .isNotRelevantResponseTo("The number of chromosomes humans have")
            ;
    }

    @Test
    void testJavaAssertions() {
        assertAiThat("Java")
            .isNotRelevantResponseTo("Who lives in a pineapple under the sea?")
            .isRelevantResponseTo("The most popular programming language for the enterprise")
            .isRelevantResponseTo("World's most populous island")
            ;
    }
}