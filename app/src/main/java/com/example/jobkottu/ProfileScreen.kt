package com.example.jobkottu

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onAdminClick: () -> Unit,
    onLogout: () -> Unit,
    onPrivacyClick: () -> Unit
) {
    val context = LocalContext.current
    val appVersion = "1.0.0"
    var showAboutDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("👤 My Profile") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Surface(
                shape = androidx.compose.foundation.shape.CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(100.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "J",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "JobKottu", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(text = "Version $appVersion", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)

            Spacer(modifier = Modifier.height(32.dp))

            // Admin Section
            Text(text = "Administration", style = MaterialTheme.typography.labelLarge, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary)
            ProfileMenuItem(icon = Icons.Default.Settings, label = "Admin Panel", onClick = onAdminClick)
            ProfileMenuItem(
                icon = Icons.Default.ExitToApp,
                label = "Logout",
                onClick = onLogout
            )

            Spacer(modifier = Modifier.height(16.dp))

            // App Info Section
            Text(text = "About App", style = MaterialTheme.typography.labelLarge, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary)
            ProfileMenuItem(icon = Icons.Default.Share, label = "Share App", onClick = { shareApp(context) })
            ProfileMenuItem(icon = Icons.Default.Star, label = "Rate App", onClick = { openPlayStore(context) })
            ProfileMenuItem(
                icon = Icons.Default.Lock,
                label = "Privacy Policy",
                onClick = onPrivacyClick
            )

            ProfileMenuItem(
                icon = Icons.Default.Info,
                label = "About JobKottu",
                onClick = { showAboutDialog = true }
            )

            if (showAboutDialog) {
                AlertDialog(
                    onDismissRequest = { showAboutDialog = false },
                    title = { Text("About JobKottu") },
                    text = {
                        Text(
                            """
JobKottu

Version $appVersion

JobKottu helps users find the latest:

• AP Government Jobs
• Telangana Government Jobs
• Central Government Jobs

Features:
• Active & Upcoming Jobs
• Save Jobs
• Job Search
• Instant Updates

Disclaimer:
JobKottu is not affiliated with any government organization. All information is collected from official recruitment websites and public notifications. Users should verify details from official sources before applying.
                """.trimIndent()
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = { showAboutDialog = false }
                        ) {
                            Text("OK")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}





@Composable
fun ProfileMenuItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private fun shareApp(context: Context) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "Download JobKottu for latest alerts: https://play.google.com/store/apps/details?id=${context.packageName}")
    }
    context.startActivity(Intent.createChooser(intent, "Share via"))
}

private fun openPlayStore(context: Context) {
    val uri = Uri.parse("market://details?id=${context.packageName}")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    try { context.startActivity(intent) } catch (e: Exception) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")))
    }
}

private fun openUrl(context: Context, url: String) {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}
