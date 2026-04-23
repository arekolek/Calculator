package io.kotest.extensions.paparazzi

import app.cash.paparazzi.Paparazzi
import io.kotest.core.listeners.TestListener
import io.kotest.core.test.TestCase
import io.kotest.engine.test.TestResult
import org.junit.runner.Description
import org.junit.runners.model.Statement

class PaparazziExtension(
    val paparazzi: Paparazzi,
) : TestListener {

    override suspend fun beforeTest(testCase: TestCase) {
        val description = testCase.junit4Description
        paparazzi
            .apply(NoopJunitStatement, description)
            .evaluate()
        paparazzi.prepare(description)
    }

    override suspend fun afterTest(testCase: TestCase, result: TestResult) {
        paparazzi.close()
    }
}

private object NoopJunitStatement : Statement() {
    override fun evaluate() = Unit
}

private val TestCase.junit4Description: Description
    get() = Description.createTestDescription(descriptor.parent.id.value, name.name)
