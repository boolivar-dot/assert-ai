# assert-ai

[![Maven Central Version](https://img.shields.io/maven-central/v/io.github.boolivar.assertai/assert-ai-core)](https://central.sonatype.com/namespace/io.github.boolivar.assertai)
[![CI](https://github.com/boolivar/assert-ai/workflows/CI/badge.svg)](https://github.com/boolivar/assert-ai/actions/workflows/ci.yml)
[![Conventional Commits](https://img.shields.io/badge/Conventional%20Commits-1.0.0-yellow.svg)](https://conventionalcommits.org)
[![License](https://img.shields.io/github/license/boolivar/assert-ai)](LICENSE)

AI-powered assertions for Java.

```java
@Test
void testDeepThought() {
    assertAiThat("42")
        .isRelevantResponseTo("The Answer to the Ultimate Question of Life, the Universe, and Everything");
}
```

Pass the response from your application to `assertAiThat` and describe what makes it acceptable. A configured language model judges the meaning of the text, so different wordings can satisfy the same assertion. The API accepts any `String`, including a human-written answer.

## Setup

Add `io.github.boolivar.assertai:assert-ai-core` to your test dependencies.

<!-- x-release-please-start-version -->
```xml
<dependency>
    <groupId>io.github.boolivar.assertai</groupId>
    <artifactId>assert-ai-core</artifactId>
    <version>0.1.0</version>
    <scope>test</scope>
</dependency>
```
```gradle
dependencies {
    testImplementation("io.github.boolivar.assertai:assert-ai-core:0.1.0")
}
```
<!-- x-release-please-end -->

The built-in evaluator currently supports only the [OpenAI Chat Completions API](https://developers.openai.com/api/reference/resources/chat). Each evaluation sends a `POST` request to `/chat/completions` under the configured base URL. Choose a model that accepts system and user messages with `temperature` set to `0` and can return a one-word `Yes` or `No` verdict.

To use OpenAI's hosted API, set the base URL and evaluator model in `src/test/resources/assert-ai.properties` and supply your OpenAI API key through the `ASSERT_AI_APIKEY` environment variable.

```properties
url=https://api.openai.com/v1
model=gpt-4.1-mini
```

You can also use a server that implements the same API. For example, these settings use Ollama's local endpoint with the `bespoke-minicheck` model.

```properties
url=http://localhost:11434/v1
model=bespoke-minicheck
```

## Usage

```java
import static org.bool.assertai.AiAssertions.assertAiThat;
```

Suppose you are testing a support assistant. Capture its reply and check whether it conveys the expected return policy.

```java
String question = "How long do I have to return my order?";
String reply = supportAssistant.answer(question);

assertAiThat(reply)
    .isSemanticallyEquivalentTo("You can return your order within 30 days of delivery.");
```

If several answers are acceptable, check that the reply answers the question and that the policy supports every factual claim it makes.

```java
assertAiThat(reply)
    .withContext("Customers may return an order within 30 days of delivery. Return shipping is free.")
    .isSupportedByContext()
    .answers(question);
```

**Relevance.** Check whether the reply helps answer the customer's question and stays off an unrelated topic.

```java
assertAiThat(reply)
    .isRelevantResponseTo(question)
    .isNotRelevantTo("Resetting an account password");
```

**Claims backed by multiple sources.** When an assistant summarizes an order, pass the order record and the carrier update together. The evaluator checks whether those records support every factual claim in the summary.

```java
String summary = supportAssistant.answer("What happened to order 421?");
assertAiThat(summary).isSupportedBy(
    "Order 421 shipped on Monday.",
    "The carrier delivered order 421 to the front desk on Wednesday.");
```

## Prompt templates

Built-in assertions render a [bundled template](assert-ai-core/src/main/resources/org/bool/assertai) as the evaluator's user message. With `satisfies(...)`, you write that template yourself. Phrase the criterion as a yes/no question and include the placeholders for the text you want judged.

| Placeholder | Value | Available in |
| --- | --- | --- |
| `{actual}` | The response passed to `assertAiThat(...)` | All assertion templates |
| `{context}` | The supplied passages, joined with newlines in the order given | Built-ins that take context, and `satisfies` after `givenContext(...)` or `withContext(...)` |
| `{expected}` | The reference text | The built-in `isSemanticallyEquivalentTo(...)` template |
| `{query}` | The question the response should address | The built-in `answers(...)`, `isRelevantResponseTo(...)`, and `isNotRelevantResponseTo(...)` templates |

For example, a custom assertion can judge both tone and adherence to a policy.

```java
String refundReply = supportAssistant.answer("My refund is late. What should I do?");
assertAiThat(refundReply)
    .withContext("For a delayed refund, direct the customer to the billing team.")
    .satisfies("Does the reply politely give the next step required by the policy?"
        + "\nPolicy: {context}\nReply: {actual}");
```

Placeholder names are case-sensitive. Substitution runs once, so braces inside a reply or passage are preserved. A placeholder with a missing or null value raises `IllegalArgumentException` before the model is called. The evaluator receives `systemPrompt` verbatim as a separate system message.

## Configuration

The static assertions use `AssertAiConfig.SYSTEM`, loaded once. Each setting takes its value from the first source that defines it, in the order shown from left to right.

| JVM system property | Environment variable | Classpath `assert-ai.properties` | Purpose |
| --- | --- | --- | --- |
| `assert-ai.model` | `ASSERT_AI_MODEL` | `model` | Required evaluator model ID |
| `assert-ai.url` | `ASSERT_AI_URL` | `url` | Required API base URL |
| `assert-ai.apiKey` | `ASSERT_AI_APIKEY` | — | Endpoint credential |
| `assert-ai.systemPrompt` | `ASSERT_AI_SYSTEMPROMPT` | `systemPrompt` | Replaces the built-in evaluator instructions. Ask for a one-word `Yes` or `No` verdict. |

For example, set `-Dassert-ai.model=another-model-id` on the test JVM to try a different evaluator at the configured URL.

> [!NOTE]
> To prevent secrets from being committed to version control, assert-ai rejects API keys stored in `assert-ai.properties`. Supply credentials through `ASSERT_AI_APIKEY` or the `assert-ai.apiKey` JVM system property. For local endpoints that ignore credentials, you can omit the key and let `SYSTEM` generate a placeholder. An explicitly empty key disables generation.

To use another evaluator for one test, copy the system settings, override the model, and use the resulting factory for that test's assertions.

```java
import org.bool.assertai.AiAssertionFactory;
import org.bool.assertai.AiAssertions;
import org.bool.assertai.AssertAiConfig;
```

```java
AiAssertionFactory judge = AiAssertions.withConfig(AssertAiConfig.SYSTEM.configure()
    .model("another-model-id")
    .build());

judge.assertAiThat(reply)
    .satisfies("Does this reply tell the customer how long they have to return an order?\n{actual}");
```

Use `AssertAiConfig.builder()` to start with an empty configuration. Its builder accepts `model(...)`, `url(...)`, `apiKey(...)`, and `systemPrompt(...)`.

## Model limitations

Each assertion asks the evaluator model for a yes/no verdict. A model may recognize that “30 days from purchase” is relevant yet overlook that the policy counts from *delivery*. Try your chosen evaluator on correct answers and near misses for the assertions you use. Changing the evaluator or its version can change the result for the same reply, even at temperature zero.

A verdict that fails the assertion raises `AssertionError`. If the evaluator replies with an explanation instead of a yes/no verdict, the evaluation raises `IllegalStateException`.

## Calibrating your judge

Before relying on a judge in CI, run known passes and near misses against the same model, endpoint, and prompts you use in your suite. Use one assert-ai assertion per check so a grounding failure cannot hide the result of an answer check.

The [return-policy calibration test](assert-ai-core/src/test/java/org/bool/assertai/ReturnPolicyCalibrationTest.java) is the copyable JUnit example. It uses the same `AiAssertionCalibration` runner as the library's tests; there is no separate evaluation logic to copy. With a judge configured, run the example from this repository with:

```sh
./gradlew -PtestTags=judge-calibration :assert-ai-core:test
```

`verify()` runs every check and reports mismatches and evaluator errors together. An assertion rejection counts toward an expected rejection; a provider error never does. Use a short, non-sensitive label for each check and synthetic inputs with hosted judges. Calibration is opt-in: run it when you choose a judge or change its configuration, not before every test run.
