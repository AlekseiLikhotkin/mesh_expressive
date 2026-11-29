package ru.mesh.expressive.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.mesh.expressive.data.model.HomeworkItem
import ru.mesh.expressive.ui.theme.PillShape
import ru.mesh.expressive.ui.theme.ScoreOrangeContainerDark
import ru.mesh.expressive.ui.theme.ScoreOrangeContainerLight
import ru.mesh.expressive.ui.theme.ScoreOrangeDark
import ru.mesh.expressive.ui.theme.ScoreOrangeLight
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Immutable
data class NextSchoolDayInfo(
    val targetIso: String,
    val targetReadable: String,
    val tomorrowIso: String,
    val tomorrowFormatted: String,
    val dayTitle: String,
    val isWeekendJump: Boolean
)

fun computeNextSchoolDayInfo(): NextSchoolDayInfo {
    val cal = Calendar.getInstance()
    val dow = cal.get(Calendar.DAY_OF_WEEK)
    val daysToAdd = when (dow) {
        Calendar.FRIDAY -> 3
        Calendar.SATURDAY -> 2
        Calendar.SUNDAY -> 1
        else -> 1
    }
    val targetCal = (cal.clone() as Calendar).apply {
        add(Calendar.DAY_OF_MONTH, daysToAdd)
    }
    val sdfIso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val sdfReadable = SimpleDateFormat("d MMMM", Locale("ru"))
    val tomorrowDate = Date(System.currentTimeMillis() + 86_400_000L)
    val isWeekendJump = dow == Calendar.FRIDAY || dow == Calendar.SATURDAY || dow == Calendar.SUNDAY
    return NextSchoolDayInfo(
        targetIso = sdfIso.format(targetCal.time),
        targetReadable = sdfReadable.format(targetCal.time),
        tomorrowIso = sdfIso.format(tomorrowDate),
        tomorrowFormatted = sdfReadable.format(tomorrowDate),
        dayTitle = if (isWeekendJump) "на понедельник" else "на завтра",
        isWeekendJump = isWeekendJump
    )
}

fun HomeworkItem.matchesNextSchoolDay(info: NextSchoolDayInfo): Boolean {
    return (rawTargetDate.isNotBlank() && (rawTargetDate == info.targetIso || rawTargetDate == info.tomorrowIso)) ||
        targetDate == "Завтра" || targetDate.equals(info.targetReadable, ignoreCase = true) ||
        (rawDueDate.isNotBlank() && (rawDueDate == info.targetIso || rawDueDate == info.tomorrowIso)) ||
        dueDate == "Завтра" || dueDate.equals(info.targetReadable, ignoreCase = true) ||
        dueDate.equals(info.tomorrowFormatted, ignoreCase = true)
}

fun formatRussianTasksRemaining(count: Int): String {
    val mod100 = count % 100
    val mod10 = count % 10
    val word = when {
        mod100 in 11..14 -> "заданий"
        mod10 == 1 -> "задание"
        mod10 in 2..4 -> "задания"
        else -> "заданий"
    }
    return "$count $word"
}

/**
 * M3 Expressive Check Toggle с морфингом формы (squircle 9dp -> circle 13dp) и touch target 48dp.
 */
