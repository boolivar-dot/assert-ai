package org.bool.assertai;

import java.util.List;

public final class AiAssertions {

    private AiAssertions() {
    }

    public static AiAssertionFactory withConfig(AssertAiConfig config) {
        return new AiAssertionFactory(new PromptTemplateEvaluator(PromptTemplate.DEFAULT, new OpenAiAssertionEvaluator(config)));
    }

    public static ContextualAiAssertions givenContext(String context1, String... context) {
        return SystemFactory.INSTANCE.givenContext(context1, context);
    }

    public static ContextualAiAssertions givenContext(List<String> context) {
        return SystemFactory.INSTANCE.givenContext(context);
    }

    public static AiAssert assertAiThat(String actual) {
        return SystemFactory.INSTANCE.assertAiThat(actual);
    }

    private static final class SystemFactory {

        private static final AiAssertionFactory INSTANCE;

        static {
            AssertAiConfig config = AssertAiConfig.SYSTEM;
            if (config.getModel() == null || config.getUrl() == null) {
                throw new IllegalStateException("assert-ai requires a model and URL. "
                    + "Set system properties assert-ai.model and assert-ai.url, "
                    + "environment variables ASSERT_AI_MODEL and ASSERT_AI_URL, "
                    + "or model and url in classpath assert-ai.properties. "
                    + "For authenticated endpoints, set assert-ai.apiKey or ASSERT_AI_APIKEY. "
                    + "Alternatively, use AiAssertions.withConfig(AssertAiConfig.builder().model(...).url(...).build()).");
            }
            INSTANCE = withConfig(config);
        }
    }
}
