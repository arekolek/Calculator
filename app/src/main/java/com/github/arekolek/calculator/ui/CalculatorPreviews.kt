package com.github.arekolek.calculator.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun CalculatorEmptyPreview() {
    MaterialTheme {
        CalculatorScreen(state = UiState())
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun CalculatorWithExpressionPreview() {
    MaterialTheme {
        CalculatorScreen(
            state = UiState(
                expression = "100×(20−7)+31×2×3×4+93",
                result = "2137"
            )
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun CalculatorLongExpressionPreview() {
    MaterialTheme {
        CalculatorScreen(
            state = UiState(
                expression = "((3.9561÷(93.−(7.92105263285365+.59535255)))×26.818)−(4.3+(59.348093+77))",
                result = "-139.3922907341"
            )
        )
    }
}

