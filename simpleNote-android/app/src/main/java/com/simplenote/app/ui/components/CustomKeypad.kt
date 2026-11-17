package com.simplenote.app.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simplenote.app.ui.theme.BorderBeige
import com.simplenote.app.ui.theme.CardSurface
import com.simplenote.app.ui.theme.CharcoalInk
import com.simplenote.app.ui.theme.DangerRed
import com.simplenote.app.ui.theme.PaperBackground
import com.simplenote.app.ui.theme.TerracottaPrimary
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val MATH_OPERATORS = setOf('+', '-', '×', '÷', '*', '/')

fun formatRupiah(amount: Long): String {
    val symbols = DecimalFormatSymbols(Locale("id", "ID")).apply {
        groupingSeparator = '.'
    }
    val formatter = DecimalFormat("#,###", symbols)
    return "Rp " + formatter.format(amount)
}

fun formatCompactRupiah(amount: Long): String {
    return when {
        amount >= 1_000_000 -> {
            val millions = amount / 1_000_000.0
            String.format(Locale("id", "ID"), "%.1fjt", millions).replace(".0jt", "jt").replace(",0jt", "jt")
        }
        amount >= 1_000 -> {
            val thousands = amount / 1000
            "${thousands}rb"
        }
        else -> formatRupiah(amount)
    }
}

fun formatMiniCalendarAmount(amount: Long): String {
    return when {
        amount >= 1_000_000_000L -> {
            val b = amount / 1_000_000_000.0
            String.format(Locale("id", "ID"), "%.1fM", b).replace(".0M", "M").replace(",0M", "M")
        }
        amount >= 1_000_000L -> {
            val m = amount / 1_000_000.0
            String.format(Locale("id", "ID"), "%.1fjt", m).replace(".0jt", "jt").replace(",0jt", "jt")
        }
        amount >= 1_000L -> "${amount / 1000}rb"
        else -> amount.toString()
    }
}

fun hasMathOperator(expr: String): Boolean {
    return expr.any { it in MATH_OPERATORS }
}

fun evaluateMathExpression(expr: String): Long {
    val clean = expr.trim().dropLastWhile { it in MATH_OPERATORS }
    if (clean.isBlank()) return 0L

    val numbers = mutableListOf<Double>()
    val ops = mutableListOf<Char>()
    var currentNum = StringBuilder()

    for (ch in clean) {
        if (ch.isDigit()) {
            currentNum.append(ch)
        } else if (ch in MATH_OPERATORS) {
            if (currentNum.isNotEmpty()) {
                numbers.add(currentNum.toString().toDoubleOrNull() ?: 0.0)
                currentNum = StringBuilder()
                ops.add(ch)
            }
        }
    }
    if (currentNum.isNotEmpty()) {
        numbers.add(currentNum.toString().toDoubleOrNull() ?: 0.0)
    }
    if (numbers.isEmpty()) return 0L

    // MDAS Pass 1: Multiply / Divide
    val reducedNums = mutableListOf(numbers[0])
    val reducedOps = mutableListOf<Char>()
    for (i in ops.indices) {
        if (i + 1 >= numbers.size) break
        val op = ops[i]
        val nextVal = numbers[i + 1]
        if (op == '×' || op == '*' || op == '÷' || op == '/') {
            val prev = reducedNums.removeAt(reducedNums.lastIndex)
            val res = if (op == '×' || op == '*') {
                prev * nextVal
            } else {
                if (nextVal == 0.0) 0.0 else prev / nextVal
            }
            reducedNums.add(res)
        } else {
            reducedOps.add(op)
            reducedNums.add(nextVal)
        }
    }

    // MDAS Pass 2: Add / Subtract
    var total = reducedNums[0]
    for (i in reducedOps.indices) {
        if (i + 1 >= reducedNums.size) break
        val op = reducedOps[i]
        val nextVal = reducedNums[i + 1]
        total = if (op == '+') total + nextVal else total - nextVal
    }

    val rounded = Math.round(total)
    return if (rounded < 0L) 0L else rounded
}

