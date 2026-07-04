package com.example.systemmonitor

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DeviceInfoScreen() {

    val isRooted = remember {
        RootDetector.isDeviceRooted()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "Device Info",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                Text(
                    text = if (isRooted) {
                        "Root Status: ROOTED ⚠️"
                    } else {
                        "Root Status: NOT ROOTED ✅"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

