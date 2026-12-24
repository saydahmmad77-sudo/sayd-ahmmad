package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceRecordEntity
import com.example.data.AttendanceRepository
import com.example.data.StudentEntity
import com.example.data.StudentSummary
import com.example.util.UrduDateUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AttendanceFilter {
    ALL,
    PRESENT,
    ABSENT,
    UNMARKED
}

enum class MainTab {
    REGISTER,
    REPORTS
}

data class DailyStats(
    val totalStudents: Int = 0,
    val presentToday: Int = 0,
    val absentToday: Int = 0,
    val unmarkedToday: Int = 0,
    val totalPresentRecords: Int = 0,
    val totalAbsentRecords: Int = 0
) {
    val todayPercent: Int
        get() = if (totalStudents == 0) 0 else ((presentToday * 100f) / totalStudents).toInt()

    val overallPercent: Int
        get() {
            val total = totalPresentRecords + totalAbsentRecords
            return if (total == 0) 0 else ((totalPresentRecords * 100f) / total).toInt()
        }
}

data class AttendanceUiState(
    val selectedDateKey: String = UrduDateUtils.todayKey(),
    val searchQuery: String = "",
    val reportSearchQuery: String = "",
    val selectedFilter: AttendanceFilter = AttendanceFilter.ALL,
    val allSummaries: List<StudentSummary> = emptyList(),
    val filteredDailySummaries: List<StudentSummary> = emptyList(),
    val filteredReportSummaries: List<StudentSummary> = emptyList(),
    val stats: DailyStats = DailyStats(),
    val recordsByStudent: Map<Long, List<AttendanceRecordEntity>> = emptyMap(),
    val isLoading: Boolean = true
)

sealed interface UiEvent {
    data class ShowMessage(val message: String) : UiEvent
}

class AttendanceViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val selectedDateKey = MutableStateFlow(UrduDateUtils.todayKey())
    private val searchQuery = MutableStateFlow("")
    private val reportSearchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(AttendanceFilter.ALL)

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val filtersFlow = combine(
        selectedDateKey,
        searchQuery,
        reportSearchQuery,
        selectedFilter
    ) { date, query, reportQuery, filter ->
        FilterParams(date, query, reportQuery, filter)
    }

    val uiState: StateFlow<AttendanceUiState> = combine(
        repository.allStudents,
        repository.allRecords,
        filtersFlow
    ) { students, records, filters ->
        val recordsMap = records.groupBy { it.studentId }

        val summaries = students.map { student ->
            val studentRecords = recordsMap[student.id].orEmpty()
            var presentTotal = 0
            var absentTotal = 0
            var statusOnDate: Boolean? = null

            for (record in studentRecords) {
                if (record.isPresent) presentTotal++ else absentTotal++
                if (record.dateKey == filters.dateKey) {
                    statusOnDate = record.isPresent
                }
            }

            StudentSummary(
                student = student,
                presentCount = presentTotal,
                absentCount = absentTotal,
                selectedDateStatus = statusOnDate
            )
        }

        val dailyQuery = filters.searchQuery.trim()
        val filteredDaily = summaries.filter { summary ->
            val matchesQuery = dailyQuery.isEmpty() ||
                summary.student.name.contains(dailyQuery, ignoreCase = true) ||
                summary.student.className.contains(dailyQuery, ignoreCase = true)

            val matchesFilter = when (filters.selectedFilter) {
                AttendanceFilter.ALL -> true
                AttendanceFilter.PRESENT -> summary.selectedDateStatus == true
                AttendanceFilter.ABSENT -> summary.selectedDateStatus == false
                AttendanceFilter.UNMARKED -> summary.selectedDateStatus == null
            }
            matchesQuery && matchesFilter
        }

        val rQuery = filters.reportSearchQuery.trim()
        val filteredReports = summaries.filter { summary ->
            rQuery.isEmpty() ||
                summary.student.name.contains(rQuery, ignoreCase = true) ||
                summary.student.className.contains(rQuery, ignoreCase = true)
        }

        val presentToday = summaries.count { it.selectedDateStatus == true }
        val absentToday = summaries.count { it.selectedDateStatus == false }
        val unmarkedToday = summaries.size - presentToday - absentToday
        val totalPresentAll = records.count { it.isPresent }
        val totalAbsentAll = records.size - totalPresentAll

        AttendanceUiState(
            selectedDateKey = filters.dateKey,
            searchQuery = filters.searchQuery,
            reportSearchQuery = filters.reportSearchQuery,
            selectedFilter = filters.selectedFilter,
            allSummaries = summaries,
            filteredDailySummaries = filteredDaily,
            filteredReportSummaries = filteredReports,
            stats = DailyStats(
                totalStudents = summaries.size,
                presentToday = presentToday,
                absentToday = absentToday,
                unmarkedToday = unmarkedToday,
                totalPresentRecords = totalPresentAll,
                totalAbsentRecords = totalAbsentAll
            ),
            recordsByStudent = recordsMap,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = AttendanceUiState()
    )

    fun shiftDate(daysDelta: Int) {
        val nextKey = UrduDateUtils.shiftDateKey(selectedDateKey.value, daysDelta)
        if (!UrduDateUtils.isFuture(nextKey)) {
            selectedDateKey.value = nextKey
        }
    }

    fun jumpToToday() {
        selectedDateKey.value = UrduDateUtils.todayKey()
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun updateReportSearchQuery(query: String) {
        reportSearchQuery.value = query
    }

    fun selectFilter(filter: AttendanceFilter) {
        selectedFilter.value = filter
    }

    fun addStudent(
        name: String,
        className: String,
        initialIsPresent: Boolean?,
        messageOnSuccess: String
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addStudent(
                name = name,
                className = className,
                initialDateKey = if (initialIsPresent != null) selectedDateKey.value else null,
                initialIsPresent = initialIsPresent
            )
            _events.tryEmit(UiEvent.ShowMessage(messageOnSuccess))
        }
    }

    fun updateStudent(student: StudentEntity, newName: String, newClassName: String, message: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.updateStudent(student, newName, newClassName)
            _events.tryEmit(UiEvent.ShowMessage(message))
        }
    }

    fun deleteStudent(studentId: Long, message: String) {
        viewModelScope.launch {
            repository.deleteStudent(studentId)
            _events.tryEmit(UiEvent.ShowMessage(message))
        }
    }

    fun toggleAttendanceForDate(
        studentId: Long,
        dateKey: String,
        isPresent: Boolean,
        currentStatus: Boolean?
    ) {
        viewModelScope.launch {
            if (currentStatus == isPresent) {
                repository.clearAttendance(studentId, dateKey)
            } else {
                repository.setAttendance(studentId, dateKey, isPresent)
            }
        }
    }

    fun setAttendanceExplicit(studentId: Long, dateKey: String, isPresent: Boolean) {
        viewModelScope.launch {
            repository.setAttendance(studentId, dateKey, isPresent)
        }
    }

    fun clearAttendance(studentId: Long, dateKey: String, message: String) {
        viewModelScope.launch {
            repository.clearAttendance(studentId, dateKey)
            _events.tryEmit(UiEvent.ShowMessage(message))
        }
    }

    fun markAllVisible(isPresent: Boolean) {
        val visibleIds = uiState.value.filteredDailySummaries.map { it.student.id }
        if (visibleIds.isEmpty()) return
        val date = selectedDateKey.value
        viewModelScope.launch {
            repository.markAllForDate(visibleIds, date, isPresent)
        }
    }

    private data class FilterParams(
        val dateKey: String,
        val searchQuery: String,
        val reportSearchQuery: String,
        val selectedFilter: AttendanceFilter
    )

    class Factory(private val repository: AttendanceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AttendanceViewModel::class.java)) {
                return AttendanceViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
