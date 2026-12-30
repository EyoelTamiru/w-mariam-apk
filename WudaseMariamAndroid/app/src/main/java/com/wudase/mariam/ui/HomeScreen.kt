package com.wudase.mariam.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    var langMenu by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    var remEnabled by remember { mutableStateOf(ReminderPrefs.load(context).enabled) }
    val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1 // 0=Sunday

    // Keep the daily prayer first, then the weekday cycle, followed by special prayers.
    // Melka Eyesus and Melka Edom are intentionally omitted from the home list.
    val ordered = remember(content.parts) {
        listOf(
            content.parts.filter { it.id == "zeweter" },
            content.parts.filter { it.dayOfWeek == 0 },
            content.parts.filter { it.dayOfWeek != null && it.dayOfWeek in 1..6 },
            content.parts.filter { it.id != "zeweter" && it.dayOfWeek == null },
        ).flatten().filterNot { it.id == "melka-eyesus" || it.id == "melka-edom" }
    }

    val reminderPrefs = remember(remEnabled) { ReminderPrefs.load(context) }
    val reminderTime = "${reminderPrefs.hour.toString().padStart(2, '0')}:${reminderPrefs.minute.toString().padStart(2, '0')}"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (lang == "en") content.appName else content.appNameAm,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    IconButton(onClick = { langMenu = true }) {
                        Icon(Icons.Default.Language, contentDescription = content.ui("language", lang))
                    }
                    DropdownMenu(expanded = langMenu, onDismissRequest = { langMenu = false }) {
                        content.languages.filter { it.code != "en" }.forEach { language ->
                            DropdownMenuItem(
                                text = { Text(language.label) },
                                onClick = { onLangChange(language.code); langMenu = false },
                                trailingIcon = if (language.code == lang) ({ Text("✓") }) else null,
                            )
                        }
                    }
                    IconButton(onClick = onThemeToggle) {
                        Icon(Icons.Default.DarkMode, contentDescription = "Theme")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "reminder-card") {
                ReminderCard(
                    label = content.ui("reminder", lang),
                    offLabel = content.ui("reminderOff", lang),
                    time = reminderTime,
                    enabled = remEnabled,
                    onClick = {
                        onOpenReminder()
                        remEnabled = ReminderPrefs.load(context).enabled
                    },
                )
            }
            item(key = "section-heading") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (lang == "gez") "ክፍለ ጸሎት" else "የጸሎት ክፍሎች",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.width(12.dp))
                    HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
            items(ordered, key = { it.id }) { part ->
                PartCard(
                    part = part,
                    lang = lang,
                    isToday = part.dayOfWeek == today,
                    dark = dark,
                    onClick = { onOpen(part.id) },
                )
            }
        }
    }
}

@Composable
private fun ReminderCard(
    label: String,
    offLabel: String,
    time: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (enabled) time else offLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text("›", fontSize = 26.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PartCard(
    part: Part,
    lang: String,
    isToday: Boolean,
    dark: Boolean,
    onClick: () -> Unit,
) {
    val background = if (isToday) {
        if (dark) TodayBgDark else TodayBg
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val title = if (part.dayOfWeek != null) part.dayNameIn(lang) else part.titleIn(lang)

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = background.copy(alpha = 0.96f)),
        shape = MaterialTheme.shapes.large,
        border = if (isToday) BorderStroke(1.5.dp, Gold) else null,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .padding(start = 16.dp, top = 14.dp, end = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(10.dp))
            Text("›", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
