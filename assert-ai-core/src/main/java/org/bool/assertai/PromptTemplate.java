package org.bool.assertai;

import java.util.Map;

public interface PromptTemplate {

    PromptTemplate DEFAULT = new SimplePromptTemplate();

    String render(String template, Map<String, String> values);
}
