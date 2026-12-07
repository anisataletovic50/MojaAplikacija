package com.example.myapplication

import ba.untz.attendance1.Window
import ba.untz.attendance1.sampleCheckIns
import org.junit.Assert.assertEquals
import org.junit.Test

class LectureUiStateTest {

    private val base = LectureUiState(
        lecture = sampleLectures.last(),
        checkIns = sampleCheckIns
    )

    @Test
    fun noWindow_hasFifteenCheckIns() {
        assertEquals(15, base.shown.size)
    }

    @Test
    fun middle_hasSixCheckIns() {
        val state = base.copy(openWindow = Window.MIDDLE)
        assertEquals(6, state.inWindow.size)
    }

    @Test
    fun middle_onlyLate_givesFarisAndSelma() {
        val state = base.copy(openWindow = Window.MIDDLE, onlyLate = true)
        val names = state.shown.map { it.student.name }
        assertEquals(listOf("Faris Ćosić", "Selma Lugavić"), names)
    }

    @Test
    fun middle_queryAmi_givesAminaAndAmir() {
        val state = base.copy(openWindow = Window.MIDDLE, query = "ami")
        val names = state.shown.map { it.student.name }
        assertEquals(listOf("Amina Bajrektarević", "Amir Imširović"), names)
    }
}