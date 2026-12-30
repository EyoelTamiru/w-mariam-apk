package com.wudase.mariam.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wudase.mariam.data.AppContent
import com.wudase.mariam.data.Part

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    content: AppContent,
    part: Part,
    lang: String,
    scale: Float,
    onScaleChange: (Float) -> Unit,
    onBack: () -> Unit,
) {
    val body = part.bodyIn(lang).trim().let { text ->
        if (text.length > 1 && text.startsWith("\"") && text.endsWith("\"")) {
            text.substring(1, text.length - 1).trim()
        } else {
            text
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(content.ui("reader", lang), fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = content.ui("back", lang))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = part.titleIn(lang),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = { onScaleChange((scale - 0.1f).coerceIn(0.8f, 1.8f)) },
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 0.dp),
                ) {
                    Text("A−", fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { onScaleChange((scale + 0.1f).coerceIn(0.8f, 1.8f)) },
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 0.dp),
                ) {
                    Text("A+", fontWeight = FontWeight.SemiBold)
                }
            }
            if (part.headerIn(lang).isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = part.headerIn(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = (18 * scale).sp,
                        lineHeight = (32 * scale).sp,
                    ),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                )
            }
        }
    }
}
