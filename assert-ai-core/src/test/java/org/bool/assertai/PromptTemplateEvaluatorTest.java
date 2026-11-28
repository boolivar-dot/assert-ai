package org.bool.assertai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class PromptTemplateEvaluatorTest {

    @Mock
    private ResourceLoader resourceLoader;

    @Mock
    private PromptTemplate template;

    @Mock
    private AiAssertionEvaluator aiEvaluator;

    @InjectMocks
    private PromptTemplateEvaluator templateEvaluator;

    @Test
    void testLoadAndRender() {
        var values = Map.of("test", "Hello");
        given(resourceLoader.loadResource("test.prompt"))
            .willReturn("{test} test");
        given(template.render("{test} test", values))
            .willReturn("Hello test");
        given(aiEvaluator.evaluate("Hello test"))
            .willReturn(true);

        assertThat(templateEvaluator.evaluate("test.prompt", values))
            .isTrue();
    }
}
