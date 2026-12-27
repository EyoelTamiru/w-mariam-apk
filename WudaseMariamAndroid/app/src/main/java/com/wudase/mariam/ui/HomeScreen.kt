package com.wudase.mariam.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wudase.mariam.R
import com.wudase.mariam.data.AppContent
import com.wudase.mariam.data.Part
import com.wudase.mariam.data.ReminderPrefs
import com.wudase.mariam.ui.theme.Gold
import com.wudase.mariam.ui.theme.TodayBg
import com.wudase.mariam.ui.theme.TodayBgDark
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    content: AppContent,
    lang: String,
    dark: Boolean,
    onLangChange: (String) -> Unit,
    onThemeToggle: () -> Unit,
    onOpen: (String) -> Unit,
    onOpenReminder: () -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    var langMenu by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    var remEnabled by remember { mutableStateOf(ReminderPrefs.load(context).enabled) }
    val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1 // 0=Sunday

    // flat ordered list: daily, weekdays, specials — no section titles
    val ordered = listOf(
        content.parts.filter { it.id == "zeweter" },
        content.parts.filter { it.dayOfWeek != null },
        content.parts.filter { it.id != "zeweter" && it.dayOfWeek == null },
    ).flatten()

    val filtered = ordered.filter { p ->
        query.isBlank() ||
            (p.titleIn(lang) + " " + p.headerIn(lang) + " " + p.bodyIn(lang)).lowercase().contains(query.lowercase())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (lang == "en") content.appName else content.appNameAm, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (lang == "en") "Praise of Mary · EOTC" else content.appNameAm,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { langMenu = true }) { Icon(Icons.Default.Language, contentDescription = content.ui("language", lang)) }
                    DropdownMenu(expanded = langMenu, onDismissRequest = { langMenu = false }) {
                        content.languages.filter { it.code != "en" }.forEach { l ->
                            DropdownMenuItem(
                                text = { Text(l.label) },
                                onClick = { onLangChange(l.code); langMenu = false },
                                trailingIcon = if (l.code == lang) {
                                    { Text("✓") }
                                } else null,
                            )
                        }
                    }
                    IconButton(onClick = onThemeToggle) { Icon(Icons.Default.DarkMode, contentDescription = "Theme") }
                    IconButton(onClick = onOpenReminder) { Icon(Icons.Default.Notifications, contentDescription = "Prayer reminder") }
                },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    placeholder = { Text(content.ui("searchPh", lang)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                )
                LazyColumn(Modifier.fillMaxSize()) {
                    item {
                        CoverCard(
                            content = content,
                            lang = lang,
                            remEnabled = remEnabled,
                            remTime = run {
                                val c = ReminderPrefs.load(context)
                                "${c.hour.toString().padStart(2, '0')}:${c.minute.toString().padStart(2, '0')}"
                            },
                            reminderLabel = content.ui("reminder", lang),
                            onOpenReminder = {
                                onOpenReminder()
                                remEnabled = ReminderPrefs.load(context).enabled
                            },
                        )
                    }
                    itemsIndexed(filtered) { i, p ->
                        PartCard(
                            index = i + 1,
                            part = p,
                            lang = lang,
                            isToday = p.dayOfWeek == today,
                            todayLabel = content.ui("today", lang),
                            dark = dark,
                            onClick = { onOpen(p.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CoverCard(
    content: AppContent,
    lang: String,
    remEnabled: Boolean,
    remTime: String,
    reminderLabel: String,
    onOpenReminder: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 22.dp, bottom = 10.dp),
    ) {
        Text(
            if (lang == "en") content.appName else content.appNameAm,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            if (lang == "en") "Praise of Mary · Ethiopian Orthodox Tewahedo Church" else content.appNameAm,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f),
        )
        Button(
            onClick = onOpenReminder,
            modifier = Modifier.padding(top = 14.dp),
            shape = MaterialTheme.shapes.extraLarge,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
            ),
        ) {
            Icon(Icons.Default.Notifications, null)
            Spacer(Modifier.width(8.dp))
            Text(if (remEnabled) "$reminderLabel: $remTime ✓" else reminderLabel)
        }
    }
}

@Composable
private fun PartCard(
    index: Int,
    part: Part,
    lang: String,
    isToday: Boolean,
    todayLabel: String,
    dark: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (isToday) (if (dark) TodayBgDark else TodayBg) else MaterialTheme.colorScheme.surfaceContainer
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = bg.copy(alpha = 0.92f)),
        shape = MaterialTheme.shapes.large,
        border = if (isToday) androidx.compose.foundation.BorderStroke(2.dp, Gold) else null,
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("$index", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                }
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(part.titleIn(lang), fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                if (part.headerIn(lang).isNotBlank())
                    Text(part.headerIn(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f))
                if (isToday) Text(todayLabel, style = MaterialTheme.typography.labelSmall, color = Gold, fontWeight = FontWeight.Bold)
            }
        }
    }
}
