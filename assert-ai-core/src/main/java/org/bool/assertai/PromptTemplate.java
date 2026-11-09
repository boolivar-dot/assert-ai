package org.bool.assertai;

import java.util.Map;

public interface PromptTemplate {

    String render(String template, Map<String, String> values);
}
