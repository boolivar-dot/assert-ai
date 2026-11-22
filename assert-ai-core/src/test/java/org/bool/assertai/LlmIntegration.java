package org.bool.assertai;

import org.junit.jupiter.api.Tag;
import org.testcontainers.containers.Container;
import org.testcontainers.ollama.OllamaContainer;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;
import java.util.Objects;

import static org.bool.assertai.AiAssertions.withConfig;

@Tag("llm-integration")
class LlmIntegration {

    static final AssertAiConfig TEST_CONFIG = AssertAiConfig.SYSTEM.getUrl() == null
        ? OllamaTestcontainers.CONFIG : AssertAiConfig.SYSTEM;

    static AiAssert assertAiThat(String actual) {
        return withConfig(TEST_CONFIG).assertAiThat(actual);
    }

    static class OllamaTestcontainers {

        static final String MODEL = Objects.toString(AssertAiConfig.SYSTEM.getModel(), "bespoke-minicheck");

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
                CONFIG = AssertAiConfig.SYSTEM.configure().model(MODEL).url(OLLAMA.getEndpoint() + "/v1").build();
            } catch (IOException | InterruptedException e) {
                throw unchecked(e);
            }
        }

        private static <T extends Exception> T unchecked(Exception e) throws T {
            return (T) e;
        }
    }
}
