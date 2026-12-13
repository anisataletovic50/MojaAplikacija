package com.example.myapplication

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudentsRepository(
    private val api: StudentsApi,
    private val dao: StudentDao
) {
    val students: Flow<List<StudentDto>> =
        dao.observeAll().map { list -> list.map { it.toDto() } }

    suspend fun refresh() {
        val remote = api.getStudents()
        dao.upsertAll(remote.map { it.toEntity() })
        // Zadatak 11: student koga više nema na serveru nestaje i iz baze
        dao.deleteAllExcept(remote.map { it.id })
        Log.d("Lab8", "Saved ${remote.size} students, in database: ${dao.count()}")
    }
}
