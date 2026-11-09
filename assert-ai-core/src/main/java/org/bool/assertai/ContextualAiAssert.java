package org.bool.assertai;

import java.util.List;

public class ContextualAiAssert {

    private final String actual;

    private final List<String> context;

    private final AiAssertionEvaluator evaluator;

    public ContextualAiAssert(String actual, List<String> context, AiAssertionEvaluator evaluator) {
        this.actual = actual;
        this.evaluator = evaluator;
        this.context = context;
    }

    public ContextualAiAssert isRelevant() {
        if (!actualIsRelevant()) {
            throw new AssertionError("'" + actual + "' is not relevant to '" + String.join("\n", context) + "'");
        }
        return this;
    }

    public ContextualAiAssert isNotRelevant() {
        if (actualIsRelevant()) {
            throw new AssertionError("'" + actual + "' should be irrelevant to '" + String.join("\n", context) + "'");
        }
        return this;
    }

    public ContextualAiAssert isRelevantResponseTo(String query) {
        if (!actualIsRelevantResponseTo(query)) {
            throw new AssertionError("'" + actual + "' is not a relevant response to '" + query + "'");
        }
        return this;
    }

    public ContextualAiAssert isNotRelevantResponseTo(String query) {
        if (actualIsRelevantResponseTo(query)) {
            throw new AssertionError("'" + actual + "' should be irrelevant response to '" + query + "'");
        }
        return this;
    }

    private boolean actualIsRelevant() {
        return evaluator.evaluate("'" + actual + "' statement is relevant to: '" + String.join("\n", context) + "'");
    }

    private boolean actualIsRelevantResponseTo(String query) {
        return evaluator.evaluate(String.join("\n", context) + "\n'" + actual + "' is a relevant response to '" + query + "'");
    }
}
