package org.bool.assertai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class RegexPromptTemplateTest {

    private final RegexPromptTemplate promptTemplate = RegexPromptTemplate.forPlaceholders("alpha", "beta");

    @Test
    void testRender() {
        assertThat(promptTemplate.render("{alpha} plus {beta} = {beta}", Map.of("alpha", "zero", "beta", "one")))
            .isEqualTo("zero plus one = one");
        assertThat(promptTemplate.render("{pi} + {alpha} = pi", Map.of("alpha", "0", "pi", "3.14")))
            .isEqualTo("{pi} + 0 = pi");
        assertThat(promptTemplate.render("{beta} same as {alpha}", Map.of("alpha", "$1", "beta", "3\\3")))
            .isEqualTo("3\\3 same as $1");
    }

    @ValueSource(strings = {"alpha", "beta"})
    @ParameterizedTest
    void testSinglePlaceholder(String name) {
        var values = Map.of(name, "ok");
        assertThat(promptTemplate.render("{" + name + "}", values))
            .isEqualTo("ok");
    }

    @ValueSource(strings = {"alpha", "beta"})
    @ParameterizedTest
    void testMissingValue(String name) {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> promptTemplate.render("{" + name + "}", Map.of()))
            .withMessageContaining(name);
    }
}
