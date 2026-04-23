# AGENTS.md — Calculator Android App

## Architecture Overview

The app is a single-Activity Android calculator using **MVVM + Jetpack Compose + Coroutines**.

```
UI (MainActivity + Compose)
  └── CalculatorUI              — Composable functions collecting StateFlow
        └── MainViewModel          — Coroutines + StateFlow<UiState>
              └── Evaluator        — orchestrates the math pipeline (no Android deps)
                    ├── Tokenizer          — raw string → List<Token>
                    ├── NotationConverter  — infix tokens → postfix (Shunting-yard)
                    └── PostfixEvaluator   — postfix tokens → BigDecimal result
```

- `UiState(expression: String, result: String)` is the single source of UI truth, exposed as `StateFlow<UiState>`.
- All key input is modelled as the sealed class `KeyPress` (`Backspace` | `Character`).
- Evaluation runs on `viewModelScope` (default Dispatcher.Main + default dispatcher pool).
- All arithmetic uses `BigDecimal` for precision; result is truncated (not rounded) to 15 significant digits in `MainViewModel.format()`.

## Key Files

| Path | Purpose |
|------|---------|
| `app/src/main/java/…/ui/MainActivity.kt` | Compose Activity with `CalculatorUI` root composable |
| `app/src/main/java/…/ui/MainViewModel.kt` | StateFlow-based state management, expression normalization, result formatting |
| `app/src/main/java/…/math/Evaluator.kt` | Composes math pipeline; wraps all exceptions as `ExpressionEvaluationException` |
| `app/src/main/java/…/ui/ViewModelFactory.kt` | Manual DI wiring (no Hilt/Dagger) |
| `app/src/test/…/math/EvaluatorIntegrationTest.kt` | Full pipeline integration tests |
| `app/src/test/…/ui/MainViewModelTest.kt` | ViewModel tests using `runTest` + `UnconfinedTestDispatcher` |

## Developer Workflows

```bash
# Run all unit tests (JVM only)
./gradlew test

# Build debug APK
./gradlew assembleDebug

# Build release bundle (requires keystore.properties)
./gradlew bundleRelease
```

- Signing config is read from `keystore.properties` (gitignored). Release builds silently skip signing if the file is absent.
- `minSdk 26`, `targetSdk / compileSdk 35`.
- Kotlin 2.0.21, AGP 8.5.0, Compose BOM `2024.09.00`, `kotlin.plugin.compose` Gradle plugin.

## Conventions & Patterns

- **Expression normalization**: The UI uses special Unicode chars (`−` for minus, `×` for `*`, `÷` for `/`). `MainViewModel.normalize()` maps these to ASCII before passing to `Evaluator`.
- **Error handling in ViewModel**: If evaluation throws `ExpressionEvaluationException`, the previous result is preserved while the expression is non-empty; result clears only when expression is empty.
- **No DI framework**: `ViewModelFactory` manually constructs `Evaluator(Tokenizer(), NotationConverter(), PostfixEvaluator())`.
- **UI as pure function of state**: All Compose composables are stateless and driven by `collectAsState()` from ViewModel's `StateFlow`.
- **Unary negation is explicitly out of scope**: marked `@Ignore("Not part of the requirements")` in `EvaluatorIntegrationTest`.

## Testing Patterns

- Unit tests for math components use `Tokens.kt` / `Assert.kt` test helpers — `"2 + 2".tokens` extension and `shouldEqualInt` custom assertion.
- `EvaluatorTest` mocks all three math sub-components; `EvaluatorIntegrationTest` uses real implementations.
- `MainViewModelTest` uses `runTest` + `UnconfinedTestDispatcher` with `Dispatchers.setMain`/`resetMain` to test `viewModelScope` coroutines; collects `StateFlow` emissions via `launch`.
- Test libraries: Kluent, AssertJ, Mockito-Kotlin 2, `mockito-inline` 5.x, `kotlinx-coroutines-test`.
