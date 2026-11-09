package org.bool.assertai;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RegexPromptTemplate implements PromptTemplate {

    private final Pattern pattern;

    public static RegexPromptTemplate forPlaceholders(String... placeholders) {
        if (placeholders.length == 0) {
            throw new IllegalArgumentException("Empty placeholders list");
        }
        return new RegexPromptTemplate(Stream.of(placeholders)
            .peek(RegexPromptTemplate::validPlaceholder)
            .collect(Collectors.joining("|", "\\{(", ")}")));
    }

    RegexPromptTemplate(String pattern) {
        this(Pattern.compile(pattern));
    }

    RegexPromptTemplate(Pattern pattern) {
        this.pattern = pattern;
    }

    @Override
    public String render(String template, Map<String, String> values) {
        Matcher matcher = pattern.matcher(template);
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

    static void validPlaceholder(String placeholder) {
        if (!placeholder.matches("\\w+")) {
            throw new IllegalArgumentException("Invalid placeholder: " + placeholder);
        }
    }
}
