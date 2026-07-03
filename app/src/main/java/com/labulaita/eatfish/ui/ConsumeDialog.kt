package com.labulaita.eatfish.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.labulaita.eatfish.data.FoodItem
import com.labulaita.eatfish.ui.theme.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsumeDialog(item: FoodItem, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var selectedFraction by remember { mutableStateOf(-1) }
    var manualText by remember { mutableStateOf("") }

    val fractions = listOf(0.25 to "1/4", 0.33 to "1/3", 0.5 to "一半", 0.75 to "3/4", 1.0 to "全部")
    val manualAmount = manualText.toDoubleOrNull()
    val usedAmount = if (selectedFraction >= 0) {
        (item.remaining * fractions[selectedFraction].first * 100.0).roundToInt() / 100.0
    } else manualAmount

    val valid = usedAmount != null && usedAmount > 0 && usedAmount <= item.remaining

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = SystemCard,
        title = { Text("消耗 ${item.name}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("剩余: ${item.remaining}${item.unit}", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)

                // Quick fraction chips
                Text("快捷选择", fontSize = 13.sp, color = TextSecondary)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    fractions.forEachIndexed { i, (_, label) ->
                        val sel = selectedFraction == i
                        Surface(shape = RoundedCornerShape(8.dp), color = if (sel) Coral else SystemGray6,
                            modifier = Modifier.clickable { selectedFraction = i; manualText = "" }) {
                            Text(label, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                fontSize = 14.sp, color = if (sel) SystemCard else TextSecondary)
                        }
                    }
                }

                // Divider with "or" text
                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Divider(Modifier.weight(1f), color = SystemGray5, thickness = 0.5.dp)
                    Text("  或  ", fontSize = 12.sp, color = TextTertiary)
                    Divider(Modifier.weight(1f), color = SystemGray5, thickness = 0.5.dp)
                }

                // Manual input
                OutlinedTextField(value = manualText, onValueChange = { manualText = it; selectedFraction = -1 },
                    label = { Text("手动输入 (${item.unit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Coral, unfocusedBorderColor = SystemGray4))

                if (valid) {
                    val pct = (((item.remaining - usedAmount!!) / item.totalAmount) * 100).roundToInt().coerceIn(0, 100)
                    Text("→ 剩余 ${item.remaining - usedAmount}${item.unit} (${pct}%)",
                        fontSize = 13.sp, color = TextSecondary)
                }
            }
        },
        confirmButton = {
            Surface(shape = RoundedCornerShape(10.dp), color = if (valid) Coral else SystemGray4) {
                Text("确认", modifier = Modifier.clickable(enabled = valid) { usedAmount?.let { onConfirm(it) } }
                    .padding(horizontal = 28.dp, vertical = 10.dp), fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold, color = SystemCard)
            }
        },
        dismissButton = {
            Text("取消", fontSize = 15.sp, color = TextSecondary,
                modifier = Modifier.clickable { onDismiss() }.padding(horizontal = 12.dp, vertical = 10.dp))
        }
    )
}
