package org.bool.assertai;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.regex.Pattern;

import static java.util.Objects.requireNonNull;

public class OpenAiAssertionEvaluator implements AiAssertionEvaluator {

    private static final ResourceLoader LOCAL_RESOURCE_LOADER = new ResourceLoader(OpenAiAssertionEvaluator.class);

    private static final Pattern YES = Pattern.compile("\\W*yes\\W*", Pattern.CASE_INSENSITIVE);

    private static final Pattern NO = Pattern.compile("\\W*no\\W*", Pattern.CASE_INSENSITIVE);

    private final OpenAIClient client;

    private final String model;

    private final String systemPrompt;

    public static OpenAiAssertionEvaluator ofConfig(AssertAiConfig config) {
        OpenAIClient client = OpenAIOkHttpClient.builder().fromEnv()
            .baseUrl(Optional.ofNullable(config.getUrl()))
            .apiKey(Optional.ofNullable(config.getApiKey()))
            .build();
        return config.getSystemPrompt() != null
            ? new OpenAiAssertionEvaluator(config.getModel(), client, config.getSystemPrompt())
            : new OpenAiAssertionEvaluator(config.getModel(), client);
    }

    public OpenAiAssertionEvaluator(String model, OpenAIClient client) {
        this(model, client, LOCAL_RESOURCE_LOADER.loadResource("system.prompt"));
    }

    public OpenAiAssertionEvaluator(String model, OpenAIClient client, String systemPrompt) {
        this(requireNonNull(client, "OpenAIClient"), requireNonNull(model, "model").trim(), requireNonNull(systemPrompt, "systemPrompt"));
    }

    private OpenAiAssertionEvaluator(OpenAIClient client, String model, String systemPrompt) {
        this.client = client;
        this.model = model;
        this.systemPrompt = systemPrompt;
    }

    @Override
    public boolean evaluate(String input) {
        ChatCompletionCreateParams request = ChatCompletionCreateParams.builder()
            .addSystemMessage(systemPrompt)
            .addUserMessage(input)
            .model(model)
            .temperature(0)
            .build();

        ChatCompletion response = client.chat()
            .completions()
            .create(request);

        String result = response.choices().get(0)
            .message()
            .content()
            .orElseThrow(() -> new NoSuchElementException("No response from the model"));

        if (YES.matcher(result).matches()) {
            return true;
        } else if (NO.matcher(result).matches()) {
            return false;
        } else {
            throw new IllegalStateException("Expected model response 'yes' or 'no' but received: '" + result + "'");
        }
    }
}
