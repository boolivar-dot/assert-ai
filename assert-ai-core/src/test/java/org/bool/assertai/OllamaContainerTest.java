package org.bool.assertai;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import org.apache.commons.lang3.exception.UncheckedInterruptedException;
import org.testcontainers.ollama.OllamaContainer;

import java.io.IOException;
import java.io.UncheckedIOException;

abstract class OllamaContainerTest {

    static final OllamaContainer OLLAMA = new OllamaContainer("alpine/ollama");

    static {
        try {
            OLLAMA.start();
            OLLAMA.execInContainer("ollama", "pull", "all-minilm");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new UncheckedInterruptedException(ie);
        }
    }

    static final OpenAIClient AI_CLIENT = OpenAIOkHttpClient.builder()
        .apiKey("...")
        .baseUrl(OLLAMA.getEndpoint() + "/v1")
        .build();
}
