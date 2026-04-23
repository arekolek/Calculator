package com.github.arekolek.calculator.ui

import com.github.arekolek.calculator.math.Evaluator
import com.github.arekolek.calculator.math.ExpressionEvaluationException
import com.nhaarman.mockitokotlin2.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner.StrictStubs::class)
class MainViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private val evaluator: Evaluator = mock {
        on { evaluate("2") } doReturn 2.toBigDecimal()
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addition() = runTest {
        stubbing(evaluator) {
            on { evaluate("2+") } doThrow ExpressionEvaluationException()
            on { evaluate("2+2") } doReturn 4.toBigDecimal()
        }

        val model = MainViewModel(evaluator)
        val states = mutableListOf<UiState>()
        val job = launch(testDispatcher) { model.state.collect { states.add(it) } }

        model.onButtonClick(Character('2'))
        model.onButtonClick(Character('+'))
        model.onButtonClick(Character('2'))

        job.cancel()

        assert(states.contains(UiState("2", "2")))
        assert(states.contains(UiState("2+", "2")))
        assert(states.contains(UiState("2+2", "4")))
    }

    @Test
    fun `result should clear after expression is cleared`() = runTest {
        stubbing(evaluator) {
            on { evaluate("") } doThrow ExpressionEvaluationException()
        }

        val model = MainViewModel(evaluator)
        val states = mutableListOf<UiState>()
        val job = launch(testDispatcher) { model.state.collect { states.add(it) } }

        model.onButtonClick(Character('2'))
        model.onButtonClick(Backspace)

        job.cancel()

        assert(states.contains(UiState("2", "2")))
        assert(states.contains(UiState("", "")))
    }

    @Test
    fun `limit precision of decimals less than one`() = runTest {
        given(evaluator.evaluate("1"))
            .willReturn(0.592452830188679245283018867924528301886792452830188679245.toBigDecimal())

        val model = MainViewModel(evaluator)
        val states = mutableListOf<UiState>()
        val job = launch(testDispatcher) { model.state.collect { states.add(it) } }

        model.onButtonClick(Character('1'))

        job.cancel()

        assert(states.contains(UiState("1", "0.5924528301886")))
    }

    @Test
    fun `limit precision of numbers larger than one`() = runTest {
        given(evaluator.evaluate(any()))
            .willReturn(666666.6666666666666666666666666666666666666666666666666666.toBigDecimal())

        val model = MainViewModel(evaluator)
        val states = mutableListOf<UiState>()
        val job = launch(testDispatcher) { model.state.collect { states.add(it) } }

        model.onButtonClick(Character('1'))

        job.cancel()

        assert(states.contains(UiState("1", "666666.66666666")))
    }

    @Test
    fun `precision limit should apply to decimal part only`() = runTest {
        given(evaluator.evaluate(any()))
            .willReturn("100000000000000000000000".toBigDecimal())

        val model = MainViewModel(evaluator)
        val states = mutableListOf<UiState>()
        val job = launch(testDispatcher) { model.state.collect { states.add(it) } }

        model.onButtonClick(Character('1'))

        job.cancel()

        assert(states.contains(UiState("1", "100000000000000000000000")))
    }

}
