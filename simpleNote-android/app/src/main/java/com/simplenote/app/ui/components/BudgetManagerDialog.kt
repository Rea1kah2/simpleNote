package com.simplenote.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.simplenote.app.data.model.BudgetConfig
import com.simplenote.app.data.model.CategoryEntity
import com.simplenote.app.ui.theme.BorderBeige
import com.simplenote.app.ui.theme.CardSurface
import com.simplenote.app.ui.theme.CharcoalInk
import com.simplenote.app.ui.theme.DangerRed
import com.simplenote.app.ui.theme.PaperBackground
import com.simplenote.app.ui.theme.StoneMuted
import com.simplenote.app.ui.theme.TerracottaPrimary

@Composable
fun BudgetManagerDialog(
    currentConfig: BudgetConfig,
    expenseCategories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (BudgetConfig) -> Unit
) {
    var monthlyInput by remember(currentConfig) {
        mutableStateOf(if (currentConfig.monthlyTotalBudget > 0L) currentConfig.monthlyTotalBudget.toString() else "")
    }

    val categoryInputs = remember(currentConfig, expenseCategories) {
        mutableStateMapOf<String, String>().apply {
            expenseCategories.forEach { cat ->
                val v = currentConfig.categoryBudgets[cat.id] ?: currentConfig.categoryBudgets[cat.name] ?: 0L
                put(cat.id, if (v > 0L) v.toString() else "")
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PaperBackground),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Atur Target Anggaran",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalInk
                        )
                        Text(
                            text = "Khusus pengeluaran bulanan",
                            fontSize = 12.sp,
                            color = StoneMuted
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = StoneMuted)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Monthly Total Budget Input Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderBeige),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ANGGARAN BULANAN TOTAL (RP)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = StoneMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = monthlyInput,
                            onValueChange = { raw ->
                                monthlyInput = raw.filter { it.isDigit() }.take(12)
                            },
                            placeholder = { Text("Contoh: 3000000 (0 = nonaktif)", fontSize = 13.sp, color = StoneMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PaperBackground,
                                unfocusedContainerColor = PaperBackground,
                                focusedBorderColor = TerracottaPrimary,
                                unfocusedBorderColor = BorderBeige
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        val monthlyNum = monthlyInput.toLongOrNull() ?: 0L
                        if (monthlyNum > 0L) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Batas: ${formatRupiah(monthlyNum)} / bulan",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TerracottaPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "BATAS PER KATEGORI (OPSIONAL)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = StoneMuted
                )

                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(expenseCategories, key = { it.id }) { cat ->
                        val catValStr = categoryInputs[cat.id] ?: ""
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CardSurface)
                                .border(1.dp, BorderBeige, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIcon(name = cat.icon, tint = TerracottaPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cat.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CharcoalInk
                                )
                                val num = catValStr.toLongOrNull() ?: 0L
                                if (num > 0L) {
                                    Text(
                                        text = formatCompactRupiah(num),
                                        fontSize = 11.sp,
                                        color = TerracottaPrimary
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = catValStr,
                                onValueChange = { raw ->
                                    categoryInputs[cat.id] = raw.filter { it.isDigit() }.take(11)
                                },
                                placeholder = { Text("0", fontSize = 12.sp, color = StoneMuted) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = PaperBackground,
                                    unfocusedContainerColor = PaperBackground,
                                    focusedBorderColor = TerracottaPrimary,
                                    unfocusedBorderColor = BorderBeige
                                ),
                                modifier = Modifier.width(120.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            monthlyInput = ""
                            categoryInputs.keys.forEach { categoryInputs[it] = "" }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderBeige),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Text("Reset", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val totalBudget = monthlyInput.toLongOrNull() ?: 0L
                            val catMap = mutableMapOf<String, Long>()
                            categoryInputs.forEach { (id, str) ->
                                val parsed = str.toLongOrNull() ?: 0L
                                if (parsed > 0L) catMap[id] = parsed
                            }
                            onSave(BudgetConfig(monthlyTotalBudget = totalBudget, categoryBudgets = catMap))
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.6f)
                            .height(46.dp)
                    ) {
                        Text("Simpan Anggaran", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
