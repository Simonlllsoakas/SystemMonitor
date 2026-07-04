package com.example.systemmonitor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.regex.Pattern

@Composable
fun CpuScreen() {
    // 状态：当前总 CPU 使用率
    var cpuUsage by remember { mutableStateOf(0) }

    // 持续循环读取
    LaunchedEffect(Unit) {
        while (true) {
            // top 命令是耗时操作，必须切到 Dispatchers.IO（子线程）中执行，否则会导致界面卡顿
            val realCpu = withContext(Dispatchers.IO) {
                readCpuUsageFromTop()
            }
            if (realCpu >= 0) {
                cpuUsage = realCpu
            }
            // 每 2 秒刷新一次（建议不要频率太高，top 命令比较消耗资源）
            delay(2000)
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "CPU 实际总使用率: $cpuUsage%",
            style = MaterialTheme.typography.headlineMedium
        )
    }
}

/**
 * 通过执行系统的 top 命令解析当前的 CPU 使用率
 */
private fun readCpuUsageFromTop(): Int {
    var process: Process? = null
    var reader: BufferedReader? = null
    try {
        // -n 1 表示只执行一次
        process = Runtime.getRuntime().exec("top -n 1")
        reader = BufferedReader(InputStreamReader(process.inputStream))
        var line: String?

        while (reader.readLine().also { line = it } != null) {
            val currentLine = line ?: ""
            // 寻找包含 "User"、"System"、"IOW" 或 "idle" 的 CPU 统计行
            // 现代 Android 的 top 输出格式通常类似: User 15%, System 10%, IOW 0%, IRQ 0%...
            if (currentLine.contains("User") && currentLine.contains("System")) {
                return parseCpuOutput(currentLine)
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        reader?.close()
        process?.destroy()
    }
    return -1
}

/**
 * 核心解析逻辑
 */
private fun parseCpuOutput(line: String): Int {
    try {
        // 使用正则表达式提取 User 和 System 后面的百分比数字
        val pattern = Pattern.compile("User\\s+(\\d+)%?,\\s+System\\s+(\\d+)%")
        val matcher = pattern.matcher(line)
        if (matcher.find()) {
            val user = matcher.group(1)?.toIntOrNull() ?: 0
            val system = matcher.group(2)?.toIntOrNull() ?: 0
            // 总使用率 = 用户空间使用率 + 系统空间使用率
            val total = user + system
            return total.coerceIn(0, 100) // 确保在 0~100 之间
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return -1
}
