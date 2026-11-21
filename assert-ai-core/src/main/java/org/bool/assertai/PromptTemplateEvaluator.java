package org.bool.assertai;

import java.util.Map;

public class PromptTemplateEvaluator {

    private static final ResourceLoader LOCAL_RESOURCE_LOADER = new ResourceLoader(PromptTemplateEvaluator.class);

    private final AiAssertionEvaluator evaluator;

    private final PromptTemplate template;

    private final ResourceLoader resourceLoader;

    public PromptTemplateEvaluator(AiAssertionEvaluator evaluator) {
        this(evaluator, PromptTemplate.DEFAULT);
    }

    public PromptTemplateEvaluator(AiAssertionEvaluator evaluator, PromptTemplate promptTemplate) {
        this(evaluator, promptTemplate, LOCAL_RESOURCE_LOADER);
    }

    public PromptTemplateEvaluator(AiAssertionEvaluator evaluator, PromptTemplate template, ResourceLoader resourceLoader) {
        this.evaluator = evaluator;
        this.template = template;
        this.resourceLoader = resourceLoader;
    }

    public boolean evaluate(String templateName, Map<String, String> values) {
        return evaluateInline(resourceLoader.loadResource(templateName), values);
    }

    public boolean evaluateInline(String blueprint, Map<String, String> values) {
        return evaluator.evaluate(template.render(blueprint, values));
    }
}
