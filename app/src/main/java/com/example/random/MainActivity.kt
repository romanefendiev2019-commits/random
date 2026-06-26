package com.example.random

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.random.ui.theme.RandomTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RandomTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    GeneratorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun GeneratorScreen(modifier: Modifier = Modifier) {
    var countText by remember { mutableStateOf("") }
    var minText by remember { mutableStateOf("") }
    var maxText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var resultNumbers by remember { mutableStateOf<List<Int>>(emptyList()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Генератор уникальных чисел", fontSize = 20.sp)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = countText,
            onValueChange = { countText = it },
            label = { Text("Количество чисел (1–10000)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = minText,
                onValueChange = { minText = it },
                label = { Text("Минимум") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = maxText,
                onValueChange = { maxText = it },
                label = { Text("Максимум") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val result = onGenerateClick(countText, minText, maxText)
                when (result) {
                    is GenerateResult.Success -> {
                        errorMessage = ""
                        resultNumbers = result.numbers
                    }
                    is GenerateResult.Failure -> {
                        errorMessage = result.message
                        resultNumbers = emptyList()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Сгенерировать")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (errorMessage.isNotEmpty()) {
            Text(text = errorMessage, color = Color.Red, fontSize = 14.sp)
        }

        if (resultNumbers.isNotEmpty()) {
            Text(
                text = "Сгенерировано ${resultNumbers.size} чисел:",
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = resultNumbers.joinToString(", "),
                fontSize = 14.sp
            )
        }
    }
}

fun onGenerateClick(countText: String, minText: String, maxText: String): GenerateResult {
    return when (val validation = NumberGenerator.validateInputs(countText, minText, maxText)) {
        is ValidationResult.Error -> GenerateResult.Failure(validation.message)
        is ValidationResult.Ok -> {
            val numbers = NumberGenerator.generate(validation.count, validation.min, validation.max)
            GenerateResult.Success(numbers)
        }
    }
}

sealed class GenerateResult {
    data class Success(val numbers: List<Int>) : GenerateResult()
    data class Failure(val message: String) : GenerateResult()
}
