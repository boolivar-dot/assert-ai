package org.bool.assertai;

import java.util.ArrayList;
import java.util.List;

public class ContextualAiAssertions {

    private final List<String> context;

    ContextualAiAssertions() {
        this(List.of());
    }

    ContextualAiAssertions(List<String> context) {
        this.context = context;
    }

    public AiAssert assertAiThat(String actual) {
        return new AiAssert(actual, new ArrayList<>(context));
    }
}
