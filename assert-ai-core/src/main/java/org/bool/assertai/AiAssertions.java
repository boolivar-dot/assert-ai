package org.bool.assertai;

import java.util.List;

import static org.bool.assertai.AiAssert.toList;

public class AiAssertions {

    private static final PromptTemplateEvaluator templateEvaluator =
        new PromptTemplateEvaluator(PromptTemplate.DEFAULT, new OpenAiAssertionEvaluator());

    private AiAssertions() {
    }

    public static ContextualAiAssertions givenContext(String context1, String... context) {
        return new ContextualAiAssertions(templateEvaluator, toList(context1, context));
    }

    public static ContextualAiAssertions givenContext(List<String> context) {
        return new ContextualAiAssertions(templateEvaluator, context);
    }

    public static AiAssert assertAiThat(String actual) {
        return new AiAssert(actual, templateEvaluator);
    }
}
