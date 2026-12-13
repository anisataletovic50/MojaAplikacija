package com.example.myapplication

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Zadatak 5: ekran čita samo bazu, mreža samo puni bazu
class StudentsRepository(
    private val api: StudentsApi,
    private val dao: StudentDao
) {
    val students: Flow<List<StudentDto>> =
        dao.observeAll().map { list -> list.map { it.toDto() } }

    suspend fun refresh() {
        // 1) preuzmi listu sa api-ja (ako baci izuzetak, ovdje se staje i baza se ne dira)
        val remote = api.getStudents()
        // 2) upiši je u bazu
        dao.upsertAll(remote.map { it.toEntity() })
        // 3) log
        Log.d("Lab8", "Saved ${remote.size} students, in database: ${dao.count()}")
    }
}
// Predvidi Dio 3: Ako api.getStudents() baci IOException, izuzetak izlazi iz
// refresh() prije upsertAll,
// pa se baza ne mijenja i u njoj ostaje zadnja dobra lista.