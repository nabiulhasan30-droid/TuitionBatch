package com.tuitionbatch.app.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import com.tuitionbatch.app.TuitionBatchApp
import com.tuitionbatch.app.data.backup.BackupManager
import com.tuitionbatch.app.ui.theme.AppThemeConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupSyncDialog(
    themeConfig: AppThemeConfig,
    onSettingsRestored: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as TuitionBatchApp
    val cloudSyncManager = app.cloudSyncManager
    val database = app.database
    val scope = rememberCoroutineScope()

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isSuccessStatus by remember { mutableStateOf(true) }
    var isLocalBusy by remember { mutableStateOf(false) }

    val currentUser = cloudSyncManager.currentUser
    val isSyncing = cloudSyncManager.isSyncing || isLocalBusy
    val lastBackupTime = cloudSyncManager.lastBackupTime

    // Google Sign-In Launcher
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            try {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                val account = task.getResult(ApiException::class.java)
                if (account != null) {
                    scope.launch {
                        cloudSyncManager.handleSignInResult(account) { ok, msg ->
                            isSuccessStatus = ok
                            statusMessage = msg
                        }
                    }
                }
            } catch (e: ApiException) {
                isSuccessStatus = false
                statusMessage = "সাইন-ইন ব্যর্থ (কোড: ${e.statusCode})"
            }
        } else {
            isSuccessStatus = false
            statusMessage = "সাইন-ইন বাতিল করা হয়েছে"
        }
    }

    // Local JSON Export Launcher
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            isLocalBusy = true
            scope.launch {
                try {
                    val json = BackupManager.exportBackupJson(context, database)
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                    val now = SimpleDateFormat("d/M/yyyy HH:mm", Locale.getDefault()).format(Date())
                    BackupManager.setLastBackupTime(context, now)
                    isSuccessStatus = true
                    statusMessage = "✅ লোকাল JSON ব্যাকআপ সেভ হয়েছে!"
                } catch (e: Exception) {
                    isSuccessStatus = false
                    statusMessage = "ব্যাকআপ সেভ ব্যর্থ: ${e.localizedMessage ?: e.message}"
                } finally {
                    isLocalBusy = false
                }
            }
        }
    }

    // Local JSON Import Launcher
    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            isLocalBusy = true
            scope.launch {
                try {
                    val jsonStr = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                            it.readText()
                        } ?: ""
                    }
                    val ok = BackupManager.importBackupJson(context, database, jsonStr)
                    if (ok) {
                        onSettingsRestored()
                        isSuccessStatus = true
                        statusMessage = "✅ JSON ফাইল থেকে সব ডেটা ও সেটিংস রিস্টোর হয়েছে!"
                    } else {
                        isSuccessStatus = false
                        statusMessage = "সঠিক TuitionBatch ব্যাকআপ ফাইল নয়।"
                    }
                } catch (e: Exception) {
                    isSuccessStatus = false
                    statusMessage = "রিস্টোর ব্যর্থ: ${e.localizedMessage ?: e.message}"
                } finally {
                    isLocalBusy = false
                }
            }
        }
    }

    Dialog(
        onDismissRequest = { if (!isSyncing) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(22.dp),
            color = if (themeConfig.isDark) Color(0xFF0F172A) else Color.White,
            border = BorderStroke(1.dp, themeConfig.primary.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(themeConfig.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = themeConfig.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "অনলাইন ব্যাকআপ ও রিস্টোর",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = themeConfig.textPrimary
                            )
                            Text(
                                text = "রুটিন, শিক্ষার্থী, হাজিরা, ফি ও সেটিংস",
                                style = MaterialTheme.typography.labelSmall,
                                color = themeConfig.textSecondary
                            )
                        }
                    }

                    IconButton(onClick = { if (!isSyncing) onDismiss() }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = themeConfig.textSecondary
                        )
                    }
                }

                if (isSyncing) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = themeConfig.primary
                    )
                }

                // Status Message Banner
                statusMessage?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSuccessStatus) {
                            Color(0xFF10B981).copy(alpha = 0.15f)
                        } else {
                            Color(0xFFEF4444).copy(alpha = 0.15f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isSuccessStatus) Color(0xFF10B981) else Color(0xFFEF4444)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            color = if (isSuccessStatus) Color(0xFF10B981) else Color(0xFFEF4444),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Google Cloud Sync Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = themeConfig.cardBackground.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, themeConfig.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "☁️ Google ক্লাউড সিঙ্ক (PromptEdge স্টাইল)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = themeConfig.primary
                        )

                        if (!cloudSyncManager.isFirebaseConfigured) {
                            Text(
                                text = "অনলাইন ক্লাউড সিঙ্ক চালু করতে Firebase Console থেকে `com.tuitionbatch.app`-এর জন্য `google-services.json` ফাইলটি `app/` ফোল্ডারে যোগ করতে হবে। আপাতত নিচের লোকাল JSON ব্যাকআপ ব্যবহার করতে পারবেন।",
                                fontSize = 12.sp,
                                color = themeConfig.textSecondary,
                                lineHeight = 18.sp
                            )
                        } else if (currentUser == null) {
                            Text(
                                text = "Google অ্যাকাউন্ট দিয়ে সাইন-ইন করলে প্রতি ৫ মিনিটে অটো-ব্যাকআপ হবে এবং যেকোনো ফোনে রিস্টোর করতে পারবেন।",
                                fontSize = 12.sp,
                                color = themeConfig.textSecondary
                            )
                            Button(
                                onClick = {
                                    cloudSyncManager.getSignInIntent()?.let { intent ->
                                        googleSignInLauncher.launch(intent)
                                    }
                                },
                                enabled = !isSyncing,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = themeConfig.primary)
                            ) {
                                Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Google দিয়ে সাইন-ইন করুন", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            // Signed-in user details
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentUser.displayName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = themeConfig.textPrimary
                                    )
                                    Text(
                                        text = currentUser.email,
                                        fontSize = 12.sp,
                                        color = themeConfig.textSecondary
                                    )
                                    Text(
                                        text = "শেষ ব্যাকআপ: $lastBackupTime • অটো-সিঙ্ক চালু",
                                        fontSize = 11.sp,
                                        color = themeConfig.primary
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            cloudSyncManager.signOut {
                                                isSuccessStatus = true
                                                statusMessage = "সাইন-আউট সম্পন্ন হয়েছে"
                                            }
                                        }
                                    },
                                    enabled = !isSyncing
                                ) {
                                    Text("সাইন-আউট", color = Color(0xFFEF4444), fontSize = 12.sp)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            cloudSyncManager.backupToCloud(silent = false) { ok, msg ->
                                                isSuccessStatus = ok
                                                statusMessage = msg
                                            }
                                        }
                                    },
                                    enabled = !isSyncing,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = themeConfig.primary)
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ব্যাকআপ নিন", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            cloudSyncManager.restoreFromCloud(silent = false) { ok, msg ->
                                                isSuccessStatus = ok
                                                statusMessage = msg
                                            }
                                        }
                                    },
                                    enabled = !isSyncing,
                                    modifier = Modifier.weight(1f),
                                    border = BorderStroke(1.dp, themeConfig.primary)
                                ) {
                                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp), tint = themeConfig.primary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("রিস্টোর করুন", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = themeConfig.primary)
                                }
                            }
                        }
                    }
                }

                // Local JSON Backup & Restore Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = themeConfig.cardBackground.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, themeConfig.secondary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "📁 লোকাল ফাইল ব্যাকআপ (JSON)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = themeConfig.secondary
                        )
                        Text(
                            text = "রুটিন, শিক্ষার্থী, হাজিরা, ফি, নোটস ও থিম সেটিংস একটি JSON ফাইলে সেভ করুন বা ফাইল থেকে ফিরিয়ে আনুন।",
                            fontSize = 12.sp,
                            color = themeConfig.textSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
                                    exportJsonLauncher.launch("TuitionBatch_Backup_$stamp.json")
                                },
                                enabled = !isSyncing,
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, themeConfig.secondary)
                            ) {
                                Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp), tint = themeConfig.secondary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("এক্সপোর্ট", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = themeConfig.secondary)
                            }

                            OutlinedButton(
                                onClick = {
                                    importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                enabled = !isSyncing,
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, themeConfig.accent)
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp), tint = themeConfig.accent)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ইমপোর্ট", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = themeConfig.accent)
                            }
                        }
                    }
                }
            }
        }
    }
}
