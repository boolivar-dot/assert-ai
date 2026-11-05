package org.bool.assertai;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

public class AiAssert {

    private final String actual;

    private final List<String> context;

    private final AiAssertionEvaluator evaluator;

    AiAssert(String actual, List<String> context, AiAssertionEvaluator evaluator) {
        this.actual = actual;
        this.context = context;
        this.evaluator = evaluator;
    }

    public AiAssert withContext(String context) {
        this.context.add(context);
        return this;
    }

    public AiAssert withContext(String... context) {
        this.context.addAll(Arrays.asList(context));
        return this;
    }

    public AiAssert withContext(Collection<String> context) {
        this.context.addAll(context);
        return this;
    }

    public AiAssert isNotRelevantResponseTo(String query) {
        if (evaluator.evaluate("Respond only true or false.\n'" + actual + "' is a relevant response to: '" + query + "'")) {
            throw new AssertionError("'" + actual + "' should be irrelevant response to '" + query + "'");
        }
        return this;
    }

    public AiAssert isRelevantResponseTo(String query) {
        if (!evaluator.evaluate("Respond only true or false.\n'" + actual + "' is a relevant response to '" + query + "'")) {
            throw new AssertionError("'" + actual + "' is not a relevant response to '" + query + "'");
        }
        return this;
    }

    public AiAssert isRelevantTo(String context1, String... context) {
        return isRelevantTo(Stream.concat(Stream.of(context1), Stream.of(context)).toList());
    }

    public AiAssert isRelevantTo(Collection<String> context) {
        return isRelevantTo(String.join("\n", context));
    }

    public AiAssert isRelevantTo(String context) {
        if (!evaluator.evaluate("'" + actual + "' statement is relevant to: '" + context + "'")) {
            throw new AssertionError("'" + actual + "' is not relevant to '" + context + "'");
        }
        return this;
    }
}
