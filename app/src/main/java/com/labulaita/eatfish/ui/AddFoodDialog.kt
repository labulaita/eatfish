package com.labulaita.eatfish.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.labulaita.eatfish.data.FoodItem
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodDialog(
    onDismiss: () -> Unit,
    onConfirm: (FoodItem) -> Unit
) {
    val today = LocalDate.now()

    var name by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("个") }
    var expiryDaysText by remember { mutableStateOf("3") }

    // 简单校验
    val isValid = name.isNotBlank() &&
            quantityText.toIntOrNull()?.let { it > 0 } == true &&
            expiryDaysText.toIntOrNull()?.let { it >= 0 } == true

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🥘 添加食材") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // 食材名称
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("食材名称") },
                    placeholder = { Text("例如：鸡蛋、菠菜、五花肉") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // 数量 + 单位
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        label = { Text("数量") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("单位") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("个/斤/g/盒...") }
                    )
                }

                // 保质期快捷选择
                Text("保质期至", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val quickDays = listOf(1, 3, 5, 7, 14)
                    quickDays.forEach { days ->
                        val targetDate = today.plusDays(days.toLong())
                        FilterChip(
                            selected = expiryDaysText == days.toString(),
                            onClick = { expiryDaysText = days.toString() },
                            label = {
                                Text(
                                    "+${days}天",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 预览过期日期
                val expiryDays = expiryDaysText.toIntOrNull() ?: 0
                val expiryDate = today.plusDays(expiryDays.toLong())
                val daysUntil = ChronoUnit.DAYS.between(today, expiryDate)
                Text(
                    text = "→ 截止日期：${expiryDate.format(DateTimeFormatter.ofPattern("MM月dd日"))}（${if (daysUntil == 0L) "今天" else "剩余 ${daysUntil} 天"}）",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val item = FoodItem(
                        name = name.trim(),
                        purchaseDate = today,
                        expiryDate = today.plusDays((expiryDaysText.toIntOrNull() ?: 3).toLong()),
                        quantity = quantityText.toIntOrNull() ?: 1,
                        unit = unit.ifBlank { "个" }
                    )
                    onConfirm(item)
                },
                enabled = isValid
            ) {
                Text("添加")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
