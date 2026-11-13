package org.bool.assertai;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import org.apache.commons.lang3.exception.UncheckedInterruptedException;
import org.testcontainers.containers.Container;
import org.testcontainers.ollama.OllamaContainer;

import java.io.IOException;
import java.io.UncheckedIOException;

abstract class OllamaContainerTest {

    static final OllamaContainer OLLAMA = new OllamaContainer("alpine/ollama");

    static final String MODEL = "bespoke-minicheck";

    static {
        try {
            OLLAMA.start();
            Container.ExecResult result = OLLAMA.execInContainer("ollama", "pull", MODEL);
            if (result.getExitCode() != 0) {
                throw new IllegalStateException("Could not pull model " + MODEL + ": " + result.getStderr());
            }
            System.setProperty("assert-ai.url", OLLAMA.getEndpoint() + "/v1");
            System.setProperty("assert-ai.model", MODEL);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new UncheckedInterruptedException(ie);
        }
    }
}
