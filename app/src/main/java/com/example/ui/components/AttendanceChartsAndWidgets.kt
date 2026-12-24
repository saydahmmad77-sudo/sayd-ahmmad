package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.LocalAttendanceColors

@Composable
fun HeroBannerHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.primary)
            .aspectRatio(2.35f)
    ) {
        AsyncImage(
            model = R.drawable.img_hero_banner,
            contentDescription = stringResource(R.string.cd_hero_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle radial dark emerald scrim so Urdu calligraphy always pops cleanly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xB8052A1E),
                            Color(0x55052A1E),
                            Color(0x22052A1E)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall,
                color = Color(0xFFFDF7E7),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFE7CA7E),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StudentAvatar(
    name: String,
    size: Dp = 44.dp,
    status: Boolean? = null,
    modifier: Modifier = Modifier
) {
    val attendanceColors = LocalAttendanceColors.current
    val initial = name.trim().firstOrNull()?.toString() ?: "ط"

    val bgColor = when (status) {
        true -> attendanceColors.presentContainer
        false -> attendanceColors.absentContainer
        null -> attendanceColors.goldContainer
    }
    val fgColor = when (status) {
        true -> attendanceColors.onPresentContainer
        false -> attendanceColors.onAbsentContainer
        null -> attendanceColors.onGoldContainer
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = fgColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun StatusTogglePill(
    label: String,
    isPresentOption: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val attendanceColors = LocalAttendanceColors.current
    val activeBg = if (isPresentOption) attendanceColors.present else attendanceColors.absent
    val inactiveBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    val inactiveBorder = if (isPresentOption) {
        attendanceColors.present.copy(alpha = 0.35f)
    } else {
        attendanceColors.absent.copy(alpha = 0.35f)
    }

    val backgroundColor by animateColorAsState(
        targetValue = if (selected) activeBg else inactiveBg,
        animationSpec = spring(),
        label = "pill_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else if (isPresentOption) attendanceColors.present else attendanceColors.absent,
        animationSpec = spring(),
        label = "pill_fg"
    )
    val borderStroke = if (selected) null else BorderStroke(1.dp, inactiveBorder)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = backgroundColor,
        border = borderStroke,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = when {
                    isPresentOption && selected -> Icons.Filled.CheckCircle
                    isPresentOption -> Icons.Outlined.CheckCircle
                    selected -> Icons.Filled.Cancel
                    else -> Icons.Outlined.Cancel
                },
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatTile(
    count: Int,
    label: String,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AttendanceDonutChart(
    presentCount: Int,
    absentCount: Int,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 18.dp
) {
    val attendanceColors = LocalAttendanceColors.current
    val total = presentCount + absentCount
    val targetPresentRatio = if (total == 0) 0f else presentCount.toFloat() / total.toFloat()
    val animatedRatio by animateFloatAsState(
        targetValue = targetPresentRatio,
        animationSpec = tween(durationMillis = 650),
        label = "donut_ratio"
    )
    val percentage = if (total == 0) 0 else (targetPresentRatio * 100).toInt()
    val chartDescription = stringResource(R.string.cd_attendance_chart)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val presentColor = attendanceColors.present
    val absentColor = attendanceColors.absent

    Box(
        modifier = modifier
            .size(164.dp)
            .semantics { contentDescription = chartDescription },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val diameter = size.minDimension - strokePx
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            val style = Stroke(width = strokePx, cap = StrokeCap.Round)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = style
            )

            if (total > 0) {
                val presentSweep = animatedRatio * 360f
                val absentSweep = (1f - animatedRatio) * 360f

                if (absentSweep > 1f) {
                    drawArc(
                        color = absentColor,
                        startAngle = -90f + presentSweep,
                        sweepAngle = absentSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = style
                    )
                }
                if (presentSweep > 1f) {
                    drawArc(
                        color = presentColor,
                        startAngle = -90f,
                        sweepAngle = presentSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = style
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.headlineMedium,
                color = when {
                    total == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
                    percentage >= 75 -> presentColor
                    percentage >= 50 -> attendanceColors.goldAccent
                    else -> absentColor
                }
            )
            Text(
                text = stringResource(R.string.label_attendance_rate),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun StudentEditorDialog(
    isEdit: Boolean,
    initialName: String = "",
    initialClassName: String = "",
    onDismiss: () -> Unit,
    onConfirm: (name: String, className: String, initialIsPresent: Boolean?) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var className by remember { mutableStateOf(initialClassName) }
    var showError by remember { mutableStateOf(false) }
    var initialStatus by remember { mutableStateOf<Boolean?>(true) }

    val submit = {
        if (name.trim().isEmpty()) {
            showError = true
        } else {
            onConfirm(name.trim(), className.trim(), if (isEdit) null else initialStatus)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.PersonAdd,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = stringResource(if (isEdit) R.string.edit_student else R.string.add_student),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (showError && it.isNotBlank()) showError = false
                    },
                    label = { Text(stringResource(R.string.student_name_label)) },
                    placeholder = { Text(stringResource(R.string.student_name_hint)) },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(stringResource(R.string.student_name_error)) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_name_input")
                )

                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    label = { Text(stringResource(R.string.student_class_label)) },
                    placeholder = { Text(stringResource(R.string.student_class_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_class_input")
                )

                if (!isEdit) {
                    Text(
                        text = stringResource(R.string.mark_today_optional),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusTogglePill(
                            label = stringResource(R.string.status_present),
                            isPresentOption = true,
                            selected = initialStatus == true,
                            onClick = { initialStatus = if (initialStatus == true) null else true },
                            testTag = "dialog_initial_present",
                            modifier = Modifier.weight(1f)
                        )
                        StatusTogglePill(
                            label = stringResource(R.string.status_absent),
                            isPresentOption = false,
                            selected = initialStatus == false,
                            onClick = { initialStatus = if (initialStatus == false) null else false },
                            testTag = "dialog_initial_absent",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = submit,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("dialog_save_student_button")
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("dialog_cancel_button")
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
fun DeleteStudentConfirmDialog(
    studentName: String,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.delete_confirm_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Text(
                text = stringResource(R.string.delete_confirm_message, studentName),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_delete_button")
            ) {
                Text(stringResource(R.string.delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cancel_delete_button")
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
