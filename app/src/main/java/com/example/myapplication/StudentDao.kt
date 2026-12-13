package com.example.myapplication

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {

    @Query("SELECT * FROM students ORDER BY name")
    fun observeAll(): Flow<List<StudentEntity>>

    @Upsert
    suspend fun upsertAll(students: List<StudentEntity>)

    @Query("SELECT COUNT(*) FROM students")
    suspend fun count(): Int

    // Zadatak 11: briše sve redove čiji id NIJE u listi (studenti koje je server obrisao)
    @Query("DELETE FROM students WHERE id NOT IN (:ids)")
    suspend fun deleteAllExcept(ids: List<Int>)
}
