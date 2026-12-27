package com.wudase.mariam.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wudase.mariam.ReminderScheduler
import com.wudase.mariam.data.AppContent
import com.wudase.mariam.data.ReminderConfig
import com.wudase.mariam.data.ReminderPrefs

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderScreen(
    content: AppContent,
    lang: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var cfg by remember { mutableStateOf(ReminderPrefs.load(context)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* result handled by re-reading permission state on recomposition */ }
    var permissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 ||
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    var showTimePicker by remember { mutableStateOf(false) }
    val timeState = rememberTimePickerState(cfg.hour, cfg.minute, is24Hour = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Prayer reminder", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = content.ui("back", lang))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!permissionGranted) {
                OutlinedButton(onClick = {
                    if (Build.VERSION.SDK_INT >= 33) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }) {
                    Icon(Icons.Default.Notifications, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Allow notifications")
                }
                permissionGranted = Build.VERSION.SDK_INT < 33 ||
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context, Manifest.permission.POST_NOTIFICATIONS
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Enable daily reminder", Modifier.weight(1f))
                Switch(checked = cfg.enabled, onCheckedChange = { cfg = cfg.copy(enabled = it) })
            }

            OutlinedButton(
                onClick = { showTimePicker = true },
                enabled = cfg.enabled,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "Time: ${cfg.hour.toString().padStart(2, '0')}:${cfg.minute.toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            Text("Days", style = MaterialTheme.typography.titleSmall)
            val dayParts = (0..6).mapNotNull { dow ->
                content.parts.firstOrNull { it.dayOfWeek == dow }?.let { dow to it }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                dayParts.forEach { (dow, part) ->
                    FilterChip(
                        selected = dow in cfg.days,
                        enabled = cfg.enabled,
                        onClick = {
                            val s = cfg.days.toMutableSet()
                            if (dow in s) s.remove(dow) else s.add(dow)
                            cfg = cfg.copy(days = s)
                        },
                        label = { Text(part.dayNameIn(lang)) },
                    )
                }
            }

            Text("Remind me of", style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = cfg.partMode == "today", onClick = { cfg = cfg.copy(partMode = "today") }, enabled = cfg.enabled)
                Text("Today's prayer (Mon–Sun)")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = cfg.partMode == "daily", onClick = { cfg = cfg.copy(partMode = "daily") }, enabled = cfg.enabled)
                Text("Daily prayer (zeweter)")
            }

            Button(
                onClick = {
                    val saved = cfg.copy(lang = lang)
                    ReminderPrefs.save(context, saved)
                    if (saved.enabled) ReminderScheduler.enqueue(context) else ReminderScheduler.cancel(context)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Save reminder") }

            Text(
                "The reminder fires at the chosen time on selected days and opens the matching prayer. It survives reboots.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f),
            )
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    cfg = cfg.copy(hour = timeState.hour, minute = timeState.minute)
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
            text = { TimePicker(state = timeState) },
        )
    }
}
