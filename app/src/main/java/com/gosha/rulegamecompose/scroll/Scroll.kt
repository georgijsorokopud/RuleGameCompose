
package com.gosha.rulegamecompose.scroll

import android.util.Log
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.gosha.rulegamecompose.utils.ValueList
import kotlin.math.roundToInt

 @Composable
fun Scroll(): ScrollState {
    var rotationValue by remember { mutableStateOf(0f) }
    val bet = remember { mutableStateListOf<String>() }
    var number by remember { mutableStateOf(0) }
    var winLose by remember { mutableStateOf("") }
    var winLoseColor by remember { mutableStateOf(Color.White) }
    var chips by remember { mutableStateOf(1000) }
    var currentBet by remember { mutableStateOf(50) } // Начальная ставка 50

    val angle: Float by animateFloatAsState(
        targetValue = rotationValue,
        animationSpec = tween(durationMillis = 2000),
        label = "",
        finishedListener = { finalValue ->
            handWheelStop(
                finalValue = finalValue,
                bet = bet,
                currentBet = currentBet, // Передаем текущую ставку
                onNumberChanged = { number = it },
                onResultChanged = { result, color ->
                    winLose = result
                    winLoseColor = color
                    if (result == "Победа") {
                        chips += currentBet
                    } else if (result == "Поражение") {
                        chips -= currentBet
                    }
                }
            )
        }
    )

    return ScrollState(
        rotationValue = rotationValue,
        bet = bet,
        number = number,
        winLose = winLose,
        winLoseColor = winLoseColor,
        angle = angle,
        chips = chips,
        currentBet = currentBet,
        setRotationValue = { rotationValue = it },
        setWinLose = { winLose = it },
        clearBet = { bet.clear() },
        setCurrentBet = { newBet -> currentBet = newBet } // Функция обновления ставки
    )
}

fun handWheelStop(
    finalValue: Float,
    bet: MutableList<String>,
    currentBet: Int,
    onNumberChanged: (Int) -> Unit,
    onResultChanged: (String, Color) -> Unit
) {
    val index = ((360 - (finalValue % 360)) / (360f / ValueList.list.size)).roundToInt()

    val newNumber = if (index in ValueList.list.indices) {
        ValueList.list[index]
    } else {
        Log.e("Scroll", "Invalid index: $index")
        0
    }
    onNumberChanged(newNumber)

    val color = if (index in ValueList.colors.indices) {
        ValueList.colors[index]
    } else {
        Log.e("Scroll", "Invalid color index: $index")
        Color.Green
    }

    when {
        bet.isEmpty() -> onResultChanged("", Color.White)
        color == Color.Black && bet.contains("Черное") ->
            onResultChanged("Победа", Color(0xFF44DA43))
        color == Color.Red && bet.contains("Красное") ->
            onResultChanged("Победа", Color(0xFF44DA43))
        color == Color.Green && bet.contains("Зеленое") ->
            onResultChanged("Победа", Color(0xFF44DA43))
        else -> onResultChanged("Поражение", Color(0xFFDA4343))
    }
}

data class ScrollState(
    var rotationValue: Float,
    val bet: MutableList<String>,
    var number: Int,
    var winLose: String,
    var winLoseColor: Color,
    val angle: Float,
    var chips: Int,
    var currentBet: Int, // Оставляем как var
    val setRotationValue: (Float) -> Unit,
    val setWinLose: (String) -> Unit,
    val clearBet: () -> Unit,
    val setCurrentBet: (Int) -> Unit // Добавляем функцию для изменения ставки
)

