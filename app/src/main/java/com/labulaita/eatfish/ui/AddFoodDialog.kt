package com.labulaita.eatfish.ui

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
import java.time.LocalDate

val CATEGORIES = listOf("蔬菜", "水果", "肉禽蛋", "水产海鲜", "豆制品", "乳制品", "主食", "干货", "调料", "半成品", "其他")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodDialog(onDismiss: () -> Unit, onConfirm: (FoodItem) -> Unit) {
    val today = LocalDate.now()
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("蔬菜") }
    var amountText by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("个") }
    var expiryDays by remember { mutableStateOf(3) }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val valid = name.isNotBlank() && amount > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = SystemCard,
        title = { Text("添加食材", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // Name
                OutlinedTextField(value = name, onValueChange = { name = it },
                    label = { Text("名称") }, placeholder = { Text("鸡蛋、菠菜...") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Coral, unfocusedBorderColor = SystemGray4))

                // Category
                Text("分类", fontSize = 13.sp, color = TextSecondary)
                var showMore by remember { mutableStateOf(false) }
                val visible = if (showMore) CATEGORIES else CATEGORIES.take(5)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        visible.forEach { cat ->
                            val sel = category == cat
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) Coral else SystemGray6,
                                modifier = Modifier.clickable { category = cat }
                            ) {
                                Text(cat, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontSize = 13.sp, color = if (sel) SystemCard else TextSecondary)
                            }
                        }
                    }
                    if (CATEGORIES.size > 5) {
                        Text(if (showMore) "收起" else "+ 更多分类", fontSize = 12.sp, color = AppleBlue,
                            modifier = Modifier.clickable { showMore = !showMore }.padding(vertical = 2.dp))
                    }
                }

                // Amount + unit
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = amountText, onValueChange = { amountText = it },
                        label = { Text("数量") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Coral, unfocusedBorderColor = SystemGray4))
                    OutlinedTextField(value = unit, onValueChange = { unit = it },
                        label = { Text("单位") }, singleLine = true, modifier = Modifier.weight(1f),
                        placeholder = { Text("个/斤/g") }, shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Coral, unfocusedBorderColor = SystemGray4))
                }

                // Expiry
                Text("保质期", fontSize = 13.sp, color = TextSecondary)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1, 3, 5, 7, 14).forEach { d ->
                        val sel = expiryDays == d
                        Surface(shape = RoundedCornerShape(8.dp), color = if (sel) Coral else SystemGray6,
                            modifier = Modifier.clickable { expiryDays = d }) {
                            Text("+${d}天", modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                fontSize = 13.sp, color = if (sel) SystemCard else TextSecondary)
                        }
                    }
                }
                Text("→ ${today.plusDays(expiryDays.toLong()).monthValue}月${today.plusDays(expiryDays.toLong()).dayOfMonth}日到期",
                    fontSize = 12.sp, color = TextTertiary)
            }
        },
        confirmButton = {
            Surface(shape = RoundedCornerShape(10.dp), color = if (valid) Coral else SystemGray4) {
                Text("添加", modifier = Modifier.clickable(enabled = valid) {
                    onConfirm(FoodItem(name = name.trim(), category = category,
                        purchaseDate = today, expiryDate = today.plusDays(expiryDays.toLong()),
                        totalAmount = amount, remaining = amount, unit = unit.ifBlank { "个" }))
                }.padding(horizontal = 28.dp, vertical = 10.dp), fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold, color = SystemCard)
            }
        },
        dismissButton = {
            Text("取消", fontSize = 15.sp, color = TextSecondary,
                modifier = Modifier.clickable { onDismiss() }.padding(horizontal = 12.dp, vertical = 10.dp))
        }
    )
}
