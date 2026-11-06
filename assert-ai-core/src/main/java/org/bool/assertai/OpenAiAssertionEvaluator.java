package org.bool.assertai;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;

import java.util.Locale;
import java.util.NoSuchElementException;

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
        String model = client.models().list().items().getFirst().id();
        ChatCompletionCreateParams request = ChatCompletionCreateParams.builder()
            .addUserMessage(input)
            .model(model)
            .build();

        ChatCompletion response = client.chat()
            .completions()
            .create(request);

        String result = response.choices().getFirst()
            .message()
            .content()
            .orElseThrow(() -> new NoSuchElementException("No response from the model"))
            .trim()
            .toLowerCase(Locale.ROOT);

        if (result.contains("true")) {
            return true;
        } else if (result.contains("false")) {
            return false;
        } else {
            throw new IllegalStateException("Expected model response 'true' or 'false' but received: '" + result + "'");
        }
    }
}
