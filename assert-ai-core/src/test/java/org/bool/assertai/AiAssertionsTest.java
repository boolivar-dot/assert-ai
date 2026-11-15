package org.bool.assertai;

import org.junit.jupiter.api.Test;

import static org.bool.assertai.AiAssertions.withConfig;

class AiAssertionsTest implements OllamaContainerTest {

    @Test
    void test42Assertions() {
        withConfig(TESTCONTAINERS_CONFIG)
            .assertAiThat("42")
            .isRelevantResponseTo("The Answer to the Ultimate Question of Life, the Universe, and Everything")
            .isRelevantResponseTo("6*7")
            .isNotRelevantResponseTo("The number of chromosomes humans have")
            ;
    }

    @Test
    void testJavaAssertions() {
        withConfig(TESTCONTAINERS_CONFIG)
            .assertAiThat("Java")
            .isNotRelevantResponseTo("Who lives in a pineapple under the sea?")
            .isRelevantResponseTo("The most popular programming language for the enterprise")
            .isRelevantResponseTo("World's most populous island")
            ;
    }
}
