package com.labulaita.eatfish

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.labulaita.eatfish.data.FoodItem
import com.labulaita.eatfish.data.MainViewModel
import com.labulaita.eatfish.ui.AddFoodDialog
import com.labulaita.eatfish.ui.CATEGORIES
import com.labulaita.eatfish.ui.ConsumeDialog
import com.labulaita.eatfish.ui.theme.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EatFishTheme { EatFishApp() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EatFishApp() {
    val vm: MainViewModel = viewModel()
    val allItems by vm.foodItems.collectAsState()
    var selectedCat by remember { mutableStateOf("全部") }
    var showAdd by remember { mutableStateOf(false) }
    var consumeTarget by remember { mutableStateOf<FoodItem?>(null) }

    val filtered = if (selectedCat == "全部") allItems else allItems.filter { it.category == selectedCat }
    val active = filtered.filter { !it.consumed }
    val consumedList = filtered.filter { it.consumed }
    val today = LocalDate.now()
    val expiredCount = active.count { ChronoUnit.DAYS.between(today, it.expiryDate) <= 0 }
    val urgentCount = active.count { ChronoUnit.DAYS.between(today, it.expiryDate) in 1..3 }

    Scaffold(
        containerColor = SystemBackground,
        topBar = {
            // Apple-style large title
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SystemBackground)
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp)
            ) {
                Text("EatFish", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                if (active.isNotEmpty()) {
                    Text("${active.size} 种食材",
                        fontSize = 15.sp, color = TextSecondary)
                }
            }
        },
        floatingActionButton = {
            // iOS-style FAB: capsule with icon + text
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Coral,
                shadowElevation = 4.dp,
                modifier = Modifier.clickable { showAdd = true }
            ) {
                Row(
                    Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, "添加", tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("添加食材", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {

            // Warning banner — iOS style
            if (expiredCount > 0 || urgentCount > 0) {
                Surface(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (expiredCount > 0) AppleRed.copy(alpha = 0.1f) else AppleOrange.copy(alpha = 0.1f)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (expiredCount > 0) "⚠" else "⏰", fontSize = 15.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (expiredCount > 0) "$expiredCount 种已过期，$urgentCount 种即将过期"
                            else "$urgentCount 种食材 3 天内过期",
                            fontSize = 14.sp, color = if (expiredCount > 0) AppleRed else AppleOrange)
                    }
                }
            }

            // Category selector — iOS segmented control style
            LazyRow(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("全部") + CATEGORIES.take(10)) { cat ->
                    val selected = selectedCat == cat
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) TextPrimary else SystemGray6,
                        modifier = Modifier.clickable { selectedCat = cat }
                    ) {
                        Text(cat,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) Color.White else TextSecondary)
                    }
                }
            }

            Divider(Modifier.padding(horizontal = 16.dp), color = SystemGray5, thickness = 0.5.dp)

            // Main list
            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🧊", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("冰箱还是空的", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text("点击下方按钮添加第一份食材吧", fontSize = 15.sp, color = TextSecondary)
                    }
                }
            } else {
                LazyColumn(Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    items(active, key = { it.id }) { item ->
                        FoodCard(item, onConsume = { vm.markConsumed(item) },
                            onPartial = { consumeTarget = item }, onDelete = { vm.delete(item) })
                    }

                    if (consumedList.isNotEmpty()) {
                        item { Text("  已用完", fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                            color = TextSecondary, modifier = Modifier.padding(top = 12.dp, bottom = 2.dp)) }
                        items(consumedList, key = { it.id }) { item ->
                            FoodCard(item, onConsume = {}, onPartial = {}, onDelete = { vm.delete(item) })
                        }
                    }
                    item { Spacer(Modifier.height(100.dp)) }
                }
            }
        }
    }

    if (showAdd) AddFoodDialog(onDismiss = { showAdd = false }, onConfirm = { vm.add(it); showAdd = false })
    consumeTarget?.let { item ->
        ConsumeDialog(item = item, onDismiss = { consumeTarget = null },
            onConfirm = { vm.consume(item, it); consumeTarget = null })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodCard(item: FoodItem, onConsume: () -> Unit, onPartial: () -> Unit, onDelete: () -> Unit) {
    val daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), item.expiryDate)
    val statusColor = when {
        item.consumed -> SystemGray4
        daysLeft <= 0 -> AppleRed
        daysLeft <= 3 -> AppleOrange
        else -> AppleGreen
    }
    val statusText = when {
        item.consumed -> "已用完"
        daysLeft < 0 -> "已过期 ${-daysLeft} 天"
        daysLeft == 0L -> "今天过期"
        daysLeft == 1L -> "明天过期"
        else -> "${daysLeft} 天后过期"
    }
    val ratio = if (item.totalAmount > 0) item.remaining / item.totalAmount else 0.0
    val barColor = when {
        item.consumed -> SystemGray4
        ratio <= 0.25 -> AppleRed
        ratio <= 0.5 -> AppleOrange
        else -> AppleGreen
    }

    // Apple-style card: border instead of elevation
    Surface(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (item.consumed) SystemGray6 else SystemCard,
        shadowElevation = 0.dp,
        border = if (!item.consumed) androidx.compose.foundation.BorderStroke(0.5.dp, SystemGray5) else null
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary,
                            textDecoration = if (item.consumed) TextDecoration.LineThrough else null)
                        Spacer(Modifier.width(8.dp))
                        // iOS-style category badge
                        Surface(shape = RoundedCornerShape(6.dp), color = CoralLight) {
                            Text(item.category, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 11.sp, color = Coral)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("剩余 ${item.remaining}${item.unit}  /  共 ${item.totalAmount}${item.unit}",
                        fontSize = 14.sp, color = TextSecondary)
                    Spacer(Modifier.height(2.dp))
                    Text(statusText, fontSize = 12.sp, color = statusColor, fontWeight = FontWeight.Medium)
                }

                if (!item.consumed) {
                    // Apple-style circular icon buttons
                    Box(Modifier.size(36.dp).clip(CircleShape).background(SystemGray6).clickable { onPartial() },
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.RemoveCircleOutline, "消耗", tint = Coral, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(36.dp).clip(CircleShape).background(AppleGreen.copy(alpha = 0.15f)).clickable { onConsume() },
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CheckCircle, "吃完", tint = AppleGreen, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(36.dp).clip(CircleShape).background(SystemGray6).clickable { onDelete() },
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Delete, "删除", tint = AppleRed.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
            }

            // Progress bar — capsule style
            if (!item.consumed && item.totalAmount > 0) {
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(SystemGray5)) {
                    Box(Modifier.fillMaxWidth(ratio.toFloat().coerceIn(0f, 1f)).height(4.dp)
                        .clip(RoundedCornerShape(2.dp)).background(barColor))
                }
            }
        }
    }
}
