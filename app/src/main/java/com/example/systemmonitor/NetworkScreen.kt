package com.example.systemmonitor

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun NetworkScreen() {
    var pingResult by remember { mutableStateOf("正在初始化...") }
    var currentTarget by remember { mutableStateOf("百度 (baidu.com)") }

    LaunchedEffect(Unit) {
        while (true) {
            pingResult = "正在测试延迟..."
            // 优先测试百度
            var delayValue = withContext(Dispatchers.IO) {
                PingUtil.getAvgPingDelay("baidu.com", 3)
            }
            // 兜底：百度不通则切到阿里IP
            if (delayValue < 0) {
                currentTarget = "阿里云公共 DNS (223.5.5.5)"
                delayValue = withContext(Dispatchers.IO) {
                    PingUtil.getAvgPingDelay("223.5.5.5", 3)
                }
            } else {
                currentTarget = "百度 (baidu.com)"
            }

            pingResult = if (delayValue >= 0) "${delayValue} ms" else "测试失败 (网络未连接)"
            delay(5000) // 每5秒测一次
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "网络延迟测试", style = MaterialTheme.typography.titleMedium)
            Text(text = "测试目标: $currentTarget", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = pingResult, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

