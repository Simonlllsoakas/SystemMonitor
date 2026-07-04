package com.example.systemmonitor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun RealBatteryScreen() {
    val context = LocalContext.current
    var batteryPercent by remember { mutableStateOf(0) }
    var chargeStatus by remember { mutableStateOf("未知") }

    DisposableEffect(context) {
        // 保险兜底方案：先用现代 BatteryManager 直接抓一次
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val currentProp = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        if (currentProp > 0) {
            batteryPercent = currentProp
        }

        // 动态注册广播监听：动态计算比例，兼容不同厂商非 100 基准的魔改系统
        val batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.let {
                    val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                    val status = it.getIntExtra(BatteryManager.EXTRA_STATUS, -1)

                    Log.d("BatteryDebug", "接收到系统广播 -> level=$level, scale=$scale")

                    if (level != -1 && scale > 0) {
                        batteryPercent = (level * 100) / scale
                    }

                    chargeStatus = when (status) {
                        BatteryManager.BATTERY_STATUS_CHARGING -> "正在充电"
                        BatteryManager.BATTERY_STATUS_DISCHARGING -> "正在放电"
                        BatteryManager.BATTERY_STATUS_FULL -> "电量已满"
                        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "未在充电"
                        else -> "未知"
                    }
                }
            }
        }

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(batteryReceiver, filter)

        // 离开页面时注销监听，防止内存泄漏
        onDispose {
            context.unregisterReceiver(batteryReceiver)
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "当前真实电量: $batteryPercent%", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "当前充电状态: $chargeStatus", style = MaterialTheme.typography.bodyLarge)
    }
}