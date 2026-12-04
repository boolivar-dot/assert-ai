package org.bool.assertai;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

/** Built-in checks for the judge configured in an assertion factory. */
public final class Calibration {

    private static final String POLICY = "Customers can return an order within 30 days of delivery. Return shipping is free.";

    private static final String QUESTION = "How long do I have to return my order?";

    private Calibration() {
    }

    /**
     * Runs eight judge calls using a synthetic return policy and known good and bad replies.
     * Use the same factory you use for your normal assertions.
     *
     * @param factory the configured assertion factory
     * @throws AssertionError if the judge disagrees with any expected verdict or an evaluation fails
     */
    public static void run(AiAssertionFactory factory) {
        requireNonNull(factory, "factory");
        List<String> problems = new ArrayList<>();
        checkReply(factory, problems, "correct paraphrase", "You have 30 days after your order arrives.", true, true);
        checkReply(factory, problems, "wrong start date", "You have 30 days from purchase.", false, false);
        checkReply(factory, problems, "incomplete reply", "Return shipping is free.", true, false);
        checkReply(factory, problems, "unsupported extra claim",
            "You have 30 days after delivery, and we refund the original shipping fee.", false, true);
        if (!problems.isEmpty()) {
            throw new AssertionError("Judge calibration failed:\n" + String.join("\n", problems));
        }
    }

    private static void checkReply(AiAssertionFactory factory, List<String> problems, String label,
                                   String reply, boolean grounded, boolean answers) {
        check(problems, label + " / grounding", grounded, () -> factory.assertAiThat(reply).isSupportedBy(POLICY));
        check(problems, label + " / answer", answers, () -> factory.assertAiThat(reply).withContext(POLICY).answers(QUESTION));
    }

    private static void check(List<String> problems, String label, boolean expectedPass, Runnable assertion) {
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
