package org.bool.assertai;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class AiAssert {

    private final String actual;

    private final AiAssertionEvaluator evaluator;

    AiAssert(String actual, AiAssertionEvaluator evaluator) {
        this.actual = actual;
        this.evaluator = evaluator;
    }

    public ContextualAiAssert withContext(String context) {
        return withContext(Collections.singletonList(context));
    }

    public ContextualAiAssert withContext(String context1, String... context) {
        return withContext(toList(context1, context));
    }

    public ContextualAiAssert withContext(List<String> context) {
        return new ContextualAiAssert(actual, context, evaluator);
    }

    public AiAssert isSemanticallyEquivalentTo(String expected) {
        if (!actualIsSemanticallyEquivalentTo(expected)) {
            throw new AssertionError("'" + actual + "' is not semantically equivalent to '" + expected + "'");
        }
        return this;
    }

    public AiAssert isSupportedBy(String context1, String... context) {
        return isSupportedBy(toList(context1, context));
    }

    public AiAssert isSupportedBy(Collection<String> context) {
        return isSupportedBy(String.join("\n", context));
    }

    public AiAssert isSupportedBy(String context) {
        if (!actualIsSupportedBy(context)) {
            throw new AssertionError("'" + actual + "' is not supported by context '" + context + "'");
        }
        return this;
    }

    public AiAssert isRelevantResponseTo(String query) {
        if (!actualIsRelevantResponseTo(query)) {
            throw new AssertionError("'" + actual + "' is not a relevant response to '" + query + "'");
        }
        return this;
    }

    public AiAssert isNotRelevantResponseTo(String query) {
        if (actualIsRelevantResponseTo(query)) {
            throw new AssertionError("'" + actual + "' should be irrelevant response to '" + query + "'");
        }
        return this;
    }

    public AiAssert isRelevantTo(String context1, String... context) {
        return isRelevantTo(toList(context1, context));
    }

    public AiAssert isRelevantTo(Collection<String> context) {
        return isRelevantTo(String.join("\n", context));
    }

    public AiAssert isRelevantTo(String context) {
        if (!actualIsRelevantTo(context)) {
            throw new AssertionError("'" + actual + "' is not relevant to '" + context + "'");
        }
        return this;
    }

    public AiAssert isNotRelevantTo(String context1, String... context) {
        return isNotRelevantTo(toList(context1, context));
    }

    public AiAssert isNotRelevantTo(Collection<String> context) {
        return isNotRelevantTo(String.join("\n", context));
    }

    public AiAssert isNotRelevantTo(String context) {
        if (actualIsRelevantTo(context)) {
            throw new AssertionError("'" + actual + "' should be irrelevant to '" + context + "'");
        }
        return this;
    }

    private boolean actualIsSemanticallyEquivalentTo(String expected) {
        return evaluator.evaluate("'" + actual + "' is semantically equivalent to '" + expected + "'");
    }

    private boolean actualIsSupportedBy(String context) {
        return evaluator.evaluate("Every factual claim in '" + actual + "' is supported by this context: '" + context + "'");
    }

    private boolean actualIsRelevantResponseTo(String query) {
        return evaluator.evaluate("'" + actual + "' is a relevant response to: '" + query + "'");
    }

    private boolean actualIsRelevantTo(String context) {
        return evaluator.evaluate("'" + actual + "' statement is relevant to: '" + context + "'");
    }

    static List<String> toList(String context1, String... context) {
        return Stream.concat(Stream.of(context1), Stream.of(context))
            .collect(Collectors.toList());
    }
}
