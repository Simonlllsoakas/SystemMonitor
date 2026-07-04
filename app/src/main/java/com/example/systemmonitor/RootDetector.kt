package com.example.systemmonitor

import java.io.BufferedReader
import java.io.InputStreamReader

object RootDetector {

    fun isDeviceRooted(): Boolean {

        return checkSuBinary() ||
                checkWhichSu() ||
                checkBuildTags()
    }

    private fun checkSuBinary(): Boolean {
        val paths = arrayOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/app/Superuser.apk"
        )

        return paths.any { java.io.File(it).exists() }
    }

    private fun checkWhichSu(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("which", "su"))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val result = reader.readLine()
            result != null
        } catch (e: Exception) {
            false
        }
    }

    private fun checkBuildTags(): Boolean {
        return try {
            val tags = android.os.Build.TAGS
            tags != null && tags.contains("test-keys")
        } catch (e: Exception) {
            false
        }
    }
}

