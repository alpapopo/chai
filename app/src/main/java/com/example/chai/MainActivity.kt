package com.example.chai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.round

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TipCalculatorScreen()
        }
    }
}

@Composable
fun TipCalculatorScreen() {
    // Поля для ввода
    var billText by remember { mutableStateOf("") }
    var tipText by remember { mutableStateOf("15") }
    var peopleText by remember { mutableStateOf("1") }

    // Способ округления: 0 = вниз, 1 = вверх, 2 = ближайшее
    var roundingMode by remember { mutableIntStateOf(2) }

    // Результаты
    var tipAmount by remember { mutableStateOf("") }
    var totalAmount by remember { mutableStateOf("") }
    var perPerson by remember { mutableStateOf("") }

    // Сообщение об ошибке
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(text = "Калькулятор чаевых", fontSize = 22.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // Поле: сумма счёта
        OutlinedTextField(
            value = billText,
            onValueChange = { billText = it },
            label = { Text("Сумма счёта") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Поле: процент чаевых
        OutlinedTextField(
            value = tipText,
            onValueChange = { tipText = it },
            label = { Text("Процент чаевых (5–30), по умолчанию 15") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Поле: количество человек
        OutlinedTextField(
            value = peopleText,
            onValueChange = { peopleText = it },
            label = { Text("Количество человек (1–20), по умолчанию 1") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Выбор способа округления
        Text(text = "Округление чаевых:")

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = roundingMode == 0,
                onClick = { roundingMode = 0 }
            )
            Text("В меньшую сторону")
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = roundingMode == 1,
                onClick = { roundingMode = 1 }
            )
            Text("В большую сторону")
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = roundingMode == 2,
                onClick = { roundingMode = 2 }
            )
            Text("До ближайшего целого")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Кнопка расчёта
        Button(
            onClick = {
                // Сброс предыдущих результатов
                errorMessage = ""
                tipAmount = ""
                totalAmount = ""
                perPerson = ""

                // Проверяем сумму счёта
                val bill = billText.trim().replace(",", ".").toDoubleOrNull()
                if (bill == null) {
                    errorMessage = "Ошибка: введите сумму счёта (число)"
                    return@Button
                }
                if (bill < 0) {
                    errorMessage = "Ошибка: сумма счёта не может быть отрицательной"
                    return@Button
                }

                // Проверяем процент чаевых (если пустое — используем 15)
                val tipPercent: Int
                if (tipText.trim().isEmpty()) {
                    tipPercent = 15
                } else {
                    val tipVal = tipText.trim().toIntOrNull()
                    if (tipVal == null) {
                        errorMessage = "Ошибка: процент чаевых должен быть целым числом"
                        return@Button
                    }
                    if (tipVal < 5 || tipVal > 30) {
                        errorMessage = "Ошибка: процент чаевых должен быть от 5 до 30"
                        return@Button
                    }
                    tipPercent = tipVal
                }

                // Проверяем количество человек (если пустое — используем 1)
                val people: Int
                if (peopleText.trim().isEmpty()) {
                    people = 1
                } else {
                    val peopleVal = peopleText.trim().toIntOrNull()
                    if (peopleVal == null) {
                        errorMessage = "Ошибка: количество человек должно быть целым числом"
                        return@Button
                    }
                    if (peopleVal < 1 || peopleVal > 20) {
                        errorMessage = "Ошибка: количество человек должно быть от 1 до 20"
                        return@Button
                    }
                    people = peopleVal
                }

                // Считаем чаевые до округления
                val tipRaw = bill * tipPercent / 100.0

                // Применяем выбранное округление
                val tipRounded: Double = when (roundingMode) {
                    0 -> floor(tipRaw)
                    1 -> ceil(tipRaw)
                    else -> round(tipRaw).toDouble()
                }

                val total = bill + tipRounded
                val perPersonAmount = total / people

                tipAmount = String.format("%.2f", tipRounded)
                totalAmount = String.format("%.2f", total)
                perPerson = String.format("%.2f", perPersonAmount)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Рассчитать")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Вывод ошибки
        if (errorMessage.isNotEmpty()) {
            Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
        }

        // Вывод результатов
        if (tipAmount.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Сумма чаевых: $tipAmount")
            Text(text = "Общая сумма: $totalAmount")
            Text(text = "На каждого человека: $perPerson")
        }
    }
}
