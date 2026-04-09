package com.example.wardrobemodel2.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.wardrobemodel2.data.ClothingItem
import com.example.wardrobemodel2.data.ClothingType
import com.example.wardrobemodel2.ui.components.CameraView
import com.example.wardrobemodel2.ui.viewmodel.WardrobeViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.util.Locale

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddItemScreen(
    viewModel: WardrobeViewModel,
    onBack: () -> Unit
) {
    var capturedUri by remember { mutableStateOf<Uri?>(null) }
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)

    if (!cameraPermissionState.status.isGranted) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Text(
                "Camera permission is required to add items.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Button(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                Text("Request Permission")
            }
        }
    } else if (capturedUri == null) {
        CameraView(
            onImageCaptured = { capturedUri = it },
            onError = { /* Handle error */ }
        )
    } else {
        AddItemForm(
            imageUri = capturedUri!!,
            onSave = { item ->
                viewModel.addItem(item)
                onBack()
            },
            onBack = { capturedUri = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddItemForm(
    imageUri: Uri,
    onSave: (ClothingItem) -> Unit,
    onBack: () -> Unit
) {
    var type by remember { mutableStateOf(ClothingType.SHIRT) }
    var colorHex by remember { mutableStateOf("#") }
    var occasion by remember { mutableStateOf("") }
    var season by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Categorize Item") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Category",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClothingType.entries.forEach { clothingType ->
                    FilterChip(
                        selected = type == clothingType,
                        onClick = { type = clothingType },
                        label = { 
                            Text(clothingType.name.lowercase().replaceFirstChar { it.titlecase(Locale.ROOT) }) 
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            OutlinedTextField(
                value = colorHex,
                onValueChange = { colorHex = it },
                label = { Text("Color (Hex)") },
                placeholder = { Text("#FFFFFF") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = occasion,
                onValueChange = { occasion = it },
                label = { Text("Occasion") },
                placeholder = { Text("e.g. Casual, Formal") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = season,
                onValueChange = { season = it },
                label = { Text("Season") },
                placeholder = { Text("e.g. Summer, All Season") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(40.dp))
            
            Button(
                onClick = {
                    if (occasion.isNotBlank() && season.isNotBlank()) {
                        onSave(
                            ClothingItem(
                                imageUri = imageUri.toString(),
                                type = type,
                                colorHex = colorHex,
                                occasion = occasion,
                                season = season
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                enabled = occasion.isNotBlank() && season.isNotBlank()
            ) {
                Text("Save to Wardrobe", modifier = Modifier.padding(8.dp))
            }
        }
    }
}
