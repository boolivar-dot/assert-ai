package org.bool.assertai;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings({"PMD.TooManyMethods", "PMD.LinguisticNaming"})
public class ContextualAiAssert {

    private final String actual;

    private final List<String> context;

    private final PromptTemplateEvaluator templateEvaluator;

    public ContextualAiAssert(String actual, List<String> context, PromptTemplateEvaluator templateEvaluator) {
        this.actual = actual;
        this.templateEvaluator = templateEvaluator;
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

    public ContextualAiAssert satisfies(String condition) {
        if (!templateEvaluator.evaluateInline(condition, contextValues())) {
            throw new AssertionError("'" + actual + "' does not satisfy '" + condition
                + "' with context '" + joinedContext() + "'");
        }
        return this;
    }

    public ContextualAiAssert isSupportedByContext() {
        if (!actualIsSupportedByContext()) {
            throw new AssertionError("'" + actual + "' is not supported by context '" + joinedContext() + "'");
        }
        return this;
    }

    public ContextualAiAssert isRelevant() {
        if (!actualIsRelevant()) {
            throw new AssertionError("'" + actual + "' is not relevant to '" + joinedContext() + "'");
        }
        return this;
    }

    public ContextualAiAssert isNotRelevant() {
        if (actualIsRelevant()) {
            throw new AssertionError("'" + actual + "' should be irrelevant to '" + joinedContext() + "'");
        }
        return this;
    }

    public ContextualAiAssert answers(String query) {
        if (!evaluate("contextual-answers.prompt", query)) {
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
        return evaluate("supported-by.prompt");
    }

    private boolean actualIsRelevant() {
        return evaluate("relevant-to.prompt");
    }

    private boolean actualIsRelevantResponseTo(String query) {
        return evaluate("contextual-relevant-response-to.prompt", query);
    }

    private boolean evaluate(String template) {
        return templateEvaluator.evaluate(template, contextValues());
    }

    private boolean evaluate(String template, String query) {
        Map<String, String> values = contextValues();
        values.put("query", query);
        return templateEvaluator.evaluate(template, values);
    }

    private Map<String, String> contextValues() {
        Map<String, String> values = new HashMap<>();
        values.put("actual", actual);
        values.put("context", joinedContext());
        return values;
    }

    private String joinedContext() {
        return String.join("\n", context);
    }
}
