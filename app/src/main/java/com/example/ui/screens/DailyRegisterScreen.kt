package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.StudentSummary
import com.example.ui.AttendanceFilter
import com.example.ui.AttendanceUiState
import com.example.ui.components.HeroBannerHeader
import com.example.ui.components.StatTile
import com.example.ui.components.StatusTogglePill
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.LocalAttendanceColors
import com.example.util.UrduDateUtils

@Composable
fun DailyRegisterScreen(
    uiState: AttendanceUiState,
    onShiftDate: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (AttendanceFilter) -> Unit,
    onToggleAttendance: (studentId: Long, isPresent: Boolean, currentStatus: Boolean?) -> Unit,
    onMarkAllVisible: (Boolean) -> Unit,
    onOpenStudentDetail: (Long) -> Unit,
    onOpenAddStudent: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isToday = UrduDateUtils.isToday(uiState.selectedDateKey)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "hero_banner") {
                HeroBannerHeader(
                    title = stringResource(R.string.app_name),
                    subtitle = stringResource(R.string.app_subtitle)
                )
            }

            item(key = "date_switcher") {
                DateSwitcherCard(
                    dateKey = uiState.selectedDateKey,
                    isToday = isToday,
                    onPreviousDay = { onShiftDate(-1) },
                    onNextDay = { onShiftDate(1) },
                    onJumpToToday = onJumpToToday
                )
            }

            item(key = "daily_stats") {
                DailySummaryCard(
                    total = uiState.stats.totalStudents,
                    present = uiState.stats.presentToday,
                    absent = uiState.stats.absentToday,
                    unmarked = uiState.stats.unmarkedToday,
                    percent = uiState.stats.todayPercent,
                    onMarkAllPresent = { onMarkAllVisible(true) },
                    onMarkAllAbsent = { onMarkAllVisible(false) },
                    hasStudents = uiState.stats.totalStudents > 0
                )
            }

            if (uiState.allSummaries.isNotEmpty()) {
                item(key = "search_and_filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.search_placeholder),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onSearchChange("") },
                                        modifier = Modifier.testTag("clear_search_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.cd_clear_search)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_student_input")
                        )

                        FilterChipsRow(
                            selectedFilter = uiState.selectedFilter,
                            totalCount = uiState.stats.totalStudents,
                            presentCount = uiState.stats.presentToday,
                            absentCount = uiState.stats.absentToday,
                            unmarkedCount = uiState.stats.unmarkedToday,
                            onSelectFilter = onSelectFilter
                        )
                    }
                }
            }

            if (uiState.allSummaries.isEmpty()) {
                item(key = "empty_students") {
                    EmptyStudentsState(onAddFirstStudent = onOpenAddStudent)
                }
            } else if (uiState.filteredDailySummaries.isEmpty()) {
                item(key = "empty_filter") {
                    EmptyFilterState()
                }
            } else {
                items(
                    items = uiState.filteredDailySummaries,
                    key = { it.student.id }
                ) { summary ->
                    StudentAttendanceCard(
                        summary = summary,
                        onOpenDetail = { onOpenStudentDetail(summary.student.id) },
                        onMarkPresent = {
                            onToggleAttendance(summary.student.id, true, summary.selectedDateStatus)
                        },
                        onMarkAbsent = {
                            onToggleAttendance(summary.student.id, false, summary.selectedDateStatus)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DateSwitcherCard(
    dateKey: String,
    isToday: Boolean,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToToday: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // In RTL, ChevronRight points backward (start/right side) to previous day
            IconButton(
                onClick = onPreviousDay,
                modifier = Modifier.testTag("prev_day_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = stringResource(R.string.cd_prev_day),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = LocalAttendanceColors.current.goldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = UrduDateUtils.formatUrduFull(dateKey),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                AnimatedVisibility(visible = !isToday, enter = fadeIn(), exit = fadeOut()) {
                    TextButton(
                        onClick = onJumpToToday,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("jump_today_button")
                    ) {
                        Text(
                            text = stringResource(R.string.today_label_badge),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (isToday) {
                    Text(
                        text = stringResource(R.string.label_today),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(
                onClick = onNextDay,
                enabled = !isToday,
                modifier = Modifier.testTag("next_day_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = stringResource(R.string.cd_next_day),
                    tint = if (!isToday) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                )
            }
        }
    }
}

@Composable
private fun DailySummaryCard(
    total: Int,
    present: Int,
    absent: Int,
    unmarked: Int,
    percent: Int,
    hasStudents: Boolean,
    onMarkAllPresent: () -> Unit,
    onMarkAllAbsent: () -> Unit
) {
    val attendanceColors = LocalAttendanceColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = if (total == 0) 0f else present.toFloat() / total.toFloat(),
        animationSpec = tween(500),
        label = "daily_progress"
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile(
                    count = total,
                    label = stringResource(R.string.label_total_students),
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    count = present,
                    label = stringResource(R.string.status_present),
                    accentColor = attendanceColors.present,
                    containerColor = attendanceColors.presentContainer,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    count = absent,
                    label = stringResource(R.string.status_absent),
                    accentColor = attendanceColors.absent,
                    containerColor = attendanceColors.absentContainer,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    count = unmarked,
                    label = stringResource(R.string.status_unmarked),
                    accentColor = attendanceColors.goldAccent,
                    containerColor = attendanceColors.goldContainer.copy(alpha = 0.65f),
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.label_attendance_rate),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.labelLarge,
                        color = attendanceColors.present
                    )
                }
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = attendanceColors.present,
                    trackColor = if (absent > 0) attendanceColors.absentContainer
                    else MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(CircleShape)
                )
            }

            if (hasStudents) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = attendanceColors.presentContainer.copy(alpha = 0.7f),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = onMarkAllPresent)
                            .testTag("mark_all_present_button")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = null,
                                tint = attendanceColors.onPresentContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.mark_all_present),
                                style = MaterialTheme.typography.labelLarge,
                                color = attendanceColors.onPresentContainer,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = attendanceColors.absentContainer.copy(alpha = 0.7f),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = onMarkAllAbsent)
                            .testTag("mark_all_absent_button")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = attendanceColors.onAbsentContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.mark_all_absent),
                                style = MaterialTheme.typography.labelLarge,
                                color = attendanceColors.onAbsentContainer,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipsRow(
    selectedFilter: AttendanceFilter,
    totalCount: Int,
    presentCount: Int,
    absentCount: Int,
    unmarkedCount: Int,
    onSelectFilter: (AttendanceFilter) -> Unit
) {
    val attendanceColors = LocalAttendanceColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedFilter == AttendanceFilter.ALL,
            onClick = { onSelectFilter(AttendanceFilter.ALL) },
            label = { Text("${stringResource(R.string.status_all)} ($totalCount)") },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("filter_all_chip")
        )
        FilterChip(
            selected = selectedFilter == AttendanceFilter.PRESENT,
            onClick = { onSelectFilter(AttendanceFilter.PRESENT) },
            label = { Text("${stringResource(R.string.status_present)} ($presentCount)") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = attendanceColors.presentContainer,
                selectedLabelColor = attendanceColors.onPresentContainer
            ),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("filter_present_chip")
        )
        FilterChip(
            selected = selectedFilter == AttendanceFilter.ABSENT,
            onClick = { onSelectFilter(AttendanceFilter.ABSENT) },
            label = { Text("${stringResource(R.string.status_absent)} ($absentCount)") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = attendanceColors.absentContainer,
                selectedLabelColor = attendanceColors.onAbsentContainer
            ),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("filter_absent_chip")
        )
        FilterChip(
            selected = selectedFilter == AttendanceFilter.UNMARKED,
            onClick = { onSelectFilter(AttendanceFilter.UNMARKED) },
            label = { Text("${stringResource(R.string.status_unmarked)} ($unmarkedCount)") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = attendanceColors.goldContainer,
                selectedLabelColor = attendanceColors.onGoldContainer
            ),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("filter_unmarked_chip")
        )
    }
}

