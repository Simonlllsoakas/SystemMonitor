package com.example.systemmonitor

import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.regex.Pattern

object PingUtil {
    /**
     * 执行底层 Ping 命令
     * @param host 可以是域名（如 baidu.com）或 IP（如 223.5.5.5）
     * @param count 发送测试包的数量
     * @return 平均延迟(ms)，如果失败则返回 -1f
     */
    fun getAvgPingDelay(host: String, count: Int): Float {
        val cmd = "/system/bin/ping -c $count -w 5 $host"
        var process: Process? = null
        var reader: BufferedReader? = null

        try {
            process = Runtime.getRuntime().exec(cmd)
            reader = BufferedReader(InputStreamReader(process.inputStream))
            var line: String?
            val output = StringBuilder()

            while (reader.readLine().also { line = it } != null) {
                output.append(line).append("\n")
            }

            val status = process.waitFor()
            if (status == 0) {
                return parseAvgDelay(output.toString())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            reader?.close()
            process?.destroy()
        }
        return -1f
    }

    private fun parseAvgDelay(pingOutput: String): Float {
        try {
            val pattern = Pattern.compile("rtt min/avg/max/mdev = ([0-9.]+)/([0-9.]+)/([0-9.]+)/([0-9.]+) ms")
            val matcher = pattern.matcher(pingOutput)
            if (matcher.find()) {
                return matcher.group(2)?.toFloatOrNull() ?: -1f
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return -1f
    }
}