@Composable
fun ExpressiveHomeworkCheckToggle(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticFeedbackEnabled.current
    val springEnabled = LocalSpringPhysicsEnabled.current

    val cornerRadius by animateDpAsState(
        targetValue = if (checked) 13.dp else 9.dp,
        animationSpec = if (springEnabled) spring(dampingRatio = 0.9f, stiffness = 1400f) else snap(),
        label = "hwCheckCorner"
    )
    val fillColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = if (springEnabled) spring(dampingRatio = 1.0f, stiffness = 3800f) else snap(),
        label = "hwCheckFill"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
        animationSpec = if (springEnabled) spring(dampingRatio = 1.0f, stiffness = 3800f) else snap(),
        label = "hwCheckBorder"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.5f,
        animationSpec = if (springEnabled) spring(dampingRatio = 0.85f, stiffness = 1400f) else snap(),
        label = "hwCheckScale"
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                role = Role.Checkbox,
                onClick = {
                    if (hapticEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onToggle()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(cornerRadius))
                .background(fillColor)
                .border(
                    width = if (checked) 0.dp else 1.8.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(cornerRadius)
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = checked,
                transitionSpec = {
                    if (springEnabled) {
                        (fadeIn(animationSpec = spring(stiffness = 2000f)) + scaleIn(initialScale = 0.6f))
                            .togetherWith(fadeOut(animationSpec = spring(stiffness = 2000f)) + scaleOut(targetScale = 0.6f))
                    } else {
                        fadeIn(snap()) togetherWith fadeOut(snap())
                    }
                },
                label = "hwCheckIcon"
            ) { isChecked ->
                if (isChecked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Выполнено",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer {
                                scaleX = checkScale
                                scaleY = checkScale
                            }
                    )
                } else {
                    Spacer(modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

/**
 * Карточка-сегмент домашнего задания в стиле Material 3 Expressive Lists.
 * Используется в сегментированных группах (зазор 2dp) на Главной и в меню Домашки.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpressiveHomeworkSegmentCard(
    homework: HomeworkItem,
    shape: Shape,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    maxDescriptionLines: Int = 3,
    showDateBadge: Boolean = true
) {
    val springEnabled = LocalSpringPhysicsEnabled.current
    val isDark = MaterialTheme.colorScheme.onSurface.luminance() > 0.5f

    val containerColor by animateColorAsState(
        targetValue = if (homework.isDone) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = if (springEnabled) spring(dampingRatio = 1.0f, stiffness = 1600f) else snap(),
        label = "hwCardBg"
    )

    val displayDate = remember(homework.targetDate, homework.dueDate) {
        if (homework.targetDate.isNotBlank()) homework.targetDate else homework.dueDate
    }
    val isToday = remember(homework.dueDate, homework.targetDate) {
        homework.dueDate.equals("Сегодня", ignoreCase = true) ||
            homework.targetDate.equals("Сегодня", ignoreCase = true)
    }
    val isTomorrow = remember(homework.dueDate, homework.targetDate) {
        homework.dueDate.equals("Завтра", ignoreCase = true) ||
            homework.targetDate.equals("Завтра", ignoreCase = true)
    }
    val isUrgent = !homework.isDone && (isToday || isTomorrow)

    val dateChipBg = when {
        homework.isDone -> MaterialTheme.colorScheme.surfaceContainerHigh
        isToday -> MaterialTheme.colorScheme.errorContainer
        isTomorrow -> if (isDark) ScoreOrangeContainerDark else ScoreOrangeContainerLight
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val dateChipFg = when {
        homework.isDone -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
        isToday -> MaterialTheme.colorScheme.onErrorContainer
        isTomorrow -> if (isDark) ScoreOrangeDark else ScoreOrangeLight
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val hasSeparateDue = remember(homework.rawTargetDate, homework.rawDueDate, homework.dueDate) {
        homework.rawTargetDate.isNotBlank() &&
            homework.rawDueDate.isNotBlank() &&
            homework.rawTargetDate != homework.rawDueDate &&
            homework.dueDate.isNotBlank()
    }

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            ExpressiveHomeworkCheckToggle(
                checked = homework.isDone,
                onToggle = onToggle
            )

            Spacer(modifier = Modifier.width(4.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 4.dp, bottom = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = homework.subject.ifBlank { "Предмет" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (homework.isDone) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (showDateBadge && displayDate.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = PillShape,
                            color = dateChipBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isUrgent) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = dateChipFg,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Text(
                                    text = displayDate,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = dateChipFg,
                                    softWrap = false,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinkifiedText(
                    text = homework.description.ifBlank { "Описание задания отсутствует" },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textDecoration = if (homework.isDone) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (homework.isDone) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = maxDescriptionLines,
                    overflow = TextOverflow.Ellipsis
                )

                if (homework.hasDigitalTest || hasSeparateDue) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (homework.hasDigitalTest) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (homework.isDone) {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FactCheck,
                                        contentDescription = null,
                                        tint = if (homework.isDone) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        },
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Тест ЦДЗ",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (homework.isDone) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        }
                                    )
                                }
                            }
                        }

                        if (hasSeparateDue) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    text = "Сдать до ${homework.dueDate}",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier
                    .padding(top = 13.dp)
                    .size(18.dp)
            )
        }
    }
}
