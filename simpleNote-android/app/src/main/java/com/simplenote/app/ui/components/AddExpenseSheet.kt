package com.simplenote.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.simplenote.app.data.model.BookmarkPreset
import com.simplenote.app.data.model.CategoryEntity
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
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseSheet(
    categories: List<CategoryEntity>,
    mode: String = "expense",
    initialDate: Date? = null,
    bookmarks: List<BookmarkPreset> = emptyList(),
    onDismiss: () -> Unit,
    onSaveExpense: (amount: Long, category: CategoryEntity, note: String, timestamp: String, type: String) -> Unit,
    onSaveBookmark: (title: String, amount: Long, category: CategoryEntity, note: String, type: String) -> Unit = { _, _, _, _, _ -> },
    onDeleteBookmark: (bookmarkId: String) -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isIncome = mode == "income"
    val accentColor = if (isIncome) EmeraldPrimary else TerracottaPrimary
    val sheetTitle = if (isIncome) "Tambah Pemasukan" else "Tambah Pengeluaran"
    val saveButtonTitle = if (isIncome) "Simpan Pemasukan" else "Simpan Pengeluaran"

    var amountString by remember { mutableStateOf("0") }
    var selectedCategory by remember(categories) {
        val defaultCat = if (isIncome) {
            categories.firstOrNull() ?: CategoryEntity("inc_salary", "Gaji", "briefcase", type = "income")
        } else {
            categories.firstOrNull() ?: CategoryEntity("cat_food", "Makan & Minum", "utensils", type = "expense")
        }
        mutableStateOf(defaultCat)
    }
    var note by remember { mutableStateOf("") }
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate ?: Date()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showConfirmAddDialog by remember { mutableStateOf(false) }

    val hasOperator = hasMathOperator(amountString)
    val amountLong = evaluateMathExpression(amountString)
    val isFormValid = amountLong > 0

    val modeBookmarks = remember(bookmarks, mode) {
        bookmarks.filter { it.type == mode }
    }

    val dateLabel = remember(selectedDate) {
        val nowCal = Calendar.getInstance()
        val selCal = Calendar.getInstance().apply { time = selectedDate }
        val isToday = nowCal.get(Calendar.YEAR) == selCal.get(Calendar.YEAR) &&
                nowCal.get(Calendar.DAY_OF_YEAR) == selCal.get(Calendar.DAY_OF_YEAR)

        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val isYesterday = yesterdayCal.get(Calendar.YEAR) == selCal.get(Calendar.YEAR) &&
                yesterdayCal.get(Calendar.DAY_OF_YEAR) == selCal.get(Calendar.DAY_OF_YEAR)

        when {
            isToday -> "Hari ini"
            isYesterday -> "Kemarin"
            else -> SimpleDateFormat("d MMM yyyy", Locale("id", "ID")).format(selectedDate)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PaperBackground,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(BorderBeige)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sheetTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalInk
                )
                Text(
                    text = "Batal",
                    fontSize = 14.sp,
                    color = StoneMuted,
                    modifier = Modifier.clickable { onDismiss() }
                )
            }

            // Big Amount Display (Hero Input with calculator preview)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderBeige, RoundedCornerShape(16.dp))
                    .padding(vertical = 10.dp, horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (hasOperator) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 2.dp)
                        ) {
                            Text(
                                text = formatMathExpression(amountString),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = StoneMuted
                            )
                            Text(
                                text = "= Terapkan",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(accentColor.copy(alpha = 0.12f))
                                    .clickable { amountString = amountLong.toString() }
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    val amountPrefix = if (isIncome && amountLong > 0) "+ " else ""
                    Text(
                        text = "$amountPrefix${formatRupiah(amountLong)}",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (amountLong > 0) accentColor else StoneMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(PaperBackground)
                            .border(1.dp, BorderBeige, RoundedCornerShape(12.dp))
                            .clickable { showDatePicker = true }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Pilih Tanggal",
                            tint = accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = dateLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CharcoalInk
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = StoneMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Favorit Cepat (1-Tap Bookmark Presets)
            if (modeBookmarks.isNotEmpty() || isFormValid) {
                Text(
                    text = "FAVORIT CEPAT",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = StoneMuted,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item { Spacer(modifier = Modifier.width(12.dp)) }

                    items(modeBookmarks, key = { it.id }) { bm ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(accentColor.copy(alpha = 0.08f))
                                .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                                .clickable {
                                    amountString = bm.amount.toString()
                                    val foundCat = categories.find { it.id == bm.categoryId || it.name == bm.categoryName }
                                    if (foundCat != null) {
                                        selectedCategory = foundCat
                                    }
                                    note = bm.note
                                }
                                .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${bm.title} • ${formatCompactRupiah(bm.amount)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CharcoalInk
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Hapus Favorit",
                                tint = StoneMuted,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { onDeleteBookmark(bm.id) }
                            )
                        }
                    }

                    if (isFormValid) {
                        item {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CardSurface)
                                    .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    .clickable {
                                        val bmTitle = note.trim().ifBlank { selectedCategory.name }
                                        onSaveBookmark(bmTitle, amountLong, selectedCategory, note.trim(), mode)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Simpan Favorit",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.width(12.dp)) }
                }
            }

            // Horizontal Category Selector Chips
            Text(
                text = "PILIH KATEGORI",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = StoneMuted,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Spacer(modifier = Modifier.width(12.dp)) }
                items(categories) { cat ->
                    val isSelected = cat.id == selectedCategory.id
                    val chipBg = if (isSelected) accentColor else CardSurface
                    val chipContentColor = if (isSelected) Color.White else CharcoalInk

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(chipBg)
                            .border(1.dp, if (isSelected) accentColor else BorderBeige, RoundedCornerShape(20.dp))
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(
                            name = cat.icon,
                            tint = chipContentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = cat.name,
                            color = chipContentColor,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
                item { Spacer(modifier = Modifier.width(12.dp)) }
            }

            // Optional Note Input
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = {
                    Text(
                        if (isIncome) "Catatan singkat (misal: Transfer gaji, Proyek web)"
                        else "Catatan singkat (misal: Mie Bangladesh, Kopi)",
                        fontSize = 13.sp,
                        color = StoneMuted
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = BorderBeige
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            )

            // Custom 4-Col Calculator Keypad built in
            CustomNumericKeypad(
                currentAmountString = amountString,
                onAmountStringChange = { amountString = it },
                accentColor = accentColor
            )

            // Save Action Button
            Button(
                onClick = {
                    if (isFormValid) {
                        showConfirmAddDialog = true
                    }
                },
                enabled = isFormValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White,
                    disabledContainerColor = BorderBeige,
                    disabledContentColor = StoneMuted
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = saveButtonTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showDatePicker) {
        val todayEnd = remember {
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.time,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayEnd
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { pickedUtcMillis ->
                            val pickedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = pickedUtcMillis
                            }
                            val nowCal = Calendar.getInstance()
                            val localCal = Calendar.getInstance().apply {
                                set(Calendar.YEAR, pickedCal.get(Calendar.YEAR))
                                set(Calendar.MONTH, pickedCal.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, pickedCal.get(Calendar.DAY_OF_MONTH))
                                set(Calendar.HOUR_OF_DAY, nowCal.get(Calendar.HOUR_OF_DAY))
                                set(Calendar.MINUTE, nowCal.get(Calendar.MINUTE))
                                set(Calendar.SECOND, nowCal.get(Calendar.SECOND))
                                set(Calendar.MILLISECOND, nowCal.get(Calendar.MILLISECOND))
                            }
                            selectedDate = localCal.time
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", color = accentColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = CharcoalInk)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = accentColor,
                    selectedDayContentColor = Color.White,
                    todayDateBorderColor = accentColor,
                    todayContentColor = accentColor
                )
            )
        }
    }

    if (showConfirmAddDialog) {
        val typeLabel = if (isIncome) "pemasukan" else "pengeluaran"
        val dialogTitle = if (isIncome) "Catat Pemasukan?" else "Catat Pengeluaran?"

        AlertDialog(
            onDismissRequest = { showConfirmAddDialog = false },
            title = { Text(dialogTitle, fontWeight = FontWeight.Bold) },
            text = {
                val formattedAmt = java.text.NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
                    maximumFractionDigits = 0
                }.format(amountLong).replace("Rp", "Rp ")
                val dateSuffix = if (dateLabel != "Hari ini") " untuk $dateLabel" else ""
                Text("Catat $typeLabel $formattedAmt untuk kategori \"${selectedCategory.name}\"$dateSuffix?")
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmAddDialog = false
                    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                    val isoTimestamp = sdf.format(selectedDate)
                    onSaveExpense(amountLong, selectedCategory, note.trim(), isoTimestamp, mode)
                }) {
                    Text("Simpan", color = accentColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmAddDialog = false }) {
                    Text("Batal", color = CharcoalInk)
                }
            }
        )
    }
}
