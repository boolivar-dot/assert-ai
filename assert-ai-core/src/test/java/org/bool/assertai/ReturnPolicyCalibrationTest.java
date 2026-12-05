package org.bool.assertai;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.bool.assertai.AiAssertions.assertAi;

@Tag("judge-calibration")
@SuppressWarnings("PMD.UnitTestShouldIncludeAssert")
class ReturnPolicyCalibrationTest {

    @Test
    void testCalibration() {
        Calibration.run(assertAi());
    }
}
