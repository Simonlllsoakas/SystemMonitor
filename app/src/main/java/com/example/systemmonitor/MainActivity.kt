package com.example.systemmonitor

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // 1. 锁死英文
        setAppLocale(this, "en")

        super.onCreate(savedInstanceState)
        setContent {
            // 🔴 核心复原：调用你写好的包含整个系统大导航的组件！把你的主界面导航重新拉起来
            SystemMonitorApp()
        }
    }

    override fun attachBaseContext(newBase: Context) {
        val locale = Locale("en")
        Locale.setDefault(locale)
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    private fun setAppLocale(context: Context, languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = context.resources.configuration
        config.setLocale(locale)
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }
}