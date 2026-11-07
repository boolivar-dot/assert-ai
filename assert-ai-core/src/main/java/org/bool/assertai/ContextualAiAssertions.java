package org.bool.assertai;

import java.util.ArrayList;
import java.util.List;

public class ContextualAiAssertions {

    private final AiAssertionEvaluator evaluator;

    private final List<String> context;

    ContextualAiAssertions(AiAssertionEvaluator evaluator, List<String> context) {
        this.evaluator = evaluator;
        this.context = context;
    }

    public ContextualAiAssert assertAiThat(String actual) {
        return new ContextualAiAssert(actual, new ArrayList<>(context), evaluator);
    }
}
