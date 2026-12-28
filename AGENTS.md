# AGENTS.md — Calculator Android App

## Architecture Overview

Single-Activity Android calculator: **MVVM + Jetpack Compose + Coroutines**.

```
UI (MainActivity + Compose)
  └── CalculatorScreen             — Composable functions collecting StateFlow
        └── MainViewModel          — Coroutines + StateFlow<UiState>
              └── Evaluator        — orchestrates the math pipeline (no Android deps)
                    ├── Tokenizer          — raw string → List<Token>
                    ├── NotationConverter  — infix tokens → postfix (Shunting-yard)
                    └── PostfixEvaluator   — postfix tokens → BigDecimal result
```

- `UiState(expression: String, result: String)` is the single source of UI truth, exposed as `StateFlow<UiState>`.
- All key input is the sealed class `KeyPress` (`Backspace` | `Character`).
- All arithmetic uses `BigDecimal`; result truncated to 15 significant digits in `MainViewModel.format()`.

## Key Files

| Path | Purpose |
|------|---------|
| `app/src/main/java/…/ui/MainActivity.kt` | Compose Activity; `AutoSizeText` uses `AndroidView` + `AppCompatTextView` for auto-sizing |
| `app/src/main/java/…/ui/MainViewModel.kt` | StateFlow state management, expression normalization, result formatting |
| `app/src/main/java/…/math/Evaluator.kt` | Math pipeline; wraps exceptions as `ExpressionEvaluationException` |
| `app/src/main/java/…/ui/ViewModelFactory.kt` | Manual DI (no Hilt/Dagger) |
| `app/src/test/…/ui/CalculatorScreenshotTest.kt` | Paparazzi snapshot tests (JUnit 4 `@Rule`) |
| `app/src/test/snapshots/images/` | Golden snapshot PNGs for Paparazzi verification |

## Developer Workflows

```bash
./gradlew test                    # Run all unit tests (JVM only)
./gradlew recordPaparazziDebug    # Record new golden snapshots
./gradlew verifyPaparazziDebug    # Verify UI against golden snapshots
./gradlew assembleDebug           # Build debug APK
./gradlew bundleRelease           # Build release bundle (requires keystore.properties)
```

- **Pull requests**: GitHub Actions runs `:app:testDebugUnitTest` on every pull request (`.github/workflows/pr-check.yml`), without secrets.

- **Java 21 required** — `java.toolchain.languageVersion = 21` in `app/build.gradle`. Ensure `JAVA_HOME` points to JDK 21 (e.g. via sdkman).
- AGP 9.2.0, Gradle 9.4.1, Kotlin 2.3.21, Compose BOM `2026.04.01`, Paparazzi `2.0.0-alpha04`.
- `minSdk 26`, `targetSdk / compileSdk 36` (edge-to-edge enforced).
- Signing config read from `keystore.properties` (gitignored); release builds skip signing if absent.

## Conventions & Patterns

- **Expression normalization**: UI uses Unicode (`−`, `×`, `÷`). `MainViewModel.normalize()` maps to ASCII before `Evaluator`.
- **Auto-sizing text**: Expression and result displays use `AndroidView` wrapping `AppCompatTextView` with `TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration` (12sp–48sp/36sp). Pure Compose `TextAutoSize` was insufficient.
- **Edge-to-edge**: `enableEdgeToEdge()` + `WindowInsets.safeDrawing` padding on the root `Column`.
- **Button ripple**: Buttons use `Modifier.clip(CircleShape).clickable()` for circular Material ripple.
- **No DI framework**: `ViewModelFactory` manually constructs the dependency graph.
- **Unary negation out of scope**: `@Ignore` in `EvaluatorIntegrationTest`.

## Testing Patterns

- **Paparazzi snapshot tests** use **JUnit 4** (`@get:Rule val paparazzi = Paparazzi()`) — Paparazzi is a JUnit 4 `TestRule`.
- **Paparazzi workaround**: `reports.html.required = false` and `reports.junitXml.outputPerTestCase = false` in `testOptions` to avoid `TestResultsProvider.hasOutput` crash with Gradle 9.4.1.
- Math test helpers in `Tokens.kt` / `Assert.kt` — `"2 + 2".tokens` extension, `shouldEqualInt` assertion.
- `EvaluatorTest` mocks sub-components; `EvaluatorIntegrationTest` uses real implementations.
- `MainViewModelTest` uses `runTest` + `UnconfinedTestDispatcher` with `Dispatchers.setMain`/`resetMain`.
- Test libraries: Kluent, AssertJ, Mockito-Kotlin 2, `mockito-inline` 5.x, `kotlinx-coroutines-test`.
