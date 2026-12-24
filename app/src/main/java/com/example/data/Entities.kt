package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val className: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "attendance_records",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["studentId"]),
        Index(value = ["dateKey"]),
        Index(value = ["studentId", "dateKey"], unique = true)
    ]
)
data class AttendanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val studentId: Long,
    val dateKey: String,
    val isPresent: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)

data class StudentSummary(
    val student: StudentEntity,
    val presentCount: Int,
    val absentCount: Int,
    val selectedDateStatus: Boolean? // true = present, false = absent, null = unmarked
) {
    val totalDays: Int get() = presentCount + absentCount
    val attendancePercent: Int
        get() = if (totalDays == 0) 0 else ((presentCount * 100f) / totalDays).toInt()
}
