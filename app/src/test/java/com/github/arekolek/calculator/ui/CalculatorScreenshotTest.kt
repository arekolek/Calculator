package com.github.arekolek.calculator.ui

import androidx.compose.material3.MaterialTheme
import app.cash.paparazzi.Paparazzi
import io.kotest.core.spec.style.FunSpec
import io.kotest.extensions.paparazzi.PaparazziExtension

class CalculatorScreenshotTest : FunSpec({
    val paparazzi = Paparazzi()
    extension(PaparazziExtension(paparazzi))

    test("empty state") {
        paparazzi.snapshot {
            MaterialTheme {
                CalculatorScreen(state = UiState())
            }
        }
    }

    test("expression with result") {
        paparazzi.snapshot {
            MaterialTheme {
                CalculatorScreen(
                    state = UiState(
                        expression = "100×(20−7)+31×2×3×4+93",
                        result = "2137"
                    )
                )
            }
        }
    }

    test("long expression") {
        paparazzi.snapshot {
            MaterialTheme {
                CalculatorScreen(
                    state = UiState(
                        expression = "((3.9561÷(93.−(7.92105263285365+.59535255)))×26.818)−(4.3+(59.348093+77))",
                        result = "-139.3922907341"
                    )
                )
            }
        }
    }
})
