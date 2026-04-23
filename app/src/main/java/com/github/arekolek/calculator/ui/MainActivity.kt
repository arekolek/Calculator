package com.github.arekolek.calculator.ui

import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.widget.AppCompatTextView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.widget.TextViewCompat

internal val NumberBackground = Color(0xFF455A64)
internal val OperatorBackground = Color(0xFFFF4081)

class MainActivity : ComponentActivity() {

    private val viewModel by viewModels<MainViewModel> { ViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val state by viewModel.state.collectAsState()
                CalculatorScreen(
                    state = state,
                    onKeyPress = viewModel::onButtonClick
                )
            }
        }
    }
}

@Composable
fun CalculatorScreen(
    state: UiState,
    onKeyPress: (KeyPress) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Expression display
        AutoSizeText(
            text = state.expression,
            maxTextSizeSp = 48,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp)
        )

        // Result display
        AutoSizeText(
            text = state.result,
            maxTextSizeSp = 36,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp)
        )

        // Buttons area: number pad (weight 3) + operator pad (weight 1)
        Row(modifier = Modifier
            .fillMaxWidth()
            .weight(4f)) {
            NumPad(Modifier
                .weight(3f)
                .fillMaxHeight(), onKeyPress)
            OpPad(Modifier
                .weight(1f)
                .fillMaxHeight(), onKeyPress)
        }
    }
}

@Composable
fun NumPad(modifier: Modifier = Modifier, onKeyPress: (KeyPress) -> Unit = {}) {
    Column(modifier = modifier.background(NumberBackground)) {
        Row(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            CalcButton("7", Modifier.weight(1f)) { onKeyPress(Character('7')) }
            CalcButton("8", Modifier.weight(1f)) { onKeyPress(Character('8')) }
            CalcButton("9", Modifier.weight(1f)) { onKeyPress(Character('9')) }
        }
        Row(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            CalcButton("4", Modifier.weight(1f)) { onKeyPress(Character('4')) }
            CalcButton("5", Modifier.weight(1f)) { onKeyPress(Character('5')) }
            CalcButton("6", Modifier.weight(1f)) { onKeyPress(Character('6')) }
        }
        Row(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            CalcButton("1", Modifier.weight(1f)) { onKeyPress(Character('1')) }
            CalcButton("2", Modifier.weight(1f)) { onKeyPress(Character('2')) }
            CalcButton("3", Modifier.weight(1f)) { onKeyPress(Character('3')) }
        }
        Row(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            CalcButton(".", Modifier.weight(1f)) { onKeyPress(Character('.')) }
            CalcButton("0", Modifier.weight(1f)) { onKeyPress(Character('0')) }
            CalcButton("⌫", Modifier.weight(1f)) { onKeyPress(Backspace) }
        }
    }
}

@Composable
fun OpPad(modifier: Modifier = Modifier, onKeyPress: (KeyPress) -> Unit = {}) {
    Column(modifier = modifier.background(OperatorBackground)) {
        Row(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            CalcButton("(", Modifier.weight(1f), Color.White) { onKeyPress(Character('(')) }
            CalcButton(")", Modifier.weight(1f), Color.White) { onKeyPress(Character(')')) }
        }
        CalcButton("÷", Modifier
            .weight(1f)
            .fillMaxWidth(), Color.White) { onKeyPress(Character('÷')) }
        CalcButton("×", Modifier
            .weight(1f)
            .fillMaxWidth(), Color.White) { onKeyPress(Character('×')) }
        CalcButton("−", Modifier
            .weight(1f)
            .fillMaxWidth(), Color.White) { onKeyPress(Character('−')) }
        CalcButton("+", Modifier
            .weight(1f)
            .fillMaxWidth(), Color.White) { onKeyPress(Character('+')) }
    }
}

@Composable
fun AutoSizeText(
    text: String,
    maxTextSizeSp: Int,
    modifier: Modifier = Modifier,
    color: Color = Color.Black
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            AppCompatTextView(context).apply {
                TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                    this, 12, maxTextSizeSp, 1, TypedValue.COMPLEX_UNIT_SP
                )
                gravity = Gravity.END or Gravity.CENTER_VERTICAL
                setTextColor(color.toArgb())
            }
        },
        update = { tv ->
            tv.text = text
        }
    )
}

@Composable
fun CalcButton(
    label: String,
    modifier: Modifier,
    textColor: Color = Color.White,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier.fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = textColor,
                fontSize = 28.sp
            )
        }
    }
}
