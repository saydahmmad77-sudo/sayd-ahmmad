package com.example.data

import kotlinx.coroutines.flow.Flow

class AttendanceRepository(private val dao: AttendanceDao) {

    val allStudents: Flow<List<StudentEntity>> = dao.observeAllStudents()
    val allRecords: Flow<List<AttendanceRecordEntity>> = dao.observeAllRecords()

    fun observeStudent(studentId: Long): Flow<StudentEntity?> =
        dao.observeStudentById(studentId)

    fun observeRecordsForStudent(studentId: Long): Flow<List<AttendanceRecordEntity>> =
        dao.observeRecordsForStudent(studentId)

    suspend fun addStudent(
        name: String,
        className: String,
        initialDateKey: String? = null,
        initialIsPresent: Boolean? = null
    ): Long {
        val cleanName = name.trim()
        val cleanClass = className.trim()
        val studentId = dao.insertStudent(
            StudentEntity(name = cleanName, className = cleanClass)
        )
        if (initialDateKey != null && initialIsPresent != null) {
            dao.upsertRecord(
                AttendanceRecordEntity(
                    studentId = studentId,
                    dateKey = initialDateKey,
                    isPresent = initialIsPresent
                )
            )
        }
        return studentId
    }

    suspend fun updateStudent(student: StudentEntity, newName: String, newClassName: String) {
        dao.updateStudent(
            student.copy(name = newName.trim(), className = newClassName.trim())
        )
    }

    suspend fun deleteStudent(studentId: Long) {
        dao.deleteStudentById(studentId)
    }

    suspend fun setAttendance(studentId: Long, dateKey: String, isPresent: Boolean) {
        val existing = dao.getRecord(studentId, dateKey)
        if (existing != null) {
            dao.upsertRecord(
                existing.copy(
                    isPresent = isPresent,
                    updatedAt = System.currentTimeMillis()
                )
            )
        } else {
            dao.upsertRecord(
                AttendanceRecordEntity(
                    studentId = studentId,
                    dateKey = dateKey,
                    isPresent = isPresent
                )
            )
        }
    }

    suspend fun clearAttendance(studentId: Long, dateKey: String) {
        dao.deleteRecord(studentId, dateKey)
    }

    suspend fun markAllForDate(studentIds: List<Long>, dateKey: String, isPresent: Boolean) {
        val now = System.currentTimeMillis()
        val records = studentIds.map { id ->
            AttendanceRecordEntity(
                studentId = id,
                dateKey = dateKey,
                isPresent = isPresent,
                updatedAt = now
            )
        }
        dao.upsertRecords(records)
    }
}
