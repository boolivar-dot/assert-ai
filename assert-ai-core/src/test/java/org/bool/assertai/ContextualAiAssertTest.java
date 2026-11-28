package org.bool.assertai;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.*;

class ContextualAiAssertTest {

    private final Map<String, String> values = new HashMap<>(Map.of("actual", "test-value", "context", "A"));

    private final PromptTemplateEvaluator evaluator = mock(PromptTemplateEvaluator.class);

    private final ContextualAiAssert assertion = new ContextualAiAssert("test-value", List.of("A"), evaluator);

    @Test
    void testRelevant() {
        given(evaluator.evaluate("relevant-to.prompt", values))
            .willReturn(true);
        assertion
            .isRelevant();
        assertThatThrownBy(() -> assertion.withContext("X").isRelevant())
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void testNotRelevant() {
        assertion
            .isNotRelevant();
        then(evaluator).should()
            .evaluate("relevant-to.prompt", values);

        given(evaluator.evaluate("relevant-to.prompt", values))
            .willReturn(true);
        assertThatThrownBy(assertion::isNotRelevant)
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void testRelevantResponseTo() {
        values.put("query", "Q?");
        given(evaluator.evaluate("contextual-relevant-response-to.prompt", values))
            .willReturn(true);
        assertion
            .isRelevantResponseTo("Q?");
        assertThatThrownBy(() -> assertion.isRelevantResponseTo("X?"))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void testNotRelevantResponseTo() {
        values.put("query", "Q?");
        given(evaluator.evaluate("contextual-relevant-response-to.prompt", values))
            .willReturn(true);
        assertion
            .isNotRelevantResponseTo("X?");
        assertThatThrownBy(() -> assertion.isNotRelevantResponseTo("Q?"))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void testSupportedByContext() {
        given(evaluator.evaluate("supported-by.prompt", values))
            .willReturn(true);
        assertion
            .isSupportedByContext();
        assertThatThrownBy(() -> assertion.withContext("X").isSupportedByContext())
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void testAnswers() {
        values.put("query", "Q?");
        given(evaluator.evaluate("contextual-answers.prompt", values))
            .willReturn(true);
        assertion
            .answers("Q?");
        assertThatThrownBy(() -> assertion.answers("X?"))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    void testSatisfies() {
        given(evaluator.evaluateInline("Is valid?", values))
            .willReturn(true);
        assertion
            .satisfies("Is valid?");
        assertThatThrownBy(() -> assertion.satisfies("Is empty?"))
            .isInstanceOf(AssertionError.class);
    }

    @Test
    @SuppressWarnings("PMD.UnitTestShouldIncludeAssert")
    void testWithContext() {
        given(evaluator.evaluateInline("Is valid?", Map.of("actual", "test-value", "context", "A\nB\nC\nD\nE\nF")))
            .willReturn(true);
        assertion
            .withContext("B")
            .withContext("C", "D")
            .withContext(List.of("E", "F"))
            .satisfies("Is valid?");
    }
}
