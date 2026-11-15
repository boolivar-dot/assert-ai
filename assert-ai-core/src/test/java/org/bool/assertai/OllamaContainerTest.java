package org.bool.assertai;

import org.apache.commons.lang3.exception.UncheckedInterruptedException;
import org.testcontainers.containers.Container;
import org.testcontainers.ollama.OllamaContainer;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;
import java.io.UncheckedIOException;

interface OllamaContainerTest {

    String MODEL = AssertAiConfig.SYSTEM.getModel();

    OllamaContainer OLLAMA = new OllamaContainer(
        DockerImageName.parse("alpine/ollama").asCompatibleSubstituteFor("ollama/ollama"));

    AssertAiConfig TESTCONTAINERS_CONFIG = start(OLLAMA, MODEL);

    static AssertAiConfig start(OllamaContainer ollama, String model) {
        try {
            ollama.start();
            Container.ExecResult result = ollama.execInContainer("ollama", "pull", model);
            if (result.getExitCode() != 0) {
                throw new IllegalStateException("Could not pull model " + model + ": " + result.getStderr());
            }
            return AssertAiConfig.SYSTEM.configure().url(ollama.getEndpoint() + "/v1").build();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new UncheckedInterruptedException(ie);
        }
    }
}
