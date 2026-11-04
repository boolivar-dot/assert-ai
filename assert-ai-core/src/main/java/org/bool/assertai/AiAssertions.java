package org.bool.assertai;

import java.util.List;

public class AiAssertions {

    private AiAssertions() {
    }

    public static ContextualAiAssertions givenContext(String context) {
        return new ContextualAiAssertions(List.of(context));
    }

    public static ContextualAiAssertions givenContext(String... context) {
        return new ContextualAiAssertions(List.of(context));
    }

    public static ContextualAiAssertions givenContext(List<String> context) {
        return new ContextualAiAssertions(context);
    }

    public static AiAssert assertAiThat(String actual) {
        return new ContextualAiAssertions()
            .assertAiThat(actual);
    }
}
