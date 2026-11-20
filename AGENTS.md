# Repository guidance

## Build boundaries
- Shared build behavior lives in `buildSrc/src/main/kotlin/java-conventions.gradle.kts`. Both the root build and `buildSrc` use `gradle/libs.versions.toml` for dependencies.
- CI provisions JDK 25. No Java toolchain or toolchain download resolver is configured. Production code is compiled with `--release 8`, so keep it Java 8 compatible; tests may use newer Java features.

## Coding conventions
- Match the surrounding code and the maintainer's latest edits. Follow existing package and naming conventions and use four-space indentation.
- Prefer small, straightforward implementations, concise methods, simple delegation, and a focused public API. Use package-private constructors for types created through public entry points.
- Preserve deliberate API choices. Treat patterns inferred from edits as project-specific preferences that later edits can refine. Flag correctness and compatibility issues separately from style.
- Use the existing interfaces and fluent assertion style. Assertion failures throw `AssertionError` and successful assertions return `this`.
- Do not add code comments; prefer clear names and straightforward code.
- Keep dependency versions in `gradle/libs.versions.toml` and shared Java build configuration in the conventions plugin.
- Keep configuration immutable with a mutable builder. `AssertAiConfig.builder()` creates an empty builder and `configure()` copies an existing configuration into a builder.

## Commit messages
- When asked to commit, write a single line in the Conventional Commits format `type: description`. Examples include `feat: add relevance assertion` and `test: cover missing placeholders`.

## Verification
Run from the repository root using `./gradlew` on Unix or `.\gradlew.bat` in PowerShell:

- `testTags` is a Gradle project property that accepts a JUnit tag expression. `gradle.properties` defaults it to `none()`, which selects only untagged tests.
- Run the default tests, Checkstyle, PMD, and SpotBugs with `./gradlew check`. The default CI job uses `./gradlew '-PtestTags=any() | none()' check` to include both tagged and untagged tests.
- Run only the LLM integration tests with `./gradlew -PtestTags=llm-integration :assert-ai-core:test`.
- Run a focused test with `./gradlew :assert-ai-core:test --tests 'org.bool.assertai.ClassName'`. Replace `ClassName` with the test class and add `-PtestTags=llm-integration` for an LLM integration test.
- Compile production and test code without calling the AI service: `./gradlew :assert-ai-core:classes :assert-ai-core:testClasses`.
- `jar` depends on `check`: packaging is not a test-free shortcut. `test` finalizes with `jacocoTestReport`; reports are under `assert-ai-core/build/reports/`.
- Lint rules are under `gradle/config/checkstyle/` and `gradle/config/pmd/`, with a separate PMD test ruleset. Checkstyle import groups are `org.bool`, other packages, `java`, `javax`, then static imports; imports are sorted within groups.

## Testing style
- Use JUnit 6 Jupiter and AssertJ, following the existing test classes and `test...` method names. Use parameterized tests when they make cases clearer.
- Keep tests small, concise, and straightforward. Cover the behavior being changed, including relevant failure and edge cases, without unnecessary setup or excessive requirements.

## AI execution
- This is a library, not a runnable app. `AiAssertions` is the static facade; `withConfig(...)` returns an `AiAssertionFactory`. `PromptTemplateEvaluator` combines prompt rendering with the `AiAssertionEvaluator` interface and is passed through contextual assertion paths.
- `OpenAiAssertionEvaluator` accepts `AssertAiConfig` or an explicit model and `OpenAIClient`. It sends chat completion requests using the configured model and temperature zero; it does not list models. Keep the private constructor that only assigns validated fields.
- `AssertAiConfig.SYSTEM` is loaded once. Configuration precedence is system properties (`assert-ai.model`, `assert-ai.url`, `assert-ai.apiKey`), environment variables (`ASSERT_AI_MODEL`, `ASSERT_AI_URL`, `ASSERT_AI_APIKEY`), then classpath `assert-ai.properties`. Nonempty API keys in the properties file are rejected; an empty key is allowed.
- Configuration has no model or URL defaults. After all lookups, `AssertAiConfig.load()` generates an API key by shuffling the letters of `password` only if the resolved key is null. An explicit empty value cancels generation. Keep this behavior in configuration, not the evaluator; avoid replacing it with a fixed, well-known credential that users might adopt for a gateway.
- `AiAssertions.SystemFactory` is a lazy nested holder. It checks `SYSTEM` for a null model or URL, reports configuration instructions, then creates the default factory and evaluator. Empty or whitespace-only values are deliberate user inputs and do not trigger this guidance. `withConfig(...)` bypasses the holder; do not move system configuration guidance into `OpenAiAssertionEvaluator` or impose it on custom configurations.
- Integration tests extend `LlmIntegration`. A non-null configured URL selects that endpoint regardless of Docker availability. Only a null URL starts the lazily initialized Ollama container. The container uses its own `bespoke-minicheck` model and copies `SYSTEM` with model and URL overrides, preserving the resolved API key.
