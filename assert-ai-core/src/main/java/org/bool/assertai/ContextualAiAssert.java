package org.bool.assertai;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class ContextualAiAssert {

    private final String actual;

    private final List<String> context;

    private final AiAssertionEvaluator evaluator;

    public ContextualAiAssert(String actual, List<String> context, AiAssertionEvaluator evaluator) {
        this.actual = actual;
        this.evaluator = evaluator;
        this.context = new ArrayList<>(context);
    }

    public ContextualAiAssert withContext(String context) {
        return withContext(Collections.singletonList(context));
    }

    public ContextualAiAssert withContext(String context1, String... context) {
        return withContext(AiAssert.toList(context1, context));
    }

    public ContextualAiAssert withContext(Collection<String> context) {
        this.context.addAll(context);
        return this;
    }

    public ContextualAiAssert isSupportedByContext() {
        if (!actualIsSupportedByContext()) {
            throw new AssertionError("'" + actual + "' is not supported by context '" + context() + "'");
        }
        return this;
    }

    public ContextualAiAssert isRelevant() {
        if (!actualIsRelevant()) {
            throw new AssertionError("'" + actual + "' is not relevant to '" + context() + "'");
        }
        return this;
    }

    public ContextualAiAssert isNotRelevant() {
        if (actualIsRelevant()) {
            throw new AssertionError("'" + actual + "' should be irrelevant to '" + context() + "'");
        }
        return this;
    }

    public ContextualAiAssert answers(String query) {
        if (!evaluator.evaluate(context() + "\n'" + actual + "' answers the question '" + query + "'")) {
            throw new AssertionError("'" + actual + "' does not answer '" + query + "'");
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

    private boolean actualIsSupportedByContext() {
        return evaluator.evaluate("Every factual claim in '" + actual + "' is supported by this context: '" + context() + "'");
    }

    private boolean actualIsRelevant() {
        return evaluator.evaluate("'" + actual + "' statement is relevant to: '" + context() + "'");
    }

    private boolean actualIsRelevantResponseTo(String query) {
        return evaluator.evaluate(context() + "\n'" + actual + "' is a relevant response to '" + query + "'");
    }

    private String context() {
        return String.join("\n", context);
    }
}
