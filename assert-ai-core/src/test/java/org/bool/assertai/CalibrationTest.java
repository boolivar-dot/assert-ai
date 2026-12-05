package org.bool.assertai;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CalibrationTest {

    @Test
    void testAcceptsMatchingVerdicts() {
        AtomicInteger calls = new AtomicInteger();
        boolean[] verdicts = {true, true, false, false, true, false, false, true};
        AiAssertionFactory factory = new AiAssertionFactory(new PromptTemplateEvaluator(input -> verdicts[calls.getAndIncrement()]));

        Calibration.run(factory);

        assertThat(calls.get()).isEqualTo(verdicts.length);
    }

    @Test
    void testReportsMismatchesAndEvaluatorErrorsWithoutStoppingEarly() {
        AtomicInteger calls = new AtomicInteger();
        int wrongStartGroundingCall = 2;
        AiAssertionFactory factory = new AiAssertionFactory(new PromptTemplateEvaluator(input -> {
            int call = calls.getAndIncrement();
            if (call == wrongStartGroundingCall) {
                throw new IllegalStateException("private evaluator details");
            }
            return call != 0;
        }));

        assertThatThrownBy(() -> Calibration.run(factory))
            .isInstanceOf(AssertionError.class)
            .satisfies(error -> assertThat(error.getMessage())
                .contains("correct paraphrase / grounding: expected a pass",
                    "wrong start date / grounding: evaluator error (IllegalStateException)",
                    "unsupported extra claim / grounding: expected rejection")
                .doesNotContain("private evaluator details"));
        assertThat(calls.get()).isEqualTo(8);
    }
}
