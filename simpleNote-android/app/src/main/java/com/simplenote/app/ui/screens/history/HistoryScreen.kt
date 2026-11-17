package com.simplenote.app.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simplenote.app.AppSection
import com.simplenote.app.data.model.CategoryEntity
import com.simplenote.app.data.model.ExpenseEntity
import com.simplenote.app.ui.components.AppIcon
import com.simplenote.app.ui.components.formatMiniCalendarAmount
import com.simplenote.app.ui.components.formatRupiah
import com.simplenote.app.ui.screens.today.ExpenseRowCard
import com.simplenote.app.ui.theme.BorderBeige
import com.simplenote.app.ui.theme.CardSurface
import com.simplenote.app.ui.theme.CharcoalInk
import com.simplenote.app.ui.theme.EmeraldPrimary
import com.simplenote.app.ui.theme.PaperBackground
import com.simplenote.app.ui.theme.StoneMuted
import com.simplenote.app.ui.theme.TerracottaPrimary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    expenses: List<ExpenseEntity>,
    categories: List<CategoryEntity>,
    onExpenseClick: (ExpenseEntity) -> Unit,
    activeSection: AppSection = AppSection.EXPENSE,
    onAddExpenseForDate: (Date) -> Unit = {},
    onAddIncomeForDate: (Date) -> Unit = {}
) {
    var historyMonth by remember { mutableStateOf(Date()) }
    var selectedDay by remember { mutableStateOf<Int?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf<CategoryEntity?>(null) }
    var isCalendarExpanded by remember { mutableStateOf(true) }

    val isIncome = activeSection == AppSection.INCOME
    val activeAccent = if (isIncome) EmeraldPrimary else TerracottaPrimary

    val cal = Calendar.getInstance().apply { time = historyMonth }
    val monthYearText = remember(historyMonth) {
        val sdf = SimpleDateFormat("MMMM yyyy", Locale("id", "ID"))
        sdf.format(historyMonth)
    }

    val todayCal = Calendar.getInstance()
    val isCurrentMonth = todayCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
            todayCal.get(Calendar.MONTH) == cal.get(Calendar.MONTH)
    val isFutureMonth = (cal.get(Calendar.YEAR) > todayCal.get(Calendar.YEAR)) ||
            (cal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) && cal.get(Calendar.MONTH) > todayCal.get(Calendar.MONTH))
    val currentDay = todayCal.get(Calendar.DAY_OF_MONTH)

    val firstDayOffset = remember(historyMonth) {
        val c = Calendar.getInstance().apply {
            time = historyMonth
            set(Calendar.DAY_OF_MONTH, 1)
        }
        c.get(Calendar.DAY_OF_WEEK) - 1
    }

    val daysInMonth = remember(historyMonth) {
        val c = Calendar.getInstance().apply { time = historyMonth }
        c.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val dailyTotals = remember(expenses, historyMonth, activeSection) {
        val targetYear = cal.get(Calendar.YEAR)
        val targetMonth = cal.get(Calendar.MONTH)
        val map = mutableMapOf<Int, Long>()
        expenses.forEach { exp ->
            val matchesType = if (isIncome) exp.type == "income" else exp.type != "income"
            if (matchesType) {
                val d = exp.parsedDate()
                if (d != null) {
                    val c = Calendar.getInstance().apply { time = d }
                    if (c.get(Calendar.YEAR) == targetYear && c.get(Calendar.MONTH) == targetMonth) {
                        val day = c.get(Calendar.DAY_OF_MONTH)
                        map[day] = (map[day] ?: 0L) + exp.amount
                    }
                }
            }
        }
        map
    }

    val filteredExpenses = remember(expenses, historyMonth, searchQuery, selectedCategoryFilter, selectedDay, activeSection) {
        val targetYear = cal.get(Calendar.YEAR)
        val targetMonth = cal.get(Calendar.MONTH)

        expenses.filter { exp ->
            val matchesType = if (isIncome) exp.type == "income" else exp.type != "income"
            if (matchesType) {
                val d = exp.parsedDate()
                if (d != null) {
                    val c = Calendar.getInstance().apply { time = d }
                    val inMonth = c.get(Calendar.YEAR) == targetYear && c.get(Calendar.MONTH) == targetMonth
                    val matchesDay = selectedDay == null || c.get(Calendar.DAY_OF_MONTH) == selectedDay
                    val matchesSearch = searchQuery.isBlank() ||
                            exp.note.contains(searchQuery, ignoreCase = true) ||
                            exp.categoryName.contains(searchQuery, ignoreCase = true)
                    val matchesCat = selectedCategoryFilter == null || exp.categoryId == selectedCategoryFilter?.id

                    inMonth && matchesDay && matchesSearch && matchesCat
                } else false
            } else false
        }
    }

    val dayTotalSum = remember(filteredExpenses) { filteredExpenses.sumOf { it.amount } }

    val relevantCategories = remember(categories, activeSection) {
        categories.filter { if (isIncome) it.type == "income" else it.type != "income" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Month Selector & Calendar Card (Collapsible)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderBeige),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Nav Bar + Collapse Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = {
                                    val c = Calendar.getInstance().apply { time = historyMonth; add(Calendar.MONTH, -1) }
                                    historyMonth = c.time
                                    selectedDay = null
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = "Bulan Lalu", tint = CharcoalInk)
                            }

                            Text(
                                text = monthYearText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalInk,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            IconButton(
                                onClick = {
                                    if (!isFutureMonth && !isCurrentMonth) {
                                        val c = Calendar.getInstance().apply { time = historyMonth; add(Calendar.MONTH, 1) }
                                        historyMonth = c.time
                                        selectedDay = null
                                    }
                                },
                                enabled = !isFutureMonth && !isCurrentMonth,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = "Bulan Depan",
                                    tint = if (!isFutureMonth && !isCurrentMonth) CharcoalInk else StoneMuted.copy(alpha = 0.3f)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PaperBackground)
                                .border(1.dp, BorderBeige, CircleShape)
                                .clickable { isCalendarExpanded = !isCalendarExpanded }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isCalendarExpanded) "Tutup" else "Kalender",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isCalendarExpanded) StoneMuted else activeAccent
                            )
                        }
                    }

                    if (isCalendarExpanded) {
                        // Days of week header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab").forEach { dayName ->
                                Text(
                                    text = dayName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StoneMuted,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Calendar Grid
                        val totalSlots = firstDayOffset + daysInMonth
                        val rows = (totalSlots + 6) / 7

                        for (row in 0 until rows) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                for (col in 0 until 7) {
                                    val slotIndex = row * 7 + col
                                    val dayNumber = slotIndex - firstDayOffset + 1
                                    if (dayNumber in 1..daysInMonth) {
                                        val isSelected = selectedDay == dayNumber
                                        val isToday = isCurrentMonth && dayNumber == currentDay
                                        val isFutureDay = isFutureMonth || (isCurrentMonth && dayNumber > currentDay)
                                        val dayTotal = dailyTotals[dayNumber] ?: 0L

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .padding(horizontal = 1.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    when {
                                                        isSelected -> activeAccent
                                                        isToday -> activeAccent.copy(alpha = 0.08f)
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .border(
                                                    width = if (isToday && !isSelected) 1.dp else 0.dp,
                                                    color = if (isToday && !isSelected) activeAccent else Color.Transparent,
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable(enabled = !isFutureDay) {
                                                    selectedDay = if (isSelected) null else dayNumber
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = dayNumber.toString(),
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                    lineHeight = 14.sp,
                                                    color = when {
                                                        isFutureDay -> StoneMuted.copy(alpha = 0.35f)
                                                        isSelected -> Color.White
                                                        isToday -> activeAccent
                                                        else -> CharcoalInk
                                                    }
                                                )
                                                if (dayTotal > 0L) {
                                                    Text(
                                                        text = formatMiniCalendarAmount(dayTotal),
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        lineHeight = 10.sp,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        color = if (isSelected) Color.White.copy(alpha = 0.95f) else activeAccent
                                                    )
                                                } else {
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Summary Bar with Quick Add Button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderBeige, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (selectedDay != null) {
                            "$selectedDay $monthYearText (${if (isIncome) "Pemasukan" else "Pengeluaran"})"
                        } else {
                            if (isIncome) "Semua Pemasukan Bulan Ini" else "Semua Pengeluaran Bulan Ini"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalInk
                    )
                    val typeCountLabel = if (isIncome) "pemasukan" else "pengeluaran"
                    val prefix = if (isIncome) "+ " else ""
                    Text(
                        text = "Total: $prefix${formatRupiah(dayTotalSum)} (${filteredExpenses.size} $typeCountLabel)",
                        fontSize = 11.sp,
                        color = StoneMuted
                    )
                }

                if (selectedDay != null) {
                    Button(
                        onClick = {
                            val targetCal = Calendar.getInstance().apply {
                                time = historyMonth
                                set(Calendar.DAY_OF_MONTH, selectedDay!!)
                                val nowCal = Calendar.getInstance()
                                set(Calendar.HOUR_OF_DAY, nowCal.get(Calendar.HOUR_OF_DAY))
                                set(Calendar.MINUTE, nowCal.get(Calendar.MINUTE))
                                set(Calendar.SECOND, nowCal.get(Calendar.SECOND))
                                set(Calendar.MILLISECOND, nowCal.get(Calendar.MILLISECOND))
                            }
                            if (isIncome) {
                                onAddIncomeForDate(targetCal.time)
                            } else {
                                onAddExpenseForDate(targetCal.time)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = activeAccent),
                        shape = CircleShape,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp, pressedElevation = 0.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isIncome) "Catat Masuk" else "Catat", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(if (isIncome) "Cari catatan pemasukan..." else "Cari catatan pengeluaran...", fontSize = 13.sp, color = StoneMuted) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Cari", tint = StoneMuted, modifier = Modifier.size(18.dp))
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                    focusedBorderColor = activeAccent,
                    unfocusedBorderColor = BorderBeige
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Category Filter Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // "Semua" Chip
                item {
                    val isAll = selectedCategoryFilter == null
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isAll) activeAccent else CardSurface)
                            .border(1.dp, if (isAll) activeAccent else BorderBeige, RoundedCornerShape(20.dp))
                            .clickable { selectedCategoryFilter = null }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "Semua",
                            fontSize = 12.sp,
                            fontWeight = if (isAll) FontWeight.Bold else FontWeight.Normal,
                            color = if (isAll) Color.White else CharcoalInk
                        )
                    }
                }

                items(relevantCategories) { cat ->
                    val isSelected = selectedCategoryFilter?.id == cat.id
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) activeAccent else CardSurface)
                            .border(1.dp, if (isSelected) activeAccent else BorderBeige, RoundedCornerShape(20.dp))
                            .clickable {
                                selectedCategoryFilter = if (isSelected) null else cat
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(
                            name = cat.icon,
                            tint = if (isSelected) Color.White else CharcoalInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = cat.name,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.White else CharcoalInk
                        )
                    }
                }
            }
        }

        // Transaction List
        if (filteredExpenses.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isIncome) "Tidak ada catatan pemasukan di periode ini." else "Tidak ada catatan pengeluaran di periode ini.",
                        fontSize = 13.sp,
                        color = StoneMuted
                    )
                }
            }
        } else {
            items(filteredExpenses, key = { it.id }) { exp ->
                ExpenseRowCard(
                    expense = exp,
                    onClick = { onExpenseClick(exp) }
                )
            }
        }
    }
}
