package org.bool.assertai;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.bool.assertai.AiAssertionCalibration.calibration;
import static org.bool.assertai.AiAssertions.assertAiThat;

@Tag("judge-calibration")
class ReturnPolicyCalibrationTest {

    private static final String POLICY = "Customers can return an order within 30 days of delivery. Return shipping is free.";

    private static final String QUESTION = "How long do I have to return my order?";

    @Test
    void testReturnPolicyJudge() {
        String valid = "You have 30 days after your order arrives.";
        String wrongStart = "You have 30 days from purchase.";
        String incomplete = "Return shipping is free.";
        String addedClaim = "You have 30 days after delivery, and we refund the original shipping fee.";

        calibration()
            .expectPass("paraphrase is grounded", () -> assertAiThat(valid).isSupportedBy(POLICY))
            .expectPass("paraphrase answers", () -> assertAiThat(valid).withContext(POLICY).answers(QUESTION))
            .expectRejection("wrong start date is not grounded", () -> assertAiThat(wrongStart).isSupportedBy(POLICY))
            .expectRejection("wrong start date does not answer correctly",
                () -> assertAiThat(wrongStart).withContext(POLICY).answers(QUESTION))
            .expectPass("incomplete reply is grounded", () -> assertAiThat(incomplete).isSupportedBy(POLICY))
            .expectRejection("incomplete reply does not answer",
                () -> assertAiThat(incomplete).withContext(POLICY).answers(QUESTION))
            .expectRejection("added claim is not grounded", () -> assertAiThat(addedClaim).isSupportedBy(POLICY))
            .expectPass("reply with extra claim still answers",
                () -> assertAiThat(addedClaim).withContext(POLICY).answers(QUESTION))
            .verify();
    }
}
