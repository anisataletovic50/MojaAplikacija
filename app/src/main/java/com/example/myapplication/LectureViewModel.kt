package com.example.myapplication

import ba.untz.attendance1.CheckIn
import ba.untz.attendance1.CheckInStatus
import ba.untz.attendance1.Window

data class LectureUiState(
    val lecture: Lecture,
    val openWindow: Window? = null,
    val checkIns: List<CheckIn> = emptyList(),
    val query: String = "",
    val onlyLate: Boolean = false
) {
    val inWindow: List<CheckIn>
        get() = if (openWindow == null) checkIns
        else checkIns.filter { it.window == openWindow }

    val shown: List<CheckIn>
        get() = inWindow.filter {
            it.student.name.contains(query, ignoreCase = true) &&
                    (!onlyLate || it.status is CheckInStatus.Late)
        }
}