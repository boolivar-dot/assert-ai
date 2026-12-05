package org.bool.assertai;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AiAssertionsLlmIntegrationTest extends LlmIntegration {

    @Test
    void testRelevantResponse() {
        assertAiThat("42")
            .isRelevantResponseTo("The Answer to the Ultimate Question of Life, the Universe, and Everything")
            .isNotRelevantResponseTo("The number of chromosomes humans have")
            ;

        assertAiThat("Java")
            .isRelevantResponseTo("The most popular programming language for the enterprise")
            .isNotRelevantResponseTo("Who lives in a pineapple under the sea?")
            ;

        AiAssert aiAssert = assertAiThat("London is the capital of Great Britain");
        assertThatThrownBy(() -> aiAssert.isRelevantResponseTo("What is love?"))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("is not a relevant response")
            ;
    }

    @Test
    void testSatisfies() {
        assertAiThat("Thanks for inviting me, but I won't be able to join.")
            .satisfies("Does this reply politely decline an invitation?\n\nReply:\n{actual}")
            ;

        AiAssert aiAssert = assertAiThat("Bonjour, comment allez-vous ?");
        assertThatThrownBy(() -> aiAssert.satisfies("Is this text written in English?\n\nText:\n{actual}"))
            .isInstanceOf(AssertionError.class)
            .hasMessageContaining("does not satisfy")
            ;
    }
}
