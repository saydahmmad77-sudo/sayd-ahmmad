package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AttendanceRepository
import com.example.data.RahimiyahDatabase
import com.example.ui.AttendanceViewModel
import com.example.ui.MainTab
import com.example.ui.UiEvent
import com.example.ui.components.StudentEditorDialog
import com.example.ui.screens.DailyRegisterScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.StudentDetailScreen
import com.example.ui.theme.RahimiyahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RahimiyahTheme {
                DarulUloomRahimiyahApp()
            }
        }
    }
}

@Composable
fun DarulUloomRahimiyahApp() {
    val context = LocalContext.current
    val repository = remember {
        AttendanceRepository(RahimiyahDatabase.getInstance(context).attendanceDao())
    }
    val viewModel: AttendanceViewModel = viewModel(
        factory = AttendanceViewModel.Factory(repository)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var activeTab by rememberSaveable { mutableStateOf(MainTab.REGISTER) }
    var selectedStudentId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    val selectedSummary = selectedStudentId?.let { id ->
        uiState.allSummaries.firstOrNull { it.student.id == id }
    }

    if (selectedSummary != null) {
        val records = uiState.recordsByStudent[selectedSummary.student.id].orEmpty()
        val updatedMsg = stringResource(R.string.toast_student_updated)
        val deletedMsg = stringResource(R.string.toast_student_deleted, selectedSummary.student.name)
        val removedRecordMsg = stringResource(R.string.toast_record_removed)

        StudentDetailScreen(
            summary = selectedSummary,
            records = records,
            snackbarHostState = snackbarHostState,
            onBack = { selectedStudentId = null },
            onEditStudent = { newName, newClass ->
                viewModel.updateStudent(selectedSummary.student, newName, newClass, updatedMsg)
            },
            onDeleteStudent = {
                viewModel.deleteStudent(selectedSummary.student.id, deletedMsg)
                selectedStudentId = null
            },
            onToggleDateStatus = { dateKey, isPresent, currentStatus ->
                viewModel.toggleAttendanceForDate(
                    studentId = selectedSummary.student.id,
                    dateKey = dateKey,
                    isPresent = isPresent,
                    currentStatus = currentStatus
                )
            },
            onFlipHistoryRecord = { dateKey, newIsPresent ->
                viewModel.setAttendanceExplicit(selectedSummary.student.id, dateKey, newIsPresent)
            },
            onRemoveHistoryRecord = { dateKey ->
                viewModel.clearAttendance(selectedSummary.student.id, dateKey, removedRecordMsg)
            }
        )
    } else {
        val addedTemplate = stringResource(R.string.toast_student_added)

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 840.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                floatingActionButton = {
                    if (activeTab == MainTab.REGISTER) {
                        ExtendedFloatingActionButton(
                            onClick = { showAddDialog = true },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.PersonAdd,
                                    contentDescription = null
                                )
                            },
                            text = { Text(stringResource(R.string.add_student)) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("add_student_fab")
                        )
                    }
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            NavigationBarItem(
                                selected = activeTab == MainTab.REGISTER,
                                onClick = { activeTab = MainTab.REGISTER },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == MainTab.REGISTER) Icons.Filled.FactCheck
                                        else Icons.Outlined.FactCheck,
                                        contentDescription = stringResource(R.string.nav_attendance)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_attendance)) },
                                modifier = Modifier.testTag("nav_attendance_tab")
                            )
                            NavigationBarItem(
                                selected = activeTab == MainTab.REPORTS,
                                onClick = { activeTab = MainTab.REPORTS },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == MainTab.REPORTS) Icons.Filled.Assessment
                                        else Icons.Outlined.Assessment,
                                        contentDescription = stringResource(R.string.nav_reports)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_reports)) },
                                modifier = Modifier.testTag("nav_reports_tab")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Spacer(modifier = Modifier.height(16.dp))
                            NavigationRailItem(
                                selected = activeTab == MainTab.REGISTER,
                                onClick = { activeTab = MainTab.REGISTER },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == MainTab.REGISTER) Icons.Filled.FactCheck
                                        else Icons.Outlined.FactCheck,
                                        contentDescription = stringResource(R.string.nav_attendance)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_attendance)) },
                                modifier = Modifier.testTag("rail_attendance_tab")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            NavigationRailItem(
                                selected = activeTab == MainTab.REPORTS,
                                onClick = { activeTab = MainTab.REPORTS },
                                icon = {
                                    Icon(
                                        imageVector = if (activeTab == MainTab.REPORTS) Icons.Filled.Assessment
                                        else Icons.Outlined.Assessment,
                                        contentDescription = stringResource(R.string.nav_reports)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_reports)) },
                                modifier = Modifier.testTag("rail_reports_tab")
                            )
                        }
                    }

                    when (activeTab) {
                        MainTab.REGISTER -> {
                            DailyRegisterScreen(
                                uiState = uiState,
                                onShiftDate = viewModel::shiftDate,
                                onJumpToToday = viewModel::jumpToToday,
                                onSearchChange = viewModel::updateSearchQuery,
                                onSelectFilter = viewModel::selectFilter,
                                onToggleAttendance = { studentId, isPresent, currentStatus ->
                                    viewModel.toggleAttendanceForDate(
                                        studentId = studentId,
                                        dateKey = uiState.selectedDateKey,
                                        isPresent = isPresent,
                                        currentStatus = currentStatus
                                    )
                                },
                                onMarkAllVisible = viewModel::markAllVisible,
                                onOpenStudentDetail = { id -> selectedStudentId = id },
                                onOpenAddStudent = { showAddDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        MainTab.REPORTS -> {
                            ReportsScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateReportSearchQuery,
                                onOpenStudentDetail = { id -> selectedStudentId = id },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            StudentEditorDialog(
                isEdit = false,
                onDismiss = { showAddDialog = false },
                onConfirm = { name, className, initialIsPresent ->
                    showAddDialog = false
                    viewModel.addStudent(
                        name = name,
                        className = className,
                        initialIsPresent = initialIsPresent,
                        messageOnSuccess = String.format(addedTemplate, name)
                    )
                }
            )
        }
    }
}
