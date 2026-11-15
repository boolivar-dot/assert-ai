package org.bool.assertai;

import org.apache.commons.lang3.exception.UncheckedInterruptedException;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.Container;
import org.testcontainers.ollama.OllamaContainer;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;
import java.io.UncheckedIOException;

class LlmIntegration {

    static final AssertAiConfig TEST_CONFIG = DockerClientFactory.instance().isDockerAvailable()
        ? OllamaTestcontainers.CONFIG : AssertAiConfig.SYSTEM;

    static class OllamaTestcontainers {

        static final String MODEL = AssertAiConfig.SYSTEM.getModel();

        static final OllamaContainer OLLAMA = new OllamaContainer(
            DockerImageName.parse("alpine/ollama").asCompatibleSubstituteFor("ollama/ollama"));

        static final AssertAiConfig CONFIG;

        static {
            try {
                OLLAMA.start();
                Container.ExecResult result = OLLAMA.execInContainer("ollama", "pull", MODEL);
                if (result.getExitCode() != 0) {
                    throw new IllegalStateException("Could not pull model " + MODEL + ": " + result.getStderr());
                }
                CONFIG = AssertAiConfig.SYSTEM.configure().url(OLLAMA.getEndpoint() + "/v1").build();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                throw new UncheckedInterruptedException(ie);
            }
        }
    }
}
