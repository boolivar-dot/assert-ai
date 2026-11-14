package org.bool.assertai;

import java.util.List;

import static org.bool.assertai.AiAssert.toList;

public class AiAssertionFactory {

    private final PromptTemplateEvaluator templateEvaluator;

    AiAssertionFactory(PromptTemplateEvaluator templateEvaluator) {
        this.templateEvaluator = templateEvaluator;
    }

    public ContextualAiAssertions givenContext(String context1, String... context) {
        return givenContext(toList(context1, context));
    }

    public ContextualAiAssertions givenContext(List<String> context) {
        return new ContextualAiAssertions(templateEvaluator, context);
    }

    public AiAssert assertAiThat(String actual) {
        return new AiAssert(actual, templateEvaluator);
    }
}
