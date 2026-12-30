package com.wudase.mariam

import android.app.Application
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wudase.mariam.data.AppContent
import com.wudase.mariam.data.ContentRepository
import com.wudase.mariam.data.ReminderPrefs
import com.wudase.mariam.ui.HomeScreen
import com.wudase.mariam.ui.ReaderScreen
import com.wudase.mariam.ui.ReminderScreen
import com.wudase.mariam.ui.theme.WudaseMariamTheme
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {
    var content by mutableStateOf<AppContent?>(null)
        private set

    init {
        MainScope().launch {
            content = ContentRepository.load(app)
        }
    }
}

@Composable
fun WudaseApp(
    initialPartId: String? = null,
    vm: AppViewModel = viewModel(),
) {
    val context = LocalContext.current
    val content = vm.content
    if (content == null) {
        androidx.compose.material3.Text("Loading…", modifier = androidx.compose.ui.Modifier.padding(24.dp))
        return
    }

    var lang by rememberSaveable { mutableStateOf(content.defaultLanguage) }
    val systemDark = isSystemInDarkTheme()
    var dark by rememberSaveable { mutableStateOf(systemDark) }
    var scale by rememberSaveable { mutableStateOf(1f) }

    WudaseMariamTheme(darkTheme = dark) {
        val nav = rememberNavController()

        // deep link from a prayer-reminder notification
        LaunchedEffect(content, initialPartId) {
            if (initialPartId != null) {
                nav.navigate("reader/$initialPartId")
            }
        }

        NavHost(navController = nav, startDestination = "home") {
            composable("home") {
                HomeScreen(
                    content = content,
                    lang = lang,
                    dark = dark,
                    onLangChange = {
                        lang = it
                        ReminderPrefs.setLang(context, it)
                    },
                    onThemeToggle = { dark = !dark },
                    onOpen = { id -> nav.navigate("reader/$id") },
                    onOpenReminder = { nav.navigate("reminder") },
                )
            }
            composable(
                "reader/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { backStack ->
                val part = content.parts.firstOrNull { it.id == backStack.arguments?.getString("id") }
                if (part != null) {
                    ReaderScreen(
                        content = content,
                        part = part,
                        lang = lang,
                        scale = scale,
                        onScaleChange = { scale = it },
                        onBack = { nav.popBackStack() },
                    )
                }
            }
            composable("reminder") {
                ReminderScreen(
                    content = content,
                    lang = lang,
                    onBack = { nav.popBackStack() },
                )
            }
        }
    }
}
