package org.bool.assertai;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.bool.assertai.AiAssertions.withConfig;

class AiAssertionsTest extends LlmIntegration {

    @Test
    void test42Assertions() {
        withConfig(TEST_CONFIG)
            .assertAiThat("42")
            .isRelevantResponseTo("The Answer to the Ultimate Question of Life, the Universe, and Everything")
            .isRelevantResponseTo("6*7")
            .isNotRelevantResponseTo("The number of chromosomes humans have")
            ;
    }

    @Test
    void testJavaAssertions() {
        withConfig(TEST_CONFIG)
            .assertAiThat("Java")
            .isNotRelevantResponseTo("Who lives in a pineapple under the sea?")
            .isRelevantResponseTo("The most popular programming language for the enterprise")
            .isRelevantResponseTo("World's most populous island")
            ;
    }

    @Test
    void testSatisfies() {
        withConfig(TEST_CONFIG)
            .assertAiThat("Thanks for inviting me, but I won't be able to join.")
            .satisfies("Does this reply politely decline an invitation?\n\nReply:\n{actual}");
    }

    @Test
    void testSatisfiesFailure() {
        assertThatThrownBy(() -> withConfig(TEST_CONFIG)
            .assertAiThat("Bonjour, comment allez-vous ?")
            .satisfies("Is this text written in English?\n\nText:\n{actual}"))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("does not satisfy");
    }
}
