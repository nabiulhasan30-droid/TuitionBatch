package com.tuitionbatch.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuitionbatch.app.ui.theme.AppThemeConfig

enum class DrawerDestination {
    ROUTINE,
    BATCHES,
    STUDENTS,
    FEES,
    ATTENDANCE,
    CALENDAR,
    ADD_BATCH,
    ADD_STUDENT,
    THEME_PICKER,
    ALARM_INFO,
    BACKUP_SYNC
}

@Composable
fun AppDrawerContent(
    themeConfig: AppThemeConfig,
    activeBatchCount: Int,
    totalStudentCount: Int,
    currentDestination: DrawerDestination,
    onNavigate: (DrawerDestination) -> Unit
) {
    var expandedGroup by remember { mutableStateOf<String?>(null) }

    ModalDrawerSheet(
        drawerContainerColor = if (themeConfig.isDark) Color(0xFF090F1D) else Color(0xFFF8FAFC),
        drawerContentColor = themeConfig.textPrimary,
        modifier = Modifier.width(305.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // Sleek Gradient Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                themeConfig.primary.copy(alpha = 0.22f),
                                themeConfig.secondary.copy(alpha = 0.12f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(themeConfig.primary, themeConfig.secondary)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.School,
                                contentDescription = null,
                                tint = if (themeConfig.isDark) Color(0xFF090F1D) else Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Tuition Batch",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = themeConfig.textPrimary
                            )
                            Text(
                                text = "Smart Tutor Workspace",
                                style = MaterialTheme.typography.labelSmall,
                                color = themeConfig.primary,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.4.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Compact Stat Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatPill(
                            text = "$activeBatchCount Batches",
                            color = themeConfig.primary,
                            modifier = Modifier.weight(1f)
                        )
                        StatPill(
                            text = "$totalStudentCount Students",
                            color = themeConfig.secondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            HorizontalDivider(
                color = themeConfig.cardBorder.copy(alpha = 0.25f),
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // 1. Schedule & Calendar (Grouped)
            ExpandableDrawerGroup(
                title = "Schedule & Calendar",
                subtitle = "Routine, Panjika & Reminders",
                icon = Icons.Default.EventNote,
                isActive = currentDestination in listOf(
                    DrawerDestination.ROUTINE,
                    DrawerDestination.CALENDAR,
                    DrawerDestination.ALARM_INFO
                ),
                isExpanded = expandedGroup == "schedule",
                themeConfig = themeConfig,
                onToggle = {
                    expandedGroup = if (expandedGroup == "schedule") null else "schedule"
                }
            ) {
                DrawerSubItem(
                    title = "Teaching Routine",
                    icon = Icons.Default.ViewAgenda,
                    isSelected = currentDestination == DrawerDestination.ROUTINE,
                    themeConfig = themeConfig,
                    onClick = { onNavigate(DrawerDestination.ROUTINE) }
                )
                DrawerSubItem(
                    title = "West Bengal Panjika",
                    icon = Icons.Default.CalendarMonth,
                    isSelected = currentDestination == DrawerDestination.CALENDAR,
                    themeConfig = themeConfig,
                    onClick = { onNavigate(DrawerDestination.CALENDAR) }
                )
                DrawerSubItem(
                    title = "15m Class Reminders",
                    icon = Icons.Default.NotificationsActive,
                    isSelected = false,
                    themeConfig = themeConfig,
                    onClick = { onNavigate(DrawerDestination.ALARM_INFO) }
                )
            }

            // 2. Batches & Students (Grouped)
            ExpandableDrawerGroup(
                title = "Batches & Students",
                subtitle = "Manage classes & contacts",
                icon = Icons.Default.Groups,
                isActive = currentDestination in listOf(
                    DrawerDestination.BATCHES,
                    DrawerDestination.STUDENTS
                ),
                isExpanded = expandedGroup == "batches",
                themeConfig = themeConfig,
                onToggle = {
                    expandedGroup = if (expandedGroup == "batches") null else "batches"
                }
            ) {
                DrawerSubItem(
                    title = "All Batches & Schedules",
                    icon = Icons.Default.Class,
                    isSelected = currentDestination == DrawerDestination.BATCHES,
                    themeConfig = themeConfig,
                    onClick = { onNavigate(DrawerDestination.BATCHES) }
                )
                DrawerSubItem(
                    title = "Student List & Direct Call",
                    icon = Icons.Default.Person,
                    isSelected = currentDestination == DrawerDestination.STUDENTS,
                    themeConfig = themeConfig,
                    onClick = { onNavigate(DrawerDestination.STUDENTS) }
                )
                DrawerSubItem(
                    title = "Create New Batch",
                    icon = Icons.Default.AddCircleOutline,
                    isSelected = false,
                    themeConfig = themeConfig,
                    onClick = { onNavigate(DrawerDestination.ADD_BATCH) }
                )
                DrawerSubItem(
                    title = "Add New Student",
                    icon = Icons.Default.PersonAddAlt1,
                    isSelected = false,
                    themeConfig = themeConfig,
                    onClick = { onNavigate(DrawerDestination.ADD_STUDENT) }
                )
            }

            // 3. Attendance & Fees (Grouped)
            ExpandableDrawerGroup(
                title = "Attendance & Fees",
                subtitle = "Daily register & accounts",
                icon = Icons.Default.AccountBalanceWallet,
                isActive = currentDestination in listOf(
                    DrawerDestination.ATTENDANCE,
                    DrawerDestination.FEES
                ),
                isExpanded = expandedGroup == "records",
                themeConfig = themeConfig,
                onToggle = {
                    expandedGroup = if (expandedGroup == "records") null else "records"
                }
            ) {
                DrawerSubItem(
                    title = "Daily Digital Attendance",
                    icon = Icons.Default.FactCheck,
                    isSelected = currentDestination == DrawerDestination.ATTENDANCE,
                    themeConfig = themeConfig,
                    onClick = { onNavigate(DrawerDestination.ATTENDANCE) }
                )
                DrawerSubItem(
                    title = "Monthly Fees & Accounts",
                    icon = Icons.Default.Payments,
                    isSelected = currentDestination == DrawerDestination.FEES,
                    themeConfig = themeConfig,
                    onClick = { onNavigate(DrawerDestination.FEES) }
                )
            }

            // 4. Appearance & Cloud (Grouped)
            ExpandableDrawerGroup(
                title = "Appearance & Cloud",
                subtitle = "Themes, Google Sync & JSON",
                icon = Icons.Default.Tune,
                isActive = false,
                isExpanded = expandedGroup == "settings",
                themeConfig = themeConfig,
                onToggle = {
                    expandedGroup = if (expandedGroup == "settings") null else "settings"
                }
            ) {
                DrawerSubItem(
                    title = "Themes (${themeConfig.name.substringBefore(" ")})",
                    icon = Icons.Default.Palette,
                    isSelected = false,
                    themeConfig = themeConfig,
                    trailingContent = {
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(themeConfig.primary))
                            Box(Modifier.size(10.dp).clip(CircleShape).background(themeConfig.accent))
                            Box(Modifier.size(10.dp).clip(CircleShape).background(themeConfig.secondary))
                        }
                    },
                    onClick = { onNavigate(DrawerDestination.THEME_PICKER) }
                )
                DrawerSubItem(
                    title = "Online Backup & Restore",
                    icon = Icons.Default.CloudSync,
                    isSelected = false,
                    themeConfig = themeConfig,
                    onClick = { onNavigate(DrawerDestination.BACKUP_SYNC) }
                )
            }
        }
    }
}

@Composable
private fun StatPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.14f))
            .border(0.8.dp, color.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun ExpandableDrawerGroup(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isActive: Boolean,
    isExpanded: Boolean,
    themeConfig: AppThemeConfig,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "drawer_arrow"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = when {
            isExpanded -> themeConfig.primary.copy(alpha = 0.10f)
            isActive -> themeConfig.primary.copy(alpha = 0.08f)
            else -> Color.Transparent
        },
        border = if (isExpanded || isActive) {
            BorderStroke(1.dp, themeConfig.primary.copy(alpha = if (isExpanded) 0.38f else 0.2f))
        } else null,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            if (isActive || isExpanded) themeConfig.primary.copy(alpha = 0.2f)
                            else themeConfig.cardBackground.copy(alpha = 0.6f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isActive || isExpanded) themeConfig.primary else themeConfig.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.5.sp),
                        fontWeight = FontWeight.Bold,
                        color = if (isActive || isExpanded) themeConfig.primary else themeConfig.textPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = themeConfig.textSecondary
                    )
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (isExpanded) themeConfig.primary else themeConfig.textSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(arrowRotation)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    HorizontalDivider(
                        color = themeConfig.primary.copy(alpha = 0.15f),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                    content()
                }
            }
        }
    }
}

@Composable
private fun DrawerSubItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    themeConfig: AppThemeConfig,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = if (isSelected) themeConfig.primary.copy(alpha = 0.18f) else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) themeConfig.primary else themeConfig.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) themeConfig.primary else themeConfig.textPrimary,
                modifier = Modifier.weight(1f)
            )
            trailingContent?.invoke()
        }
    }
}
