package com.gosha.rulegamecompose.ruleScreen

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gosha.rulegamecompose.R
import com.gosha.rulegamecompose.Table.getCellFromOffsetLow
import com.gosha.rulegamecompose.Table.getCellFromOffsetTop
import com.gosha.rulegamecompose.Table.handleCellClickLow
import com.gosha.rulegamecompose.Table.handleCellClickTop
import com.gosha.rulegamecompose.scroll.ScrollState
import com.gosha.rulegamecompose.utils.ValueList

@Composable
fun RuleScreen(scrollState: ScrollState) {
    val bitmapLow = BitmapFactory.decodeResource(LocalContext.current.resources, R.drawable.table_low)
        .asImageBitmap()

    val bitmapTop = BitmapFactory.decodeResource(LocalContext.current.resources, R.drawable.table_top)
        .asImageBitmap()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Отображение выпавшего числа
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .wrapContentWidth(),
            text = "Выпало: ${scrollState.number}",
            fontWeight = FontWeight.Bold,
            fontSize = 35.sp,
            color = if (scrollState.number in ValueList.list) {
                ValueList.colors[ValueList.list.indexOf(scrollState.number)]
            } else {
                Color.White
            }
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp), // 16dp от правого края
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "Фишки:",
                fontSize = 18.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 8.dp) // 8dp между текстами
            )
            Text(
                text = "${scrollState.chips}", // Используем актуальное значение фишек
                fontSize = 18.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }

        // Рулетка с указателем
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(top = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.rule),
                contentDescription = "Rule",
                modifier = Modifier
                    .size(300.dp)
                    .rotate(scrollState.angle)
            )
            Image(
                painter = painterResource(R.drawable.pointer),
                contentDescription = "Pointer",
                modifier = Modifier.size(300.dp)
            )
        }

        // Блок с управлением ставкой и информацией
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            // Строка с управлением ставкой
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Текущая ставка:",
                    fontSize = 18.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            if (scrollState.currentBet > 10) {
                                scrollState.setCurrentBet(scrollState.currentBet - 10)
                            }
                        },
                        enabled = scrollState.currentBet > 10,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = if (scrollState.currentBet > 10) Color.Red else Color.Gray
                        )
                    ) {
                        Icon(
                            painter = painterResource(android.R.drawable.arrow_down_float),
                            contentDescription = "Уменьшить ставку",
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = "${scrollState.currentBet}",
                        fontSize = 20.sp,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 8.dp),
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(
                        onClick = {
                            if (scrollState.currentBet < 500) {
                                scrollState.setCurrentBet(scrollState.currentBet + 10)
                            }
                        },
                        enabled = scrollState.currentBet < 500,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = if (scrollState.currentBet < 500) Color.Green else Color.Gray
                        )
                    ) {
                        Icon(
                            painter = painterResource(android.R.drawable.arrow_up_float),
                            contentDescription = "Увеличить ставку",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Информация о ставках
            Text(
                text = "Вы поставили на: ",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp),
                fontSize = 20.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = scrollState.bet.joinToString(", "),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp),
                fontSize = 18.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = scrollState.winLose,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp),
                fontSize = 18.sp,
                color = scrollState.winLoseColor,
                fontWeight = FontWeight.Bold,
            )
        }

        // Игровые столы
        Image(
            bitmap = bitmapTop,
            contentDescription = "Top table",
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        getCellFromOffsetTop(offset.x, offset.y, bitmapTop.width, bitmapTop.height)
                            .also { cell -> handleCellClickTop(cell) }
                    }
                }
                .wrapContentSize(align = Alignment.Center)
        )

        Image(
            bitmap = bitmapLow,
            contentDescription = "Low table",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 25.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        getCellFromOffsetLow(offset.x, offset.y, bitmapLow.width, bitmapLow.height)
                            .also { cell -> handleCellClickLow(cell, scrollState.bet) }
                    }
                }
                .wrapContentSize(align = Alignment.Center)
        )

        // Кнопки управления
        Button(
            onClick = {
                scrollState.clearBet()
                scrollState.setWinLose("")
            },
            colors = ButtonDefaults.buttonColors(Color(0xFFB22222)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Text("Сбросить ставку", color = Color.White)
        }

        Button(
            onClick = {
                scrollState.setRotationValue((720..1440).random().toFloat() + scrollState.angle)
            },
            colors = ButtonDefaults.buttonColors(Color(0xFFB22222)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
        ) {
            Text("Крутить", color = Color.White)
        }
    }
}