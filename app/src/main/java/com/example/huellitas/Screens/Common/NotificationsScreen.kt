package com.vetclinic.app.ui.screens.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.huellitas.data.entity.Notification
import com.vetclinic.app.ui.components.ScreenHeader
import com.vetclinic.app.ui.components.SectionLabel
import com.vetclinic.app.ui.theme.VetColors
import java.util.Calendar

// Modelo que usa la tarjeta (se arma a partir de la entidad Notification)
private enum class NotificationKind { APPOINTMENT, VACCINE, REMINDER, GENERAL }

private data class NotificationItem(
    val id: Long,
    val kind: NotificationKind,
    val title: String,
    val message: String,
    val time: String,
    val isToday: Boolean,
    val read: Boolean = false
)

// Texto tipo "10 min ago"
private fun timeAgo(createdAt: Long): String {
    val minutes = (System.currentTimeMillis() - createdAt) / 60000
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "$minutes min ago"
        minutes < 60 * 24 -> "${minutes / 60} h ago"
        minutes < 60 * 48 -> "Yesterday"
        else -> "${minutes / (60 * 24)} days ago"
    }
}

private fun startOfToday(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

private fun Notification.toItem(): NotificationItem {
    val itemKind = when (kind) {
        "APPOINTMENT" -> NotificationKind.APPOINTMENT
        "VACCINE" -> NotificationKind.VACCINE
        "REMINDER" -> NotificationKind.REMINDER
        else -> NotificationKind.GENERAL
    }
    return NotificationItem(
        id = id,
        kind = itemKind,
        title = title,
        message = message,
        time = timeAgo(createdAt),
        isToday = createdAt >= startOfToday(),
        read = isRead
    )
}

@Composable
fun NotificationsScreen(
    notifications: List<Notification> = emptyList(),
    onMarkRead: (Long) -> Unit = {},
    onMarkAllRead: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val items = notifications.map { it.toItem() }
    val unread = items.count { !it.read }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VetColors.Background)
    ) {
        item {
            ScreenHeader(
                title = "Notifications",
                onBack = onBack,
                trailing = {
                    if (unread > 0) {
                        TextButton(onClick = onMarkAllRead) {
                            Text("Mark all read", color = VetColors.Mint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            )
        }

        item {
            Text(
                text = if (unread == 0) "You're all caught up" else "$unread unread",
                color = VetColors.TextSecondary,
                fontSize = 13.sp
            )
        }

        if (items.isEmpty()) {
            item {
                Text(
                    "No notifications yet",
                    color = VetColors.TextSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                )
            }
        }

        listOf(true, false).forEach { today ->
            val group = items.filter { it.isToday == today }
            if (group.isNotEmpty()) {
                item(key = "label_$today") {
                    Box(Modifier.padding(top = 6.dp)) { SectionLabel(if (today) "Today" else "Earlier") }
                }
                items(group, key = { it.id }) { notification ->
                    NotificationCard(notification) { onMarkRead(notification.id) }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(item: NotificationItem, onClick: () -> Unit) {
    val (icon, iconBg, iconTint) = when (item.kind) {
        NotificationKind.APPOINTMENT -> Triple(Icons.Filled.CalendarMonth, VetColors.Accent, Color.White)
        NotificationKind.VACCINE -> Triple(Icons.Filled.Vaccines, VetColors.Input, VetColors.Mint)
        NotificationKind.REMINDER -> Triple(Icons.Filled.Notifications, VetColors.Input, VetColors.Warning)
        NotificationKind.GENERAL -> Triple(Icons.Filled.Info, VetColors.Input, VetColors.TextLabel)
    }
    val shape = RoundedCornerShape(16.dp)

    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (item.read) VetColors.Background else VetColors.Surface)
            .then(if (item.read) Modifier.border(1.dp, VetColors.Divider, shape) else Modifier)
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        NotificationIcon(icon, iconBg, iconTint)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = if (item.read) FontWeight.SemiBold else FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (!item.read) {
                    Box(
                        Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(VetColors.AccentSoft)
                    )
                }
            }
            Text(item.message, color = VetColors.TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
            Text(item.time, color = VetColors.TextLabel, fontSize = 11.sp)
        }
    }
}

@Composable
private fun NotificationIcon(icon: ImageVector, background: Color, tint: Color) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun NotificationsScreenPreview() {
    NotificationsScreen()
}
