package org.bool.assertai;

import java.util.List;

public class ContextualAiAssertions {

    private final PromptTemplateEvaluator templateEvaluator;

    private final List<String> context;

    ContextualAiAssertions(PromptTemplateEvaluator templateEvaluator, List<String> context) {
        this.templateEvaluator = templateEvaluator;
        this.context = context;
    }

    public ContextualAiAssert assertAiThat(String actual) {
        return new ContextualAiAssert(actual, context, templateEvaluator);
    }
}
