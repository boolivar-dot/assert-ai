package org.bool.assertai;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.bool.assertai.AiAssertionCalibration.calibration;

class AiAssertionCalibrationTest {

    @Test
    void testMatchesExpectedVerdicts() {
        AiAssertionFactory accepts = new AiAssertionFactory(new PromptTemplateEvaluator(input -> true));
        AiAssertionFactory rejects = new AiAssertionFactory(new PromptTemplateEvaluator(input -> false));

        calibration()
            .expectPass("accepted reply", () -> accepts.assertAiThat("actual").isSemanticallyEquivalentTo("expected"))
            .expectRejection("rejected reply", () -> rejects.assertAiThat("actual").isSemanticallyEquivalentTo("expected"))
            .verify();
    }

    @Test
    void testReportsMismatchesAndEvaluatorErrorsWithoutEchoingTheInput() {
        AiAssertionFactory accepts = new AiAssertionFactory(new PromptTemplateEvaluator(input -> true));
        AiAssertionFactory rejects = new AiAssertionFactory(new PromptTemplateEvaluator(input -> false));
        AiAssertionFactory errors = new AiAssertionFactory(new PromptTemplateEvaluator(input -> {
            throw new IllegalStateException("private evaluator details");
        }));

        AiAssertionCalibration calibration = calibration()
            .expectRejection("false positive", () -> accepts.assertAiThat("private reply").satisfies("{actual}"))
            .expectRejection("unavailable judge", () -> errors.assertAiThat("private reply").satisfies("{actual}"))
            .expectPass("false negative", () -> rejects.assertAiThat("private reply").satisfies("{actual}"));

        assertThatThrownBy(calibration::verify)
            .isInstanceOf(AssertionError.class)
            .satisfies(error -> assertThat(error.getMessage())
                .contains("false positive: expected rejection", "unavailable judge: evaluator error (IllegalStateException)",
                    "false negative: expected a pass")
                .doesNotContain("private reply", "private evaluator details"));
    }

    @Test
    void testRejectsEmptyCalibration() {
        assertThatThrownBy(() -> calibration().verify())
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("requires at least one check");
    }
}
