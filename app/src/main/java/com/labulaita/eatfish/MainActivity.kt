package com.labulaita.eatfish

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.labulaita.eatfish.data.FoodItem
import com.labulaita.eatfish.data.MainViewModel
import com.labulaita.eatfish.ui.AddFoodDialog
import com.labulaita.eatfish.ui.theme.EatFishTheme
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EatFishTheme {
                EatFishApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EatFishApp() {
    val viewModel: MainViewModel = viewModel()
    val foodItems by viewModel.foodItems.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EatFish") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加食材")
            }
        }
    ) { paddingValues ->
        if (foodItems.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "还没有食材记录\n点击 + 添加第一份食材吧",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            // Summary bar
            val expiredCount = foodItems.count {
                ChronoUnit.DAYS.between(LocalDate.now(), it.expiryDate) <= 0 && !it.consumed
            }
            val urgentCount = foodItems.count {
                val days = ChronoUnit.DAYS.between(LocalDate.now(), it.expiryDate)
                days in 1..3 && !it.consumed
            }

            Column(modifier = Modifier.padding(paddingValues)) {
                // Warning banner
                if (expiredCount > 0 || urgentCount > 0) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        color = if (expiredCount > 0)
                            MaterialTheme.colorScheme.errorContainer
                        else
                            MaterialTheme.colorScheme.tertiaryContainer,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(
                            text = if (expiredCount > 0)
                                " $expiredCount 种食材已过期，$urgentCount 种即将过期"
                            else
                                " $urgentCount 种食材将在 3 天内过期",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // Food list
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(foodItems, key = { it.id }) { item ->
                        FoodItemCard(
                            item = item,
                            onConsume = { viewModel.markAsConsumed(item) },
                            onDelete = { viewModel.deleteFoodItem(item) }
                        )
                    }
                    // Bottom spacer for FAB
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    // Add food dialog
    if (showAddDialog) {
        AddFoodDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { newItem ->
                viewModel.addFoodItem(newItem)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun FoodItemCard(
    item: FoodItem,
    onConsume: () -> Unit,
    onDelete: () -> Unit
) {
    val daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), item.expiryDate)
    val urgencyColor = when {
        item.consumed -> MaterialTheme.colorScheme.outline
        daysLeft <= 0 -> MaterialTheme.colorScheme.error
        daysLeft <= 3 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    val statusText = when {
        item.consumed -> "已食用"
        daysLeft < 0 -> "已过期 ${-daysLeft} 天"
        daysLeft == 0L -> "今天过期!"
        daysLeft == 1L -> "还剩 1 天"
        else -> "还剩 ${daysLeft} 天"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (item.consumed)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleLarge,
                    textDecoration = if (item.consumed) TextDecoration.LineThrough else null
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${item.quantity}${item.unit}  ·  购买于 ${item.purchaseDate}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = urgencyColor
                )
            }

            if (!item.consumed) {
                IconButton(onClick = onConsume) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "标记已食用",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