fun formatMathExpression(expr: String): String {
    val symbols = DecimalFormatSymbols(Locale("id", "ID")).apply { groupingSeparator = '.' }
    val formatter = DecimalFormat("#,###", symbols)
    val sb = StringBuilder()
    var numToken = StringBuilder()

    fun flushNum() {
        if (numToken.isNotEmpty()) {
            val n = numToken.toString().toLongOrNull()
            sb.append(if (n != null) formatter.format(n) else numToken.toString())
            numToken = StringBuilder()
        }
    }

    for (ch in expr) {
        if (ch.isDigit()) {
            numToken.append(ch)
        } else if (ch in MATH_OPERATORS) {
            flushNum()
            sb.append(" ").append(ch).append(" ")
        }
    }
    flushNum()
    return sb.toString().trim()
}

@Composable
fun CustomNumericKeypad(
    currentAmountString: String,
    onAmountStringChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = TerracottaPrimary
) {
    val view = LocalView.current

    fun triggerHaptic() {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    fun getCurrentOperandSegment(s: String): String {
        val lastOpIdx = s.indexOfLast { it in MATH_OPERATORS }
        return if (lastOpIdx == -1) s else s.substring(lastOpIdx + 1)
    }

    fun handleKeyPress(key: String) {
        triggerHaptic()
        val lastChar = currentAmountString.lastOrNull()
        val endsWithOp = lastChar != null && lastChar in MATH_OPERATORS

        when (key) {
            "C" -> {
                if (currentAmountString.length > 1) {
                    onAmountStringChange(currentAmountString.dropLast(1))
                } else {
                    onAmountStringChange("0")
                }
            }
            "=", "CALC" -> {
                if (hasMathOperator(currentAmountString)) {
                    val result = evaluateMathExpression(currentAmountString)
                    onAmountStringChange(result.toString())
                }
            }
            "+", "-", "×", "÷" -> {
                if (currentAmountString == "0") return
                if (endsWithOp) {
                    onAmountStringChange(currentAmountString.dropLast(1) + key)
                } else if (currentAmountString.length < 40) {
                    onAmountStringChange(currentAmountString + key)
                }
            }
            "000" -> {
                val seg = getCurrentOperandSegment(currentAmountString)
                if (seg.isNotEmpty() && seg != "0" && seg.length <= 9 && currentAmountString.length < 40) {
                    onAmountStringChange(currentAmountString + "000")
                }
            }
            else -> {
                val seg = getCurrentOperandSegment(currentAmountString)
                if (seg == "0") {
                    val prefix = if (currentAmountString.length > 1) currentAmountString.dropLast(1) else ""
                    onAmountStringChange(prefix + key)
                } else if (seg.length < 11 && currentAmountString.length < 42) {
                    onAmountStringChange(currentAmountString + key)
                }
            }
        }
    }

    val rows = listOf(
        listOf("1", "2", "3", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("7", "8", "9", "-"),
        listOf("C", "0", "000", "+")
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        rows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                rowKeys.forEach { key ->
                    KeypadButton(
                        key = key,
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f),
                        onClick = { handleKeyPress(key) },
                        onLongClick = if (key == "C") {
                            {
                                triggerHaptic()
                                onAmountStringChange("0")
                            }
                        } else null
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KeypadButton(
    key: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val isOperator = key.length == 1 && key[0] in MATH_OPERATORS
    val isAction = key == "C" || key == "000" || isOperator
    val textColor = when {
        key == "C" -> DangerRed
        key == "000" || isOperator -> accentColor
        else -> CharcoalInk
    }
    val bgColor = when {
        isOperator -> accentColor.copy(alpha = 0.09f)
        isAction -> PaperBackground
        else -> CardSurface
    }

    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                width = 0.8.dp,
                color = if (isOperator) accentColor.copy(alpha = 0.25f) else BorderBeige.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp)
            )
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = key,
            fontSize = when {
                key == "000" -> 17.sp
                isOperator -> 22.sp
                else -> 22.sp
            },
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
