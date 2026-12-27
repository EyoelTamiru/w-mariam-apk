package com.wudase.mariam.ui

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
    val context = LocalContext.current
    val body = part.bodyIn(lang).trim().let { s ->
        if (s.length > 1 && s.startsWith("\"") && s.endsWith("\"")) s.substring(1, s.length - 1).trim() else s
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(part.titleIn(lang), fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = content.ui("back", lang)) }
                },
                actions = {
                    IconButton(onClick = { onScaleChange((scale - 0.1f).coerceIn(0.8f, 1.8f)) }) {
                        Icon(Icons.Default.TextDecrease, "A-")
                    }
                    IconButton(onClick = { onScaleChange((scale + 0.1f).coerceIn(0.8f, 1.8f)) }) {
                        Icon(Icons.Default.TextIncrease, "A+")
                    }
                    IconButton(onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, part.titleIn(lang))
                            putExtra(Intent.EXTRA_TEXT, "${part.titleIn(lang)}\n\n$body")
                        }
                        context.startActivity(Intent.createChooser(send, content.ui("share", lang)))
                    }) { Icon(Icons.Default.Share, contentDescription = content.ui("share", lang)) }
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
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (part.headerIn(lang).isNotBlank()) {
                Text(
                    part.headerIn(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(14.dp))
            }
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = (18 * scale).sp, lineHeight = (32 * scale).sp),
                    modifier = Modifier.padding(20.dp),
                )
            }
        }
    }
}
