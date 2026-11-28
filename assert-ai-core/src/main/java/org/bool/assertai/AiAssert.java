package org.bool.assertai;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@SuppressWarnings({"PMD.TooManyMethods", "PMD.LinguisticNaming"})
public class AiAssert {

    private final String actual;

    private final PromptTemplateEvaluator templateEvaluator;

    AiAssert(String actual, PromptTemplateEvaluator templateEvaluator) {
        this.actual = actual;
        this.templateEvaluator = templateEvaluator;
    }

    public ContextualAiAssert withContext(String context) {
        return withContext(Collections.singletonList(context));
    }

    public ContextualAiAssert withContext(String context1, String... context) {
        return withContext(toList(context1, context));
    }

    public ContextualAiAssert withContext(List<String> context) {
        return new ContextualAiAssert(actual, context, templateEvaluator);
    }

    public AiAssert satisfies(String condition) {
        if (!templateEvaluator.evaluateInline(condition, Collections.singletonMap("actual", actual))) {
            throw new AssertionError("'" + actual + "' does not satisfy '" + condition + "'");
        }
        return this;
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
        return evaluate("semantically-equivalent-to.prompt", "expected", expected);
    }

    private boolean actualIsSupportedBy(String context) {
        return evaluate("supported-by.prompt", "context", context);
    }

    private boolean actualIsRelevantResponseTo(String query) {
        return evaluate("relevant-response-to.prompt", "query", query);
    }

    private boolean actualIsRelevantTo(String context) {
        return evaluate("relevant-to.prompt", "context", context);
    }

    private boolean evaluate(String template, String name, String value) {
        Map<String, String> values = new HashMap<>();
        values.put("actual", actual);
        values.put(name, value);
        return templateEvaluator.evaluate(template, values);
    }

    static List<String> toList(String context1, String... context) {
        return Stream.concat(Stream.of(context1), Stream.of(context))
            .collect(Collectors.toList());
    }
}
