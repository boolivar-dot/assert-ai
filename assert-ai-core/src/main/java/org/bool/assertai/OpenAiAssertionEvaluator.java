package org.bool.assertai;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.responses.StructuredResponseCreateParams;

public class OpenAiAssertionEvaluator implements AiAssertionEvaluator {

    private final OpenAIClient client;

    public OpenAiAssertionEvaluator() {
        this(OpenAIOkHttpClient.fromEnv());
    }

    public OpenAiAssertionEvaluator(OpenAIClient client) {
        this.client = client;
    }

    @Override
    public boolean evaluate(String input) {
        var model = client.models().list().items().getFirst().id();
        var request = StructuredResponseCreateParams.<Boolean>builder()
            .input(input)
            .model(model)
            .text(Boolean.class)
            .build();
        var response = client.responses().create(request);
        return response.output().stream()
            .flatMap(rsp -> rsp.message().stream())
            .flatMap(msg -> msg.content().stream())
            .flatMap(content -> content.outputText().stream())
            .findFirst()
            .orElseThrow();
    }
}
