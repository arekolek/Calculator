package com.github.arekolek.calculator.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.arekolek.calculator.math.Evaluator
import com.github.arekolek.calculator.math.ExpressionEvaluationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.min

class MainViewModel(
    private val evaluator: Evaluator
) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    fun onButtonClick(key: KeyPress) {
        viewModelScope.launch {
            val currentState = _state.value
            val expression = when (key) {
                is Backspace -> currentState.expression.dropLast(1)
                is Character -> currentState.expression + key.value
            }
            val result = try {
                evaluator.evaluate(expression.normalize()).format()
            } catch (e: ExpressionEvaluationException) {
                currentState.result.takeUnless { expression.isEmpty() }.orEmpty()
            }
            _state.value = UiState(expression, result)
        }
    }

    private fun BigDecimal.format(length: Int = 15): String {
        val wholeDigits = precision() - scale()
        val maxScale = if (wholeDigits == 0) length - 2 else length - wholeDigits - 1
        val scale = min(scale(), maxScale)
        return setScale(scale, RoundingMode.DOWN).toPlainString()
    }

    private fun String.normalize(): String {
        return replace('−', '-')
            .replace('×', '*')
            .replace('÷', '/')
    }


}
