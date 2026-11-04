package org.bool.assertai;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class AiAssert {

    private final String actual;

    private final List<String> context;

    AiAssert(String actual, List<String> context) {
        this.actual = actual;
        this.context = context;
    }

    public AiAssert withContext(String context) {
        this.context.add(context);
        return this;
    }

    public AiAssert withContext(String... context) {
        this.context.addAll(Arrays.asList(context));
        return this;
    }

    public AiAssert withContext(Collection<String> context) {
        this.context.addAll(context);
        return this;
    }

    public void isRelevantResponseFor(String query) {

    }

    public void isRelevantTo(String context) {

    }

    public void isRelevantTo(String... context) {

    }

    public void isRelevantTo(Iterable<String> context) {

    }
}
