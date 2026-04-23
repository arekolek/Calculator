package com.github.arekolek.calculator.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NumberBackground = Color(0xFF455A64)
private val OperatorBackground = Color(0xFFFF4081)

class MainActivity : ComponentActivity() {

    private val viewModel by viewModels<MainViewModel> { ViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CalculatorUI(viewModel)
            }
        }
    }
}

@Composable
fun CalculatorUI(viewModel: MainViewModel) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Expression display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = state.expression,
                fontSize = 48.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Result display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = state.result,
                fontSize = 36.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Buttons area: number pad (weight 3) + operator pad (weight 1)
        Row(modifier = Modifier.fillMaxWidth().weight(4f)) {
            NumPad(viewModel, Modifier.weight(3f).fillMaxHeight())
            OpPad(viewModel, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
fun NumPad(vm: MainViewModel, modifier: Modifier) {
    Column(modifier = modifier.background(NumberBackground)) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CalcButton("7", Modifier.weight(1f)) { vm.onButtonClick(Character('7')) }
            CalcButton("8", Modifier.weight(1f)) { vm.onButtonClick(Character('8')) }
            CalcButton("9", Modifier.weight(1f)) { vm.onButtonClick(Character('9')) }
        }
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CalcButton("4", Modifier.weight(1f)) { vm.onButtonClick(Character('4')) }
            CalcButton("5", Modifier.weight(1f)) { vm.onButtonClick(Character('5')) }
            CalcButton("6", Modifier.weight(1f)) { vm.onButtonClick(Character('6')) }
        }
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CalcButton("1", Modifier.weight(1f)) { vm.onButtonClick(Character('1')) }
            CalcButton("2", Modifier.weight(1f)) { vm.onButtonClick(Character('2')) }
            CalcButton("3", Modifier.weight(1f)) { vm.onButtonClick(Character('3')) }
        }
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CalcButton(".", Modifier.weight(1f)) { vm.onButtonClick(Character('.')) }
            CalcButton("0", Modifier.weight(1f)) { vm.onButtonClick(Character('0')) }
            CalcButton("⌫", Modifier.weight(1f)) { vm.onButtonClick(Backspace) }
        }
    }
}

@Composable
fun OpPad(vm: MainViewModel, modifier: Modifier) {
    Column(modifier = modifier.background(OperatorBackground)) {
        // Parentheses share one row
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CalcButton("(", Modifier.weight(1f), Color.White) { vm.onButtonClick(Character('(')) }
            CalcButton(")", Modifier.weight(1f), Color.White) { vm.onButtonClick(Character(')')) }
        }
        CalcButton("÷", Modifier.weight(1f).fillMaxWidth(), Color.White) { vm.onButtonClick(Character('÷')) }
        CalcButton("×", Modifier.weight(1f).fillMaxWidth(), Color.White) { vm.onButtonClick(Character('×')) }
        CalcButton("−", Modifier.weight(1f).fillMaxWidth(), Color.White) { vm.onButtonClick(Character('−')) }
        CalcButton("+", Modifier.weight(1f).fillMaxWidth(), Color.White) { vm.onButtonClick(Character('+')) }
    }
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
