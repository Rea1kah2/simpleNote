package com.simplenote.app.ui.screens.stats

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simplenote.app.AppSection
import com.simplenote.app.data.model.BudgetConfig
import com.simplenote.app.data.model.CategoryEntity
import com.simplenote.app.data.model.ExpenseEntity
import com.simplenote.app.ui.components.AppIcon
import com.simplenote.app.ui.components.BudgetManagerDialog
import com.simplenote.app.ui.components.CategoryStat
import com.simplenote.app.ui.components.DonutChart
import com.simplenote.app.ui.components.InteractiveTrendChart
import com.simplenote.app.ui.components.formatCompactRupiah
import com.simplenote.app.ui.components.formatRupiah
import com.simplenote.app.ui.screens.today.ExpenseRowCard
import com.simplenote.app.ui.theme.BorderBeige
import com.simplenote.app.ui.theme.CardSurface
import com.simplenote.app.ui.theme.CharcoalInk
import com.simplenote.app.ui.theme.DangerRed
import com.simplenote.app.ui.theme.EmeraldLight
import com.simplenote.app.ui.theme.EmeraldPrimary
import com.simplenote.app.ui.theme.InfoAmber
import com.simplenote.app.ui.theme.PaperBackground
import com.simplenote.app.ui.theme.StoneMuted
import com.simplenote.app.ui.theme.TerracottaLight
import com.simplenote.app.ui.theme.TerracottaPrimary
import com.simplenote.app.ui.theme.WarmChartPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
    expenses: List<ExpenseEntity>,
    categories: List<CategoryEntity> = emptyList(),
    budgetConfig: BudgetConfig = BudgetConfig(),
    onExpenseClick: (ExpenseEntity) -> Unit,
    onSaveBudgetConfig: (BudgetConfig) -> Unit = {},
    activeSection: AppSection = AppSection.EXPENSE
) {
    var statsMonth by remember { mutableStateOf(Date()) }
    var showBudgetDialog by remember { mutableStateOf(false) }

    val isIncome = activeSection == AppSection.INCOME
    val activeAccent = if (isIncome) EmeraldPrimary else TerracottaPrimary

    val expenseCategories = remember(categories) { categories.filter { it.type != "income" } }

    val cal = Calendar.getInstance().apply { time = statsMonth }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val monthYearText = remember(statsMonth) {
        SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(statsMonth)
    }

    val monthlyExpenses = remember(expenses, statsMonth, activeSection) {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH)
        expenses.filter { exp ->
            val matchesType = if (isIncome) exp.type == "income" else exp.type != "income"
            if (matchesType) {
                val d = exp.parsedDate()
                if (d != null) {
                    val c = Calendar.getInstance().apply { time = d }
                    c.get(Calendar.YEAR) == y && c.get(Calendar.MONTH) == m
                } else false
            } else false
        }
    }

    val totalExpense = remember(monthlyExpenses) { monthlyExpenses.sumOf { it.amount } }
    val avgDaily = remember(totalExpense, daysInMonth) { if (totalExpense > 0) totalExpense / daysInMonth else 0L }

    val categoryStats = remember(monthlyExpenses) {
        val map = mutableMapOf<String, Pair<String, Long>>()
        monthlyExpenses.forEach { exp ->
            val current = map[exp.categoryName]
            val newAmount = (current?.second ?: 0L) + exp.amount
            map[exp.categoryName] = exp.categoryIcon to newAmount
        }
        map.entries.sortedByDescending { it.value.second }
            .mapIndexed { index, entry ->
                CategoryStat(
                    name = entry.key,
                    icon = entry.value.first,
                    amount = entry.value.second,
                    color = WarmChartPalette[index % WarmChartPalette.size]
                )
            }
    }

    var selectedPeriodTitle by remember { mutableStateOf("") }
    var selectedPeriodExpenses by remember { mutableStateOf<List<ExpenseEntity>>(emptyList()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))

            // Month Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderBeige, RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    val c = Calendar.getInstance().apply { time = statsMonth; add(Calendar.MONTH, -1) }
                    statsMonth = c.time
                    selectedPeriodTitle = ""
                }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Bulan Lalu", tint = CharcoalInk)
                }

                Text(
                    text = monthYearText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalInk
                )

                IconButton(onClick = {
                    val c = Calendar.getInstance().apply { time = statsMonth; add(Calendar.MONTH, 1) }
                    statsMonth = c.time
                    selectedPeriodTitle = ""
                }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Bulan Depan", tint = CharcoalInk)
                }
            }
        }

        // Target Anggaran Bulanan Card (Hanya tampil di Ruang Pengeluaran)
        if (!isIncome) {
            item {
                val monthlyLimit = budgetConfig.monthlyTotalBudget
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderBeige),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TARGET ANGGARAN BULANAN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StoneMuted,
                                letterSpacing = 0.5.sp
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TerracottaLight)
                                    .clickable { showBudgetDialog = true }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Atur Budget",
                                    tint = TerracottaPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Atur Budget",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TerracottaPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (monthlyLimit > 0L) {
                            val ratio = totalExpense.toFloat() / monthlyLimit.toFloat()
                            val pctInt = (ratio * 100f).toInt()
                            val remaining = monthlyLimit - totalExpense
                            val statusColor = when {
                                ratio >= 1f -> DangerRed
                                ratio >= 0.8f -> InfoAmber
                                else -> EmeraldPrimary
                            }
                            val statusLabel = when {
                                ratio >= 1f -> "Overbudget"
                                ratio >= 0.8f -> "Hampir Penuh"
                                else -> "Aman"
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${formatCompactRupiah(totalExpense)} / ${formatRupiah(monthlyLimit)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CharcoalInk
                                )
                                Text(
                                    text = "$statusLabel ($pctInt%)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(statusColor.copy(alpha = 0.12f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(BorderBeige.copy(alpha = 0.6f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio.coerceIn(0f, 1f))
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(statusColor)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = if (remaining >= 0L) "Sisa Anggaran: ${formatRupiah(remaining)}"
                                else "Melebihi batas sebesar ${formatRupiah(-remaining)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (remaining >= 0L) StoneMuted else DangerRed
                            )
                        } else {
                            Text(
                                text = "Belum ada target anggaran bulan ini. Ketuk 'Atur Budget' untuk memantau batas pengeluaran.",
                                fontSize = 12.sp,
                                color = StoneMuted
                            )
                        }
                    }
                }
            }
        }

        // Summary Detail Card with Donut Chart
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderBeige),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = if (isIncome) "TOTAL PEMASUKAN BULAN INI" else "TOTAL PENGELUARAN BULAN INI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = StoneMuted,
                        letterSpacing = 0.5.sp
                    )
                    val prefix = if (isIncome) "+ " else ""
                    Text(
                        text = "$prefix${formatRupiah(totalExpense)}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isIncome) EmeraldPrimary else CharcoalInk
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Rata-rata: ${formatCompactRupiah(avgDaily)}/hari",
                        fontSize = 13.sp,
                        color = StoneMuted
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Donut Chart
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        DonutChart(categoryStats = categoryStats, totalAmount = totalExpense)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Category Breakdown Rows (with optional per-category budget bar)
                    if (categoryStats.isEmpty()) {
                        Text(
                            text = if (isIncome) "Belum ada pemasukan di bulan ini." else "Belum ada pengeluaran di bulan ini.",
                            fontSize = 13.sp,
                            color = StoneMuted,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            categoryStats.forEach { cat ->
                                val pct = if (totalExpense > 0) String.format(Locale.US, "%.1f", (cat.amount.toDouble() / totalExpense) * 100) else "0"
                                val matchingCat = expenseCategories.find { it.name == cat.name }
                                val catLimit = if (!isIncome) {
                                    (matchingCat?.let { budgetConfig.categoryBudgets[it.id] }
                                        ?: budgetConfig.categoryBudgets[cat.name]
                                        ?: 0L)
                                } else 0L

                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(cat.color)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        AppIcon(name = cat.icon, tint = cat.color, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = cat.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = CharcoalInk,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "$pct%",
                                            fontSize = 12.sp,
                                            color = StoneMuted,
                                            modifier = Modifier.padding(end = 10.dp)
                                        )
                                        Text(
                                            text = formatRupiah(cat.amount),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CharcoalInk
                                        )
                                    }

                                    if (catLimit > 0L) {
                                        val catRatio = cat.amount.toFloat() / catLimit.toFloat()
                                        val catPctUsed = (catRatio * 100f).toInt()
                                        val catBarColor = when {
                                            catRatio >= 1f -> DangerRed
                                            catRatio >= 0.8f -> InfoAmber
                                            else -> EmeraldPrimary
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(BorderBeige.copy(alpha = 0.6f))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(catRatio.coerceIn(0f, 1f))
                                                        .height(4.dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(catBarColor)
                                                )
                                            }
                                            Text(
                                                text = "${formatCompactRupiah(cat.amount)}/${formatCompactRupiah(catLimit)} ($catPctUsed%)",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = catBarColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tren Card: Pengeluaran / Pemasukan Bulanan
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderBeige),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 16.dp)) {
                    Text(
                        text = if (isIncome) "TREN PEMASUKAN" else "TREN PENGELUARAN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = StoneMuted,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    InteractiveTrendChart(
                        monthlyExpenses = monthlyExpenses,
                        monthDate = statsMonth,
                        onPeriodSelected = { title, matching ->
                            selectedPeriodTitle = title
                            selectedPeriodExpenses = matching
                        },
                        barColor = activeAccent
                    )
                }
            }
        }

        // Inline Breakdown Container
        if (selectedPeriodTitle.isNotBlank()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedPeriodTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CharcoalInk
                    )
                    Text(
                        text = "${selectedPeriodExpenses.size} transaksi",
                        fontSize = 11.sp,
                        color = StoneMuted
                    )
                }
            }

            if (selectedPeriodExpenses.isEmpty()) {
                item {
                    Text(
                        text = "Tidak ada catatan pada periode ini.",
                        fontSize = 12.sp,
                        color = StoneMuted,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else {
                items(selectedPeriodExpenses, key = { it.id }) { exp ->
                    ExpenseRowCard(
                        expense = exp,
                        onClick = { onExpenseClick(exp) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }

    if (showBudgetDialog) {
        BudgetManagerDialog(
            currentConfig = budgetConfig,
            expenseCategories = expenseCategories,
            onDismiss = { showBudgetDialog = false },
            onSave = { updatedConfig ->
                onSaveBudgetConfig(updatedConfig)
            }
        )
    }
}
