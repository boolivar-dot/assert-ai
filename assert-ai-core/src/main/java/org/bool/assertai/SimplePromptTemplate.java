package org.bool.assertai;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SimplePromptTemplate implements PromptTemplate {

    private static final Pattern PATTERN = Pattern.compile("\\{(\\w+)}");

    @Override
    public String render(String template, Map<String, String> values) {
        Matcher matcher = PATTERN.matcher(template);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String name = matcher.group(1);
            String value = values.get(name);
            if (value == null) {
                throw new IllegalArgumentException("Missing value for prompt template placeholder: " + name);
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
