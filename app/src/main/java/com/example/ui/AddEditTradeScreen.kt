package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.Trade
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTradeScreen(
    tradeId: Int,
    viewModel: TradeViewModel,
    onNavigateBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var date by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    var time by remember { mutableStateOf(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())) }
    var pair by remember { mutableStateOf("") }
    var position by remember { mutableStateOf("Buy") }
    var timeframe by remember { mutableStateOf("H1") }
    var setups by remember { mutableStateOf("") }
    var strategy by remember { mutableStateOf("") }
    var isValidated by remember { mutableStateOf(false) }
    var images by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedImageUri by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(tradeId) {
        if (tradeId != -1) {
            viewModel.getTradeById(tradeId)?.let {
                date = it.date
                time = it.time
                pair = it.pair
                position = it.position
                timeframe = it.timeframe
                setups = it.setups
                strategy = it.strategy
                isValidated = it.isValidated
                images = it.chartImagesUris
            }
        }
    }

    val pickMultipleMedia = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(5)) { uris ->
        if (uris.isNotEmpty()) {
            val newUris = uris.map { uri ->
                val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
                try {
                    context.contentResolver.takePersistableUriPermission(uri, flag)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                uri.toString()
            }
            images = images + newUris
        }
    }

    val timeframesList = listOf("M1", "M5", "M10", "M15", "M30", "H1", "H2", "H4", "D1", "1W", "1M")
    val positionsList = listOf("Buy", "Sell")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (tradeId == -1) "Add Trade" else "Edit Trade") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        val newTrade = Trade(
                            id = if (tradeId == -1) 0 else tradeId,
                            date = date,
                            time = time,
                            pair = pair,
                            position = position,
                            timeframe = timeframe,
                            chartImagesUris = images,
                            setups = setups,
                            strategy = strategy,
                            isValidated = isValidated
                        )
                        viewModel.saveTrade(newTrade)
                        onNavigateBack()
                    }) {
                        Text("SAVE", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Time (HH:MM)") },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = pair,
                onValueChange = { pair = it.uppercase() },
                label = { Text("Pair / Asset (e.g., EURUSD)") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Position", style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                positionsList.forEach { pos ->
                    val isSelected = position == pos
                    FilterChip(
                        selected = isSelected,
                        onClick = { position = pos },
                        label = { Text(pos) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (pos == "Buy") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                            selectedLabelColor = if (pos == "Buy") MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                        )
                    )
                }
            }

            Text("Timeframe", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(timeframesList) { tf ->
                    FilterChip(
                        selected = timeframe == tf,
                        onClick = { timeframe = tf },
                        label = { Text(tf) }
                    )
                }
            }

            OutlinedTextField(
                value = setups,
                onValueChange = { setups = it },
                label = { Text("Setups / Confluences") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = strategy,
                onValueChange = { strategy = it },
                label = { Text("Strategy") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Trade Validated?", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        Text("Was it a winning trade?", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = isValidated,
                        onCheckedChange = { isValidated = it }
                    )
                }
            }

            Text("Chart Images", style = MaterialTheme.typography.labelLarge)
            Button(
                onClick = { pickMultipleMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
            ) {
                Text("Add Images (Max 5)")
            }

            if (images.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(images) { imageUri ->
                        AsyncImage(
                            model = Uri.parse(imageUri),
                            contentDescription = "Chart Image",
                            modifier = Modifier
                                .size(120.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedImageUri = imageUri },
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
            
            if(tradeId != -1) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = {
                        viewModel.deleteTrade(tradeId)
                        onNavigateBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Trade")
                }
            }
        }
    }

    if (selectedImageUri != null) {
        Dialog(
            onDismissRequest = { selectedImageUri = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AsyncImage(
                    model = Uri.parse(selectedImageUri),
                    contentDescription = "Full Screen Chart Image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                IconButton(
                    onClick = { selectedImageUri = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close full screen",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
