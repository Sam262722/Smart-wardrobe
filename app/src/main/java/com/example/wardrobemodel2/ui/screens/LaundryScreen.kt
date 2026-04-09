package com.example.wardrobemodel2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.wardrobemodel2.data.ClothingItem
import com.example.wardrobemodel2.data.LaundryStatus
import com.example.wardrobemodel2.ui.viewmodel.LaundryViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaundryScreen(viewModel: LaundryViewModel) {
    val items by viewModel.allItems.collectAsState()
    val groupedItems = items.filter { it.laundryStatus != LaundryStatus.READY }
        .groupBy { it.laundryStatus }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Laundry Hub") }) }
    ) { padding ->
        if (groupedItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("✨", style = MaterialTheme.typography.displayLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("All clothes are clean!", style = MaterialTheme.typography.headlineSmall)
                    Text("Your wardrobe is ready for action.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                LaundryStatus.entries.filter { it != LaundryStatus.READY && it != LaundryStatus.OUT }.forEach { status ->
                    val statusItems = groupedItems[status] ?: emptyList()
                    if (statusItems.isNotEmpty()) {
                        item {
                            StatusSection(
                                status = status,
                                items = statusItems,
                                onAdvance = { viewModel.advanceStatus(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusSection(
    status: LaundryStatus,
    items: List<ClothingItem>,
    onAdvance: (ClothingItem) -> Unit
) {
    Column {
        Text(
            text = status.name.replace("_", " "),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))
        items.forEach { item ->
            LaundryItemCard(item = item, onAdvance = { onAdvance(item) })
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun LaundryItemCard(item: ClothingItem, onAdvance: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.imageUri,
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.type.name.lowercase().replaceFirstChar { it.titlecase(Locale.ROOT) },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${item.occasion} • ${item.season}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledIconButton(
                onClick = onAdvance,
                modifier = Modifier.size(40.dp),
                shape = CircleShape
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Advance Status",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
