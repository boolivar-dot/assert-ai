package org.bool.assertai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class SimplePromptTemplateTest {

    private final SimplePromptTemplate promptTemplate = new SimplePromptTemplate();

    @Test
    void testRender() {
        assertThat(promptTemplate.render("{pi} + {zero} + {pi} = 2 * pi", Map.of("zero", "0", "pi", "3.14")))
            .isEqualTo("3.14 + 0 + 3.14 = 2 * pi");
        assertThat(promptTemplate.render("{left} { same as } {right}", Map.of("left", "3\\3", "right", "$1")))
            .isEqualTo("3\\3 { same as } $1");
    }

    @ValueSource(strings = {"alpha", "beta"})
    @ParameterizedTest
    void testMissingValue(String name) {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> promptTemplate.render("{" + name + "}", Map.of()))
            .withMessageContaining(name);
    }
}
