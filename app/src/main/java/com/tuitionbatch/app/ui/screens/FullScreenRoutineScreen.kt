package com.tuitionbatch.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.tuitionbatch.app.data.local.entity.BatchEntity
import com.tuitionbatch.app.notification.AlarmScheduler
import com.tuitionbatch.app.ui.components.EmptyPlaceholder
import com.tuitionbatch.app.ui.components.ThemeBackground
import com.tuitionbatch.app.ui.theme.AppThemeConfig
import com.tuitionbatch.app.ui.theme.CardStyleType
import com.tuitionbatch.app.ui.theme.CardThickness
import com.tuitionbatch.app.ui.theme.ThemeManager
import com.tuitionbatch.app.ui.viewmodel.MainViewModel
import com.tuitionbatch.app.util.DateHelper
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenRoutineScreen(
    viewModel: MainViewModel,
    themeConfig: AppThemeConfig,
    onOpenDrawer: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenThemePicker: () -> Unit,
    onOpenBatchDetail: (Long) -> Unit
) {
    val context = LocalContext.current
    val activeBatches by viewModel.activeBatches.collectAsState()
    val allStudents by viewModel.allStudents.collectAsState()

    // 4. Short weekday names (Sat, Sun, Mon, Tue, Wed, Thu, Fri)
    val daysList = listOf(
        Pair(Calendar.SATURDAY, "Sat"),
        Pair(Calendar.SUNDAY, "Sun"),
        Pair(Calendar.MONDAY, "Mon"),
        Pair(Calendar.TUESDAY, "Tue"),
        Pair(Calendar.WEDNESDAY, "Wed"),
        Pair(Calendar.THURSDAY, "Thu"),
        Pair(Calendar.FRIDAY, "Fri")
    )

    val todayCalendarDay = remember { Calendar.getInstance().get(Calendar.DAY_OF_WEEK) }
    var selectedDay by remember { mutableIntStateOf(todayCalendarDay) }

    var cardRefreshTrigger by remember { mutableIntStateOf(0) }
    val currentCardThickness = remember(selectedDay, cardRefreshTrigger) {
        ThemeManager.getCardThicknessForDay(context, selectedDay)
    }
    val currentCardStyle = remember(selectedDay, cardRefreshTrigger) {
        ThemeManager.getCardStyleForDay(context, selectedDay)
    }
    var showCardCustomizeDialog by remember { mutableStateOf(false) }

    // Live clock ticker
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            kotlinx.coroutines.delay(1000)
        }
    }

    val todayCal = remember(currentTimeMillis) {
        Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    }

    // 2. Bengali and Hijri calendar dates below the Gregorian date at the top (West Bengal convention)
    val englishDateStr = remember(currentTimeMillis) {
        DateHelper.getEnglishDate(todayCal)
    }
    val bengaliDateStr = remember(currentTimeMillis) {
        DateHelper.getWestBengalBengaliDate(todayCal)
    }
    val arabicDateStr = remember(currentTimeMillis) {
        DateHelper.getArabicHijriDate(todayCal)
    }

    val dayBatches = remember(activeBatches, selectedDay) {
        activeBatches
            .filter { it.daysOfWeek.contains(selectedDay) }
            .sortedWith(compareBy({ it.getTimeForDay(selectedDay).first }, { it.getTimeForDay(selectedDay).second }))
    }

    ThemeBackground(themeConfig = themeConfig) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Sleek Ultra-Compact Header with Dates
            Surface(
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Hamburger Menu (Three-line button)
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(themeConfig.cardBackground)
                            .border(1.dp, themeConfig.cardBorder, RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            Icons.Default.Menu,
                            contentDescription = "Menu Drawer",
                            tint = themeConfig.primary
                        )
                    }

                    // 1. All three dates together in a stylish header box (Header Date Trio Box)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenCalendar() },
                        shape = RoundedCornerShape(14.dp),
                        color = themeConfig.cardBackground.copy(alpha = 0.88f),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.2.dp,
                            brush = Brush.horizontalGradient(
                                listOf(
                                    themeConfig.primary.copy(alpha = 0.65f),
                                    themeConfig.cardBorder,
                                    themeConfig.accent.copy(alpha = 0.55f)
                                )
                            )
                        )
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            themeConfig.primary.copy(alpha = 0.08f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            // Gregorian date
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = themeConfig.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = englishDateStr,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.1.sp,
                                        fontFamily = themeConfig.fontFamily
                                    ),
                                    color = themeConfig.englishDateColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.height(2.5.dp))

                            // Bengali & Hijri date capsule
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // West Bengal Bengali date
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(themeConfig.bengaliDateColor.copy(alpha = 0.12f))
                                        .border(
                                            0.5.dp,
                                            themeConfig.bengaliDateColor.copy(alpha = 0.35f),
                                            RoundedCornerShape(5.dp)
                                        )
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "🌾 $bengaliDateStr",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = themeConfig.bengaliDateColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                // Arabic Hijri date
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(themeConfig.arabicDateColor.copy(alpha = 0.12f))
                                        .border(
                                            0.5.dp,
                                            themeConfig.arabicDateColor.copy(alpha = 0.35f),
                                            RoundedCornerShape(5.dp)
                                        )
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "🌙 $arabicDateStr",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = themeConfig.arabicDateColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Top Right Action: Stylish Dedicated Calendar Button
                    Surface(
                        onClick = onOpenCalendar,
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        color = themeConfig.cardBackground,
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.2.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    themeConfig.accent,
                                    themeConfig.primary.copy(alpha = 0.8f)
                                )
                            )
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = "West Bengal Calendar",
                                tint = themeConfig.accent,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Panjika",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    letterSpacing = 0.2.sp
                                ),
                                color = themeConfig.accent
                            )
                        }
                    }
                }
            }

            // 4. Short weekday chips (Mon, Wed, Thu, Fri)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                daysList.forEach { (calDay, shortLabel) ->
                    val isSelected = selectedDay == calDay
                    val isToday = todayCalendarDay == calDay

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) themeConfig.tabSelectedBg
                                else themeConfig.cardBackground.copy(alpha = 0.65f)
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else if (isToday) 1.2.dp else 0.8.dp,
                                color = if (isSelected) themeConfig.primary
                                else if (isToday) themeConfig.accent
                                else themeConfig.cardBorder.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedDay = calDay },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = shortLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 13.5.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                    fontFamily = themeConfig.fontFamily
                                ),
                                color = if (isSelected) themeConfig.tabSelectedTextColor
                                else themeConfig.tabUnselectedTextColor
                            )
                            if (isToday) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .size(3.5.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) themeConfig.tabSelectedTextColor else themeConfig.accent)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Compact Day Summary & Quick Theme Strip
            val liveCount = remember(dayBatches, currentTimeMillis, selectedDay) {
                if (selectedDay != todayCalendarDay) 0
                else dayBatches.count { calculateBatchStatus(it, selectedDay, currentTimeMillis) == BatchLiveStatus.LIVE_NOW }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${dayBatches.size} ${if (dayBatches.size == 1) "Class" else "Classes"}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp
                        ),
                        color = themeConfig.textPrimary
                    )
                    if (liveCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(themeConfig.liveGlowColor.copy(alpha = 0.18f))
                                .border(0.8.dp, themeConfig.liveGlowColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "● $liveCount LIVE NOW",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.4.sp
                                ),
                                color = themeConfig.liveGlowColor
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { showCardCustomizeDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        color = themeConfig.cardBackground.copy(alpha = 0.75f),
                        border = androidx.compose.foundation.BorderStroke(0.8.dp, themeConfig.accent.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.ViewAgenda,
                                contentDescription = "Card Style & Size",
                                tint = themeConfig.accent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = currentCardThickness.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = themeConfig.fontFamily
                                ),
                                color = themeConfig.textPrimary
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenThemePicker,
                        shape = RoundedCornerShape(10.dp),
                        color = themeConfig.cardBackground.copy(alpha = 0.75f),
                        border = androidx.compose.foundation.BorderStroke(0.8.dp, themeConfig.cardBorder.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Palette,
                                contentDescription = "Change Theme",
                                tint = themeConfig.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Theme",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = themeConfig.fontFamily
                                ),
                                color = themeConfig.textPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Full-Screen Routine Container (Fills the entire screen, no scrolling required)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                if (dayBatches.isEmpty()) {
                    EmptyPlaceholder(
                        message = "No batches on ${daysList.find { it.first == selectedDay }?.second}. You can add a new batch from the menu.",
                        icon = Icons.Default.EventBusy
                    )
                } else {
                    // Adaptive Column that distributes cards so they fit directly on screen
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        dayBatches.forEach { batch ->
                            val isToday = selectedDay == todayCalendarDay
                            val batchStatus = remember(batch, currentTimeMillis, isToday, selectedDay) {
                                if (!isToday) BatchLiveStatus.UPCOMING
                                else calculateBatchStatus(batch, selectedDay, currentTimeMillis)
                            }

                            FullRoutineCard(
                                batch = batch,
                                selectedDay = selectedDay,
                                studentCount = 0,
                                status = batchStatus,
                                themeConfig = themeConfig,
                                cardThickness = currentCardThickness,
                                cardStyle = currentCardStyle,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false),
                                onClick = { onOpenBatchDetail(batch.id) },
                                onCall = {
                                    val studentsInBatch = allStudents.filter { it.batchId == batch.id }
                                    val phone = studentsInBatch.firstOrNull { it.studentPhone.isNotBlank() }?.studentPhone
                                        ?: studentsInBatch.firstOrNull { it.guardianPhone.isNotBlank() }?.guardianPhone
                                    if (!phone.isNullOrBlank()) {
                                        com.tuitionbatch.app.util.PhoneCallHelper.directCall(context, phone)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCardCustomizeDialog) {
        val dayName = daysList.find { it.first == selectedDay }?.second ?: "Today"
        CardCustomizeDialog(
            dayLabel = dayName,
            currentThickness = currentCardThickness,
            currentStyle = currentCardStyle,
            themeConfig = themeConfig,
            onSelectThickness = { t ->
                ThemeManager.saveCardThicknessForDay(context, selectedDay, t)
                cardRefreshTrigger++
            },
            onSelectStyle = { s ->
                ThemeManager.saveCardStyleForDay(context, selectedDay, s)
                cardRefreshTrigger++
            },
            onApplyAll = { t, s ->
                ThemeManager.applyCardSettingsToAllDays(context, t, s)
                cardRefreshTrigger++
                showCardCustomizeDialog = false
            },
            onDismiss = { showCardCustomizeDialog = false }
        )
    }
}

enum class BatchLiveStatus {
    LIVE_NOW,       // Currently running
    UPCOMING_SOON,  // Within next 1 hour (15-min alarm triggers soon)
    UPCOMING,       // Later today
    COMPLETED       // Already finished today
}

fun calculateBatchStatus(batch: BatchEntity, dayOfWeek: Int, nowMillis: Long): BatchLiveStatus {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val currentHour = cal.get(Calendar.HOUR_OF_DAY)
    val currentMinute = cal.get(Calendar.MINUTE)
    val nowMinutesTotal = currentHour * 60 + currentMinute

    val (dayHour, dayMinute) = batch.getTimeForDay(dayOfWeek)
    val startMinutesTotal = dayHour * 60 + dayMinute
    val endMinutesTotal = startMinutesTotal + batch.durationMinutes

    return when {
        nowMinutesTotal in startMinutesTotal until endMinutesTotal -> BatchLiveStatus.LIVE_NOW
        nowMinutesTotal < startMinutesTotal && (startMinutesTotal - nowMinutesTotal) <= 60 -> BatchLiveStatus.UPCOMING_SOON
        nowMinutesTotal >= endMinutesTotal -> BatchLiveStatus.COMPLETED
        else -> BatchLiveStatus.UPCOMING
    }
}

@Composable
fun FullRoutineCard(
    batch: BatchEntity,
    selectedDay: Int,
    studentCount: Int,
    status: BatchLiveStatus,
    themeConfig: AppThemeConfig,
    cardThickness: CardThickness = CardThickness.NORMAL,
    cardStyle: CardStyleType = CardStyleType.GLASS,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onCall: () -> Unit
) {
    val (dayHour, dayMinute) = batch.getTimeForDay(selectedDay)
    val timeFormatted = AlarmScheduler.formatTime(dayHour, dayMinute)
    val endHour = (dayHour * 60 + dayMinute + batch.durationMinutes) / 60
    val endMinute = (dayHour * 60 + dayMinute + batch.durationMinutes) % 60
    val endTimeFormatted = AlarmScheduler.formatTime(endHour % 24, endMinute)

    val accentColor = when (status) {
        BatchLiveStatus.LIVE_NOW -> themeConfig.liveGlowColor
        BatchLiveStatus.UPCOMING_SOON -> themeConfig.accent
        BatchLiveStatus.UPCOMING -> themeConfig.primary
        BatchLiveStatus.COMPLETED -> themeConfig.textSecondary.copy(alpha = 0.45f)
    }

    val statusLabel = when (status) {
        BatchLiveStatus.LIVE_NOW -> "● LIVE"
        BatchLiveStatus.UPCOMING_SOON -> "SOON"
        BatchLiveStatus.UPCOMING -> null
        BatchLiveStatus.COMPLETED -> "DONE"
    }

    val cardRadius = cardThickness.cornerRadiusDp.dp
    val cardBgBrush = when (cardStyle) {
        CardStyleType.GLASS -> themeConfig.cardGradientBrush
        CardStyleType.NEON_OUTLINE -> Brush.verticalGradient(
            listOf(
                if (themeConfig.isDark) Color(0xFF050814).copy(alpha = 0.90f) else Color.White.copy(alpha = 0.95f),
                if (themeConfig.isDark) Color(0xFF0A1124).copy(alpha = 0.85f) else Color(0xFFF8FAFC)
            )
        )
        CardStyleType.GRADIENT_PILL -> Brush.linearGradient(
            listOf(
                themeConfig.primary.copy(alpha = if (themeConfig.isDark) 0.24f else 0.16f),
                themeConfig.secondary.copy(alpha = if (themeConfig.isDark) 0.18f else 0.12f),
                themeConfig.cardBackground
            )
        )
        CardStyleType.MINIMAL_STRIPE -> Brush.verticalGradient(
            listOf(themeConfig.cardBackground.copy(alpha = 0.95f), themeConfig.cardBackground.copy(alpha = 0.95f))
        )
        CardStyleType.ELEVATED_CLASSIC -> Brush.verticalGradient(
            listOf(
                if (themeConfig.isDark) Color(0xFF161F33) else Color.White,
                if (themeConfig.isDark) Color(0xFF101726) else Color(0xFFF1F5F9)
            )
        )
    }

    val cardBorderBrush = when {
        status == BatchLiveStatus.LIVE_NOW -> Brush.horizontalGradient(listOf(themeConfig.liveGlowColor, themeConfig.primary))
        cardStyle == CardStyleType.NEON_OUTLINE -> Brush.horizontalGradient(listOf(themeConfig.primary, themeConfig.accent))
        cardStyle == CardStyleType.MINIMAL_STRIPE -> Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
        else -> themeConfig.cardBorderBrush
    }

    val borderWidth = when {
        status == BatchLiveStatus.LIVE_NOW -> 1.6.dp
        cardStyle == CardStyleType.NEON_OUTLINE -> 1.8.dp
        cardStyle == CardStyleType.MINIMAL_STRIPE -> 0.5.dp
        else -> 1.1.dp
    }

    // Outer Styled Container
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cardRadius))
            .background(cardBgBrush)
            .border(
                width = borderWidth,
                brush = cardBorderBrush,
                shape = RoundedCornerShape(cardRadius)
            )
            .clickable { onClick() }
    ) {
        if (cardStyle == CardStyleType.GLASS || cardStyle == CardStyleType.GRADIENT_PILL) {
            // Specular top highlight
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.White.copy(alpha = if (themeConfig.isDark) 0.35f else 0.6f),
                                Color.White.copy(alpha = 0.1f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        Row(
            modifier = Modifier
                .padding(
                    start = 10.dp,
                    end = 14.dp,
                    top = cardThickness.verticalPaddingDp.dp,
                    bottom = cardThickness.verticalPaddingDp.dp
                )
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Status Accent Indicator
            Box(
                modifier = Modifier
                    .width(if (cardStyle == CardStyleType.MINIMAL_STRIPE) 5.dp else 4.dp)
                    .height(
                        when (cardThickness) {
                            CardThickness.SLIM -> 34.dp
                            CardThickness.NORMAL -> 46.dp
                            CardThickness.THICK -> 56.dp
                        }
                    )
                    .clip(RoundedCornerShape(4.dp))
                    .background(accentColor)
            )

            Spacer(modifier = Modifier.width(10.dp))

            // 1. Time (Time Capsule)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (themeConfig.isDark) Color(0xFF040914).copy(alpha = 0.55f)
                        else Color(0xFFE2E8F0).copy(alpha = 0.65f)
                    )
                    .border(
                        1.dp,
                        themeConfig.cardBorder.copy(alpha = 0.6f),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = timeFormatted,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = if (cardThickness == CardThickness.SLIM) 13.sp else 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = themeConfig.fontFamily
                        ),
                        color = themeConfig.startTimeColor
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = themeConfig.endTimeColor,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = endTimeFormatted,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (cardThickness == CardThickness.SLIM) 9.5.sp else 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = themeConfig.fontFamily
                            ),
                            color = themeConfig.endTimeColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 2. Batch name, status pill & Location (Center Column)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = batch.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = cardThickness.titleSizeSp.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.2.sp,
                            fontFamily = themeConfig.fontFamily
                        ),
                        color = themeConfig.batchTitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (statusLabel != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(accentColor.copy(alpha = 0.18f))
                                .border(0.7.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 5.dp, vertical = 1.5.dp)
                        ) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = accentColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Subject + Duration
                val subLine = buildString {
                    if (batch.subject.isNotBlank()) append(batch.subject)
                    if (batch.grade.isNotBlank()) {
                        if (isNotEmpty()) append(" • ")
                        append(batch.grade)
                    }
                    if (isNotEmpty()) append(" • ")
                    append("${batch.durationMinutes}m")
                }
                Text(
                    text = subLine,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = themeConfig.primary.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Location
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = themeConfig.locationTextColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = batch.location.ifBlank { "No location specified" },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = themeConfig.locationTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // 4. Phone call button (Distinct callIconColor per theme)
            IconButton(
                onClick = onCall,
                modifier = Modifier
                    .size(if (cardThickness == CardThickness.SLIM) 36.dp else 42.dp)
                    .clip(CircleShape)
                    .background(themeConfig.callIconColor.copy(alpha = 0.20f))
                    .border(1.2.dp, themeConfig.callIconColor.copy(alpha = 0.6f), CircleShape)
            ) {
                Icon(
                    Icons.Default.Call,
                    contentDescription = "Call",
                    tint = themeConfig.callIconColor,
                    modifier = Modifier.size(if (cardThickness == CardThickness.SLIM) 17.dp else 20.dp)
                )
            }
        }
    }
}

@Composable
fun CardCustomizeDialog(
    dayLabel: String,
    currentThickness: CardThickness,
    currentStyle: CardStyleType,
    themeConfig: AppThemeConfig,
    onSelectThickness: (CardThickness) -> Unit,
    onSelectStyle: (CardStyleType) -> Unit,
    onApplyAll: (CardThickness, CardStyleType) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = if (themeConfig.isDark) Color(0xFF0F172A) else Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, themeConfig.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Customize $dayLabel Cards",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = themeConfig.textPrimary
                        )
                        Text(
                            text = "Adjust card thickness & visual style",
                            style = MaterialTheme.typography.labelSmall,
                            color = themeConfig.textSecondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = themeConfig.textSecondary)
                    }
                }

                Text(
                    text = "Card Size (for $dayLabel)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = themeConfig.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CardThickness.entries.forEach { t ->
                        val selected = t == currentThickness
                        Surface(
                            onClick = { onSelectThickness(t) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) themeConfig.primary.copy(alpha = 0.2f) else themeConfig.cardBackground.copy(alpha = 0.5f),
                            border = androidx.compose.foundation.BorderStroke(
                                if (selected) 1.5.dp else 0.8.dp,
                                if (selected) themeConfig.primary else themeConfig.cardBorder.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = t.label,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 12.sp,
                                color = if (selected) themeConfig.primary else themeConfig.textPrimary,
                                modifier = Modifier.padding(vertical = 10.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Text(
                    text = "Card Style (for $dayLabel)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = themeConfig.accent
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardStyleType.entries.forEach { style ->
                        val selected = style == currentStyle
                        Surface(
                            onClick = { onSelectStyle(style) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) themeConfig.accent.copy(alpha = 0.16f) else themeConfig.cardBackground.copy(alpha = 0.45f),
                            border = androidx.compose.foundation.BorderStroke(
                                if (selected) 1.4.dp else 0.8.dp,
                                if (selected) themeConfig.accent else themeConfig.cardBorder.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = style.label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (selected) themeConfig.accent else themeConfig.textPrimary
                                    )
                                    Text(
                                        text = style.subtitle,
                                        fontSize = 11.sp,
                                        color = themeConfig.textSecondary
                                    )
                                }
                                if (selected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = themeConfig.accent, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onApplyAll(currentThickness, currentStyle) },
                        modifier = Modifier.weight(1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, themeConfig.primary)
                    ) {
                        Text("Apply to All Days", fontSize = 12.sp, color = themeConfig.primary)
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = themeConfig.primary)
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