@Composable
private fun StudentAttendanceCard(
    summary: StudentSummary,
    onOpenDetail: () -> Unit,
    onMarkPresent: () -> Unit,
    onMarkAbsent: () -> Unit
) {
    val attendanceColors = LocalAttendanceColors.current
    val borderColor = when (summary.selectedDateStatus) {
        true -> attendanceColors.present.copy(alpha = 0.45f)
        false -> attendanceColors.absent.copy(alpha = 0.45f)
        null -> MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("student_card_${summary.student.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Tappable header opens the student's complete attendance summary & history
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClick = onOpenDetail)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("student_name_row_${summary.student.id}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudentAvatar(
                    name = summary.student.name,
                    size = 46.dp,
                    status = summary.selectedDateStatus
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.student.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (summary.student.className.isNotBlank()) {
                        Text(
                            text = summary.student.className,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(
                            R.string.record_count_summary,
                            summary.presentCount.toString(),
                            summary.absentCount.toString()
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = stringResource(R.string.cd_open_details),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Explicit Present & Absent 48.dp+ toggle controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusTogglePill(
                    label = stringResource(R.string.status_present),
                    isPresentOption = true,
                    selected = summary.selectedDateStatus == true,
                    onClick = onMarkPresent,
                    testTag = "mark_present_${summary.student.id}",
                    modifier = Modifier.weight(1f)
                )
                StatusTogglePill(
                    label = stringResource(R.string.status_absent),
                    isPresentOption = false,
                    selected = summary.selectedDateStatus == false,
                    onClick = onMarkAbsent,
                    testTag = "mark_absent_${summary.student.id}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun EmptyStudentsState(onAddFirstStudent: () -> Unit) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_students)
    } else {
        null
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = R.drawable.img_empty_students,
                contentDescription = stringResource(R.string.cd_empty_illustration),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(164.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.background)
            )
            Text(
                text = stringResource(R.string.empty_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onAddFirstStudent,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("empty_add_student_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.add_first_student),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun EmptyFilterState() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.empty_filter_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.empty_filter_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
