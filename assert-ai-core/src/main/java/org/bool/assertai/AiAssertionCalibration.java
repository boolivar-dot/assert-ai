package org.bool.assertai;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

public final class AiAssertionCalibration {

    private final List<Check> checks = new ArrayList<>();

    private AiAssertionCalibration() {
    }

    public static AiAssertionCalibration calibration() {
        return new AiAssertionCalibration();
    }

    public AiAssertionCalibration expectPass(String label, Runnable assertion) {
        return expect(label, assertion, true);
    }

    public AiAssertionCalibration expectRejection(String label, Runnable assertion) {
        return expect(label, assertion, false);
    }

    public void verify() {
        if (checks.isEmpty()) {
            throw new IllegalStateException("Calibration requires at least one check");
        }

        List<String> problems = new ArrayList<>();
        for (Check check : checks) {
            check.verify(problems);
        }

        if (!problems.isEmpty()) {
            throw new AssertionError("Judge calibration failed:\n" + String.join("\n", problems));
        }
    }

    private AiAssertionCalibration expect(String label, Runnable assertion, boolean expectedPass) {
        checks.add(new Check(requireNonNull(label, "label"), requireNonNull(assertion, "assertion"), expectedPass));
        return this;
    }

    private static final class Check {

        private final String label;

        private final Runnable assertion;

        private final boolean expectedPass;

        private Check(String label, Runnable assertion, boolean expectedPass) {
            this.label = label;
            this.assertion = assertion;
            this.expectedPass = expectedPass;
        }

        private void verify(List<String> problems) {
            try {
                assertion.run();
                if (!expectedPass) {
                    problems.add(label + ": expected rejection, but the assertion passed");
                }
            } catch (AssertionError rejected) {
                if (expectedPass) {
                    problems.add(label + ": expected a pass, but the assertion was rejected");
                }
            } catch (RuntimeException error) {
                problems.add(label + ": evaluator error (" + error.getClass().getSimpleName() + ")");
            }
        }
    }
}
