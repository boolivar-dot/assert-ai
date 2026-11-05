package org.bool.assertai;

import java.util.List;

public class AiAssertions {

    private static final AiAssertionEvaluator evaluator = new OpenAiAssertionEvaluator();

    private AiAssertions() {
    }

    public static ContextualAiAssertions givenContext(String context) {
        return new ContextualAiAssertions(evaluator, List.of(context));
    }

    public static ContextualAiAssertions givenContext(String... context) {
        return new ContextualAiAssertions(evaluator, List.of(context));
    }

    public static ContextualAiAssertions givenContext(List<String> context) {
        return new ContextualAiAssertions(evaluator, context);
    }

    public static AiAssert assertAiThat(String actual) {
        return new ContextualAiAssertions(evaluator, List.of())
            .assertAiThat(actual);
    }
}
