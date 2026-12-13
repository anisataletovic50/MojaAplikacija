package com.example.myapplication

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Zadatak 2: jedna instanca = jedan red u tabeli "students"
@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: Int,
    val name: String,
    // "index" je SQL riječ (CREATE INDEX), pa kolona ima drugo ime
    @ColumnInfo(name = "student_index") val index: String,
    val year: Int,
    val photoUrl: String?
)

fun StudentDto.toEntity(): StudentEntity =
    StudentEntity(id = id, name = name, index = index, year = year, photoUrl = photoUrl)

fun StudentEntity.toDto(): StudentDto =
    StudentDto(id = id, name = name, index = index, year = year, photoUrl = photoUrl)
