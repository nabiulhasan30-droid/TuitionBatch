package com.tuitionbatch.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tuitionbatch.app.TuitionBatchApp
import com.tuitionbatch.app.data.local.entity.BatchEntity
import com.tuitionbatch.app.data.local.entity.StudentEntity
import com.tuitionbatch.app.notification.AlarmScheduler
import java.util.Calendar

data class BatchContactEntry(
    val studentId: Long = 0L,
    val name: String = "",
    val phone: String = "",
    val existingStudent: StudentEntity? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBatchDialog(
    initialBatch: BatchEntity? = null,
    onDismiss: () -> Unit,
    onSave: (BatchEntity) -> Unit = {},
    onSaveWithContacts: ((BatchEntity, List<BatchContactEntry>, List<Long>) -> Unit)? = null
) {
    val context = LocalContext.current
    val app = context.applicationContext as TuitionBatchApp
    var name by remember { mutableStateOf(initialBatch?.name ?: "") }
    var subject by remember { mutableStateOf(initialBatch?.subject ?: "") }
    var grade by remember { mutableStateOf(initialBatch?.grade ?: "") }
    var monthlyFeeStr by remember {
        mutableStateOf(initialBatch?.monthlyFee?.let { if (it > 0) it.toInt().toString() else "" } ?: "")
    }
    var location by remember { mutableStateOf(initialBatch?.location ?: "Offline / Home") }
    var durationMinutes by remember { mutableIntStateOf(initialBatch?.durationMinutes ?: 60) }

    var selectedDays by remember {
        mutableStateOf(initialBatch?.daysOfWeek ?: listOf(Calendar.SATURDAY, Calendar.MONDAY, Calendar.WEDNESDAY))
    }

    var defaultHour by remember { mutableIntStateOf(initialBatch?.startTimeHour ?: 8) }
    var defaultMinute by remember { mutableIntStateOf(initialBatch?.startTimeMinute ?: 0) }

    var useCustomDayTimes by remember {
        mutableStateOf(initialBatch?.dayTimes?.isNotEmpty() == true)
    }
    var perDayTimes by remember {
        mutableStateOf(initialBatch?.dayTimes ?: emptyMap())
    }

    var selectedColor by remember { mutableStateOf(initialBatch?.colorHex ?: "#1E40AF") }

    // Manual Alarm & Custom Tone states (OFF by default)
    var alarmEnabled by remember { mutableStateOf(initialBatch?.alarmEnabled ?: false) }
    var alarmOffsetMinutes by remember { mutableIntStateOf(initialBatch?.alarmOffsetMinutes ?: 15) }
    var alarmToneUri by remember { mutableStateOf(initialBatch?.alarmToneUri ?: "") }
    var alarmToneTitle by remember { mutableStateOf(initialBatch?.alarmToneTitle ?: "Default Alarm") }
    var alarmEnabledDays by remember {
        mutableStateOf(
            if (initialBatch != null && initialBatch.alarmEnabled) {
                initialBatch.alarmEnabledDays.ifEmpty { initialBatch.daysOfWeek }
            } else {
                emptyList()
            }
        )
    }
    var useCustomDayAlarms by remember {
        mutableStateOf(initialBatch?.dayAlarmTimes?.isNotEmpty() == true)
    }
    var perDayAlarmTimes by remember {
        mutableStateOf(initialBatch?.dayAlarmTimes ?: emptyMap())
    }
    var alarmPickerTargetDay by remember { mutableStateOf<Int?>(null) }
    var customOffsetStr by remember {
        mutableStateOf(
            if ((initialBatch?.alarmOffsetMinutes ?: 15) !in listOf(0, 5, 10, 15, 30)) {
                (initialBatch?.alarmOffsetMinutes ?: 15).toString()
            } else ""
        )
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val pickedUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (pickedUri != null) {
                alarmToneUri = pickedUri.toString()
                alarmToneTitle = try {
                    RingtoneManager.getRingtone(context, pickedUri)?.getTitle(context) ?: "Custom Tone"
                } catch (_: Exception) {
                    "Custom Tone"
                }
            } else {
                alarmToneUri = ""
                alarmToneTitle = "Default Alarm"
            }
        }
    }

    val audioFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            alarmToneUri = uri.toString()
            alarmToneTitle = try {
                var displayName = "Custom Audio"
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && nameIdx != -1) {
                        displayName = cursor.getString(nameIdx) ?: "Custom Audio"
                    }
                }
                displayName
            } catch (_: Exception) {
                "Custom Audio"
            }
        }
    }

    // Students & Phone Numbers in this batch
    val contactEntries = remember { mutableStateListOf<BatchContactEntry>() }
    val removedStudentIds = remember { mutableStateListOf<Long>() }
    var pickingContactIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(initialBatch?.id) {
        if (initialBatch != null && initialBatch.id != 0L) {
            val students = app.repository.getStudentsForBatchSync(initialBatch.id)
            contactEntries.clear()
            students.forEach { s ->
                contactEntries.add(
                    BatchContactEntry(
                        studentId = s.id,
                        name = s.name,
                        phone = s.studentPhone.ifBlank { s.guardianPhone },
                        existingStudent = s
                    )
                )
            }
        }
    }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
        )
        try {
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    val rawNumber = if (numberIdx != -1) cursor.getString(numberIdx) else ""
                    val contactName = if (nameIdx != -1) cursor.getString(nameIdx) else ""
                    val cleanNumber = rawNumber.replace(" ", "").replace("-", "")

                    val targetIdx = pickingContactIndex
                    if (targetIdx != null && targetIdx in contactEntries.indices) {
                        val old = contactEntries[targetIdx]
                        contactEntries[targetIdx] = old.copy(
                            name = old.name.ifBlank { contactName },
                            phone = cleanNumber
                        )
                    } else {
                        contactEntries.add(
                            BatchContactEntry(
                                name = contactName,
                                phone = cleanNumber
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    val openContactPicker = { indexOrNull: Int? ->
        pickingContactIndex = indexOrNull
        val intent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
        contactPickerLauncher.launch(intent)
    }

    // Time picker target: null = closed, -1 = default time, >0 = specific Calendar.DAY_OF_WEEK
    var timePickerTargetDay by remember { mutableStateOf<Int?>(null) }

    val presetColors = listOf("#1E40AF", "#0284C7", "#059669", "#D97706", "#DC2626", "#7C3AED", "#DB2777")
    val daysList = listOf(
        Pair(Calendar.SATURDAY, "Sat"),
        Pair(Calendar.SUNDAY, "Sun"),
        Pair(Calendar.MONDAY, "Mon"),
        Pair(Calendar.TUESDAY, "Tue"),
        Pair(Calendar.WEDNESDAY, "Wed"),
        Pair(Calendar.THURSDAY, "Thu"),
        Pair(Calendar.FRIDAY, "Fri")
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (initialBatch == null) "Create New Batch" else "Smart Batch Editor",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Custom schedule & per-day timing",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Batch Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Batch Name (e.g., Class 10 Physics)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = grade,
                        onValueChange = { grade = it },
                        label = { Text("Class / Grade") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Days Selection + Quick Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Class Days",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PresetDayChip("Daily") {
                            selectedDays = daysList.map { it.first }
                        }
                        PresetDayChip("S-M-W") {
                            selectedDays = listOf(Calendar.SATURDAY, Calendar.MONDAY, Calendar.WEDNESDAY)
                        }
                        PresetDayChip("S-T-T") {
                            selectedDays = listOf(Calendar.SUNDAY, Calendar.TUESDAY, Calendar.THURSDAY)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    daysList.forEach { (calDay, label) ->
                        val isSelected = selectedDays.contains(calDay)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable {
                                    selectedDays = if (isSelected) {
                                        selectedDays - calDay
                                    } else {
                                        selectedDays + calDay
                                    }
                                }
                                .padding(horizontal = 9.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Smart Time Section
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Default Time Row (Tap to open full TimePicker)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (useCustomDayTimes) "Default Time" else "Class Time",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = AlarmScheduler.formatTime(defaultHour, defaultMinute),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = { timePickerTargetDay = -1 },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Pick Time", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Duration Selector
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Duration:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            listOf(45, 60, 90, 120).forEach { mins ->
                                FilterChip(
                                    selected = durationMinutes == mins,
                                    onClick = { durationMinutes = mins },
                                    label = { Text("${mins}m", fontSize = 11.sp) }
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )

                        // Per-Day Custom Time Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Custom time per day",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Set different times for each day of this batch",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = useCustomDayTimes,
                                onCheckedChange = { enabled ->
                                    useCustomDayTimes = enabled
                                    if (enabled) {
                                        // Seed any selected day missing from perDayTimes with default
                                        val updated = perDayTimes.toMutableMap()
                                        selectedDays.forEach { day ->
                                            if (!updated.containsKey(day)) {
                                                updated[day] = Pair(defaultHour, defaultMinute)
                                            }
                                        }
                                        perDayTimes = updated
                                    }
                                }
                            )
                        }

                        // Individual Day Time Pills
                        AnimatedVisibility(visible = useCustomDayTimes && selectedDays.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                daysList.filter { selectedDays.contains(it.first) }.forEach { (dayId, dayLabel) ->
                                    val (dHour, dMin) = perDayTimes[dayId] ?: Pair(defaultHour, defaultMinute)
                                    Surface(
                                        onClick = { timePickerTargetDay = dayId },
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = dayLabel,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = AlarmScheduler.formatTime(dHour, dMin),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = "Edit $dayLabel time",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Manual Alarm & Custom Tone Section
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.30f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Alarm,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Batch Alarm & Tone",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (alarmEnabled) "Exact alarm active" else "Alarm muted for this batch",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = alarmEnabled,
                                onCheckedChange = { enabled ->
                                    alarmEnabled = enabled
                                    if (enabled && alarmEnabledDays.isEmpty()) {
                                        alarmEnabledDays = selectedDays
                                    }
                                }
                            )
                        }

                        AnimatedVisibility(visible = alarmEnabled) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Ring Before Class:",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(0 to "Exact", 5 to "5m", 10 to "10m", 15 to "15m", 30 to "30m").forEach { (mins, label) ->
                                        FilterChip(
                                            selected = alarmOffsetMinutes == mins && customOffsetStr.isBlank(),
                                            onClick = {
                                                alarmOffsetMinutes = mins
                                                customOffsetStr = ""
                                            },
                                            label = { Text(label, fontSize = 10.5.sp) }
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = customOffsetStr,
                                    onValueChange = { txt ->
                                        val digits = txt.filter { it.isDigit() }
                                        customOffsetStr = digits
                                        digits.toIntOrNull()?.let { alarmOffsetMinutes = it.coerceIn(0, 180) }
                                    },
                                    label = { Text("Or custom minutes before class (0–180)", fontSize = 11.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                )

                                // Per-Day Alarm Enable/Disable & Custom Time
                                Text(
                                    text = "Per-Day Alarm Schedule (ON/OFF & Time):",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                if (selectedDays.isNotEmpty()) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        daysList.filter { selectedDays.contains(it.first) }.forEach { (dayId, dayLabel) ->
                                            val isDayAlarmOn = alarmEnabledDays.contains(dayId)
                                            val defaultAlarmForDay = run {
                                                val (cH, cM) = if (useCustomDayTimes) {
                                                    perDayTimes[dayId] ?: Pair(defaultHour, defaultMinute)
                                                } else {
                                                    Pair(defaultHour, defaultMinute)
                                                }
                                                val totalMins = ((cH * 60 + cM - alarmOffsetMinutes) % 1440 + 1440) % 1440
                                                Pair(totalMins / 60, totalMins % 60)
                                            }
                                            val (aH, aM) = perDayAlarmTimes[dayId] ?: defaultAlarmForDay
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isDayAlarmOn) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
                                                    else MaterialTheme.colorScheme.outlineVariant
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Switch(
                                                            checked = isDayAlarmOn,
                                                            onCheckedChange = { on ->
                                                                alarmEnabledDays = if (on) {
                                                                    alarmEnabledDays + dayId
                                                                } else {
                                                                    alarmEnabledDays - dayId
                                                                }
                                                            }
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = dayLabel,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = if (isDayAlarmOn) MaterialTheme.colorScheme.onSurface
                                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }

                                                    if (isDayAlarmOn) {
                                                        Surface(
                                                            onClick = {
                                                                useCustomDayAlarms = true
                                                                alarmPickerTargetDay = dayId
                                                            },
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Text(
                                                                    text = AlarmScheduler.formatTime(aH, aM),
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    fontSize = 12.5.sp,
                                                                    color = MaterialTheme.colorScheme.tertiary
                                                                )
                                                                Spacer(modifier = Modifier.width(5.dp))
                                                                Icon(
                                                                    Icons.Default.Edit,
                                                                    contentDescription = "Edit $dayLabel alarm",
                                                                    tint = MaterialTheme.colorScheme.tertiary,
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                            }
                                                        }
                                                    } else {
                                                        Text(
                                                            text = "OFF",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.padding(end = 6.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Alarm Tone Selector
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.MusicNote,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Tone: $alarmToneTitle",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilledTonalButton(
                                                onClick = {
                                                    val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
                                                        putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Batch Alarm Tone")
                                                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                                        if (alarmToneUri.isNotBlank()) {
                                                            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(alarmToneUri))
                                                        }
                                                    }
                                                    ringtonePickerLauncher.launch(intent)
                                                },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Text("System Tones", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { audioFileLauncher.launch(arrayOf("audio/*")) },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Text("Audio File", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = monthlyFeeStr,
                        onValueChange = { monthlyFeeStr = it },
                        label = { Text("Monthly Fee (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Location / Link") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Students & Phone Numbers Section
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.ContactPhone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Students & Phone Numbers (${contactEntries.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (contactEntries.isEmpty()) {
                            Text(
                                text = "Add student numbers directly from your Contacts or manually.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            contactEntries.forEachIndexed { idx, entry ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = entry.name,
                                                onValueChange = { newName ->
                                                    contactEntries[idx] = entry.copy(name = newName)
                                                },
                                                label = { Text("Name", fontSize = 11.sp) },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            IconButton(
                                                onClick = { openContactPicker(idx) },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.ContactPhone,
                                                    contentDescription = "Pick from Contacts",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    if (entry.studentId != 0L) {
                                                        removedStudentIds.add(entry.studentId)
                                                    }
                                                    contactEntries.removeAt(idx)
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.DeleteOutline,
                                                    contentDescription = "Remove",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        OutlinedTextField(
                                            value = entry.phone,
                                            onValueChange = { newPhone ->
                                                contactEntries[idx] = entry.copy(phone = newPhone)
                                            },
                                            label = { Text("Phone Number", fontSize = 11.sp) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { openContactPicker(null) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.ContactPhone, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("From Contacts", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { contactEntries.add(BatchContactEntry()) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Manually", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Color Tag Picker
                Text(
                    text = "Batch Color Tag",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    presetColors.forEach { hex ->
                        val isPicked = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(hex)))
                                .clickable { selectedColor = hex }
                                .then(
                                    if (isPicked) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Save Button
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            val fee = monthlyFeeStr.toDoubleOrNull() ?: 0.0
                            val finalDayTimes = if (useCustomDayTimes) {
                                perDayTimes.filterKeys { selectedDays.contains(it) }
                            } else {
                                emptyMap()
                            }
                            val finalDayAlarmTimes = if (useCustomDayAlarms) {
                                perDayAlarmTimes.filterKeys { selectedDays.contains(it) }
                            } else {
                                emptyMap()
                            }
                            val finalAlarmEnabledDays = alarmEnabledDays.filter { selectedDays.contains(it) }
                            val finalAlarmEnabled = alarmEnabled && finalAlarmEnabledDays.isNotEmpty()
                            val batch = (initialBatch ?: BatchEntity(
                                name = name.trim(),
                                subject = subject.trim(),
                                grade = grade.trim(),
                                daysOfWeek = selectedDays,
                                startTimeHour = defaultHour,
                                startTimeMinute = defaultMinute,
                                durationMinutes = durationMinutes,
                                monthlyFee = fee,
                                location = location.trim(),
                                colorHex = selectedColor,
                                dayTimes = finalDayTimes,
                                alarmEnabled = finalAlarmEnabled,
                                alarmOffsetMinutes = alarmOffsetMinutes,
                                alarmToneUri = alarmToneUri,
                                alarmToneTitle = alarmToneTitle,
                                dayAlarmTimes = finalDayAlarmTimes,
                                alarmEnabledDays = finalAlarmEnabledDays
                            )).copy(
                                name = name.trim(),
                                subject = subject.trim(),
                                grade = grade.trim(),
                                daysOfWeek = selectedDays,
                                startTimeHour = defaultHour,
                                startTimeMinute = defaultMinute,
                                durationMinutes = durationMinutes,
                                monthlyFee = fee,
                                location = location.trim(),
                                colorHex = selectedColor,
                                dayTimes = finalDayTimes,
                                alarmEnabled = finalAlarmEnabled,
                                alarmOffsetMinutes = alarmOffsetMinutes,
                                alarmToneUri = alarmToneUri,
                                alarmToneTitle = alarmToneTitle,
                                dayAlarmTimes = finalDayAlarmTimes,
                                alarmEnabledDays = finalAlarmEnabledDays
                            )
                            if (onSaveWithContacts != null) {
                                onSaveWithContacts(batch, contactEntries.toList(), removedStudentIds.toList())
                            } else {
                                onSave(batch)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    enabled = name.isNotBlank() && selectedDays.isNotEmpty()
                ) {
                    Text(
                        text = if (initialBatch == null) "Save Batch" else "Update Batch",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Material 3 Custom Time Picker Dialog (Supports Dial + Keyboard Input for ANY Hour/Minute)
    timePickerTargetDay?.let { targetDay ->
        val (initH, initM) = if (targetDay == -1) {
            Pair(defaultHour, defaultMinute)
        } else {
            perDayTimes[targetDay] ?: Pair(defaultHour, defaultMinute)
        }
        val pickerState = rememberTimePickerState(
            initialHour = initH,
            initialMinute = initM,
            is24Hour = false
        )
        var showKeyboardInput by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { timePickerTargetDay = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val dayTitle = if (targetDay == -1) "Set Class Time"
                    else "Time for ${daysList.find { it.first == targetDay }?.second ?: ""}"
                    Text(dayTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    IconButton(onClick = { showKeyboardInput = !showKeyboardInput }) {
                        Icon(
                            imageVector = if (showKeyboardInput) Icons.Default.Schedule else Icons.Default.Keyboard,
                            contentDescription = "Toggle input mode"
                        )
                    }
                }
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (showKeyboardInput) {
                        TimeInput(state = pickerState)
                    } else {
                        TimePicker(state = pickerState)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (targetDay == -1) {
                            defaultHour = pickerState.hour
                            defaultMinute = pickerState.minute
                        } else {
                            perDayTimes = perDayTimes + (targetDay to Pair(pickerState.hour, pickerState.minute))
                        }
                        timePickerTargetDay = null
                    }
                ) {
                    Text("Set Time")
                }
            },
            dismissButton = {
                TextButton(onClick = { timePickerTargetDay = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Material 3 Time Picker Dialog for Per-Day Custom Alarm Time
    alarmPickerTargetDay?.let { targetDay ->
        val (cH, cM) = if (useCustomDayTimes) {
            perDayTimes[targetDay] ?: Pair(defaultHour, defaultMinute)
        } else {
            Pair(defaultHour, defaultMinute)
        }
        val fallbackMins = ((cH * 60 + cM - alarmOffsetMinutes) % 1440 + 1440) % 1440
        val (initH, initM) = perDayAlarmTimes[targetDay] ?: Pair(fallbackMins / 60, fallbackMins % 60)

        val pickerState = rememberTimePickerState(
            initialHour = initH,
            initialMinute = initM,
            is24Hour = false
        )
        var showKeyboardInput by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { alarmPickerTargetDay = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val dayLabel = daysList.find { it.first == targetDay }?.second ?: ""
                    Text("Alarm for $dayLabel", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    IconButton(onClick = { showKeyboardInput = !showKeyboardInput }) {
                        Icon(
                            imageVector = if (showKeyboardInput) Icons.Default.Schedule else Icons.Default.Keyboard,
                            contentDescription = "Toggle input mode"
                        )
                    }
                }
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (showKeyboardInput) {
                        TimeInput(state = pickerState)
                    } else {
                        TimePicker(state = pickerState)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        perDayAlarmTimes = perDayAlarmTimes + (targetDay to Pair(pickerState.hour, pickerState.minute))
                        alarmPickerTargetDay = null
                    }
                ) {
                    Text("Set Alarm")
                }
            },
            dismissButton = {
                TextButton(onClick = { alarmPickerTargetDay = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun PresetDayChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
