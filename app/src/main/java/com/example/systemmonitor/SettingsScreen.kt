package com.example.systemmonitor

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current

    // 区域选择卡片的状态管理
    var expanded by remember { mutableStateOf(false) }
    val regions = listOf(
        "Global Auto (Recommended)",
        "North America Core (Virginia)",
        "Europe Core (Frankfurt)",
        "Asia Pacific East (Tokyo)",
        "Cyberpunk Secret Node (DarkNet)"
    )
    var selectedRegion by remember { mutableStateOf(regions[0]) }

    val oceanGradientBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFE0F2FE), Color(0xFFBAE6FD), Color(0xFFCCFBF1))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("System Settings", color = Color(0xFF0369A1)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF0369A1)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFE0F2FE))
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(oceanGradientBrush)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. 云端监控节点/地区选择
                item {
                    Text("Cloud Monitor Node", style = MaterialTheme.typography.titleMedium, color = Color(0xFF0284C7))
                }
                item {
                    SettingCard {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text("Data Synchronization Region", style = MaterialTheme.typography.titleMedium, color = Color(0xFF0F172A))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Select a local telemetry node to accelerate system diagnostic speed.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                            Spacer(modifier = Modifier.height(12.dp))

                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedRegion,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF0284C7),
                                        unfocusedBorderColor = Color.LightGray
                                    )
                                )
                                ExposedDropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    regions.forEach { region ->
                                        DropdownMenuItem(
                                            text = { Text(region) },
                                            onClick = {
                                                selectedRegion = region
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. 通用与语言
                item {
                    Text("General & Language", style = MaterialTheme.typography.titleMedium, color = Color(0xFF0284C7))
                }
                item {
                    SettingCard {
                        Column {
                            Text("App Language", style = MaterialTheme.typography.titleMedium, color = Color(0xFF0F172A))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Forced English (Default)", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                        }
                    }
                }

                // 3. 权限管理
                item {
                    Text("Permissions Management", style = MaterialTheme.typography.titleMedium, color = Color(0xFF0284C7))
                }
                item {
                    SettingCard {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text("If storage scan or location tracking fails, please grant permissions manually in system settings.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF0F172A))
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Open App Settings", color = Color.White)
                            }
                        }
                    }
                }

                // 4. 关于与【🔴 找回并升级的个人链接】
                item {
                    Text("About & Developer", style = MaterialTheme.typography.titleMedium, color = Color(0xFF0284C7))
                }
                item {
                    SettingCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Software Version", style = MaterialTheme.typography.bodyLarge, color = Color(0xFF0F172A))
                                Text("v1.0.0 (Stable)", style = MaterialTheme.typography.bodyLarge, color = Color(0xFF059669))
                            }

                            Divider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 1.dp)

                            // 🟢 这里就是为你重新加回并美化过的个人直达链接！
                            val annotatedLinkString = buildAnnotatedString {
                                append("Developer Profile: ")
                                // 💡 把下面的 URL 换成你自己的个人网站、GitHub、或者个人简历主页链接
                                pushStringAnnotation(tag = "MY_LINK", annotation = "https://github.com")
                                withStyle(style = SpanStyle(color = Color(0xFF0284C7), textDecoration = TextDecoration.Underline)) {
                                    append("Visit My Personal Space")
                                }
                                pop()
                            }

                            ClickableText(
                                text = annotatedLinkString,
                                style = MaterialTheme.typography.bodyLarge,
                                onClick = { offset ->
                                    annotatedLinkString.getStringAnnotations(tag = "MY_LINK", start = offset, end = offset)
                                        .firstOrNull()?.let { annotation ->
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(annotation.item))
                                            context.startActivity(intent)
                                        }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingCard(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

