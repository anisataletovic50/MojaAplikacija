package com.example.myapplication

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

// Zadatak 3: u upitu se piše ime TABELE (students) i KOLONE, ne ime klase
@Dao
interface StudentDao {

    // Flow: kad se tabela promijeni, Room sam pošalje novu listu
    @Query("SELECT * FROM students ORDER BY name")
    fun observeAll(): Flow<List<StudentEntity>>

    // ubaci nove, a redove sa istim id zamijeni
    @Upsert
    suspend fun upsertAll(students: List<StudentEntity>)

    @Query("SELECT COUNT(*) FROM students")
    suspend fun count(): Int
}
