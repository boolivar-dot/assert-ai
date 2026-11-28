package org.bool.assertai;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.*;

class AiAssertTest {

    private final PromptTemplateEvaluator evaluator = mock(PromptTemplateEvaluator.class);

    private final AiAssert assertion = new AiAssert("test-value", evaluator);

    @Test
    void testRelevantTo() {
        given(evaluator.evaluate("relevant-to.prompt", Map.of("actual", "test-value", "context", "A\nB\nC")))
            .willReturn(true);
        assertion
            .isRelevantTo("A\nB\nC")
            .isRelevantTo("A", "B", "C")
            .isRelevantTo(List.of("A", "B", "C"))
            ;
        assertThatThrownBy(() -> assertion.isRelevantTo("X"))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void testNotRelevantTo() {
        assertion
            .isNotRelevantTo("A\nB\nC")
            .isNotRelevantTo("A", "B", "C")
            .isNotRelevantTo(List.of("A", "B", "C"))
            ;
        then(evaluator).should(times(3))
            .evaluate("relevant-to.prompt", Map.of("actual", "test-value", "context", "A\nB\nC"));
    }

    @Test
    void testRelevantResponseTo() {
        given(evaluator.evaluate("relevant-response-to.prompt", Map.of("actual", "test-value", "query", "Q?")))
            .willReturn(true);
        assertion
            .isRelevantResponseTo("Q?");
        assertThatThrownBy(() -> assertion.isRelevantResponseTo("X?"))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void testNotRelevantResponseTo() {
        given(evaluator.evaluate("relevant-response-to.prompt", Map.of("actual", "test-value", "query", "Q?")))
            .willReturn(true);
        assertion
            .isNotRelevantResponseTo("X?");
        then(evaluator).should()
            .evaluate("relevant-response-to.prompt", Map.of("actual", "test-value", "query", "X?"));
        assertThatThrownBy(() -> assertion.isNotRelevantResponseTo("Q?"))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void testSupportedBy() {
        given(evaluator.evaluate("supported-by.prompt", Map.of("actual", "test-value", "context", "A\nB\nC")))
            .willReturn(true);
        assertion
            .isSupportedBy("A\nB\nC")
            .isSupportedBy("A", "B", "C")
            .isSupportedBy(List.of("A", "B", "C"))
        ;
        assertThatThrownBy(() -> assertion.isSupportedBy("X"))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void testSemanticallyEquivalentTo() {
        given(evaluator.evaluate("semantically-equivalent-to.prompt", Map.of("actual", "test-value", "expected", "test value")))
            .willReturn(true);
        assertion
            .isSemanticallyEquivalentTo("test value");
        assertThatThrownBy(() -> assertion.isSemanticallyEquivalentTo("X"))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void testSatisfies() {
        given(evaluator.evaluateInline("Is valid?", Map.of("actual", "test-value")))
            .willReturn(true);
        assertion
            .satisfies("Is valid?");
        assertThatThrownBy(() -> assertion.satisfies("Is empty?"))
            .isInstanceOf(AssertionError.class);
    }
}
