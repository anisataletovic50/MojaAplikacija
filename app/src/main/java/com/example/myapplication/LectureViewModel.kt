package com.example.myapplication

import androidx.lifecycle.ViewModel
import ba.untz.attendance1.CheckIn
import ba.untz.attendance1.CheckInStatus
import ba.untz.attendance1.Window
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ba.untz.attendance1.sampleCheckIns

//podaci odnosno stanja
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
//podaci(stanja) + funkcije koje mijenjaju ta stanja
class LectureViewModel(lectureId: String) : ViewModel(){
    class LectureViewModel(private val lectureId: String) : ViewModel() {

        // privatna kutija: samo ViewModel može pisati u nju
        private val _uiState = MutableStateFlow(
            LectureUiState(
                lecture = sampleLectures.first { it.id == lectureId },
                checkIns = sampleCheckIns
            )
        )

        // javno samo za čitanje
        val uiState: StateFlow<LectureUiState> = _uiState.asStateFlow()

        init {
            Log.d("Lab6", "ViewModel created: $lectureId")
        }

        // događaji: svaki zamjenjuje stanje kopijom
        fun openWindow(window: Window) {
            _uiState.update { it.copy(openWindow = window) }
        }

        fun setQuery(query: String) {
            _uiState.update { it.copy(query = query) }
        }

        fun setOnlyLate(onlyLate: Boolean) {
            _uiState.update { it.copy(onlyLate = onlyLate) }
        }

        fun addCheckIn(checkIn: CheckIn) {
            _uiState.update { it.copy(checkIns = it.checkIns + checkIn) }
        }

        override fun onCleared() {
            Log.d("Lab6", "ViewModel cleared: $lectureId")
        }
    }
}