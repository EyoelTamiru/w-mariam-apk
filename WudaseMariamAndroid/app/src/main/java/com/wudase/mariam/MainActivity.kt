package com.wudase.mariam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.wudase.mariam.ui.theme.WudaseMariamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val partId = intent?.getStringExtra(EXTRA_PART_ID)
        setContent {
            WudaseMariamTheme {
                WudaseApp(initialPartId = partId)
            }
        }
    }

    companion object {
        const val EXTRA_PART_ID = "partId"
    }
}
