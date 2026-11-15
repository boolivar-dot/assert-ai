package org.bool.assertai;

import java.util.List;

public final class AiAssertions {

    private static final AiAssertionFactory assertionFactory = withConfig(AssertAiConfig.SYSTEM);

    private AiAssertions() {
    }

    public static AiAssertionFactory withConfig(AssertAiConfig config) {
        return new AiAssertionFactory(new PromptTemplateEvaluator(PromptTemplate.DEFAULT, new OpenAiAssertionEvaluator(config)));
    }

    public static ContextualAiAssertions givenContext(String context1, String... context) {
        return assertionFactory.givenContext(context1, context);
    }

    public static ContextualAiAssertions givenContext(List<String> context) {
        return assertionFactory.givenContext(context);
    }

    public static AiAssert assertAiThat(String actual) {
        return assertionFactory.assertAiThat(actual);
    }
}
