package com.example.myapplication

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

// PRIVREMENO: u Dijelu 5 ovo prelazi u SettingsRepository.kt
enum class SortOrder { NAME, INDEX }

data class StudentsUiState(
    val students: List<StudentDto> = emptyList(),
    val sort: SortOrder = SortOrder.NAME,   // Dio 5
    val lastSync: Long? = null,             // Dio 5
    val refreshing: Boolean = false,
    val error: String? = null
)

private data class RefreshStatus(val refreshing: Boolean = false, val error: String? = null)

class StudentsViewModel(private val repository: StudentsRepository) : ViewModel() {

    private val status = MutableStateFlow(RefreshStatus())

    val uiState: StateFlow<StudentsUiState> =
        combine(repository.students, status) { students, st ->
            StudentsUiState(
                students = students,
                refreshing = st.refreshing,
                error = st.error
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StudentsUiState())

    init {
        Log.d("Lab8", "StudentsViewModel created")
        refresh()
    }

    fun refresh() {
        status.value = RefreshStatus(refreshing = true)
        viewModelScope.launch {
            try {
                repository.refresh()
                status.value = RefreshStatus()
            } catch (e: IOException) {
                Log.e("Lab8", "Network error", e)
                status.value = RefreshStatus(error = "Offline. Showing saved students.")
            } catch (e: HttpException) {
                Log.e("Lab8", "HTTP error", e)
                status.value = RefreshStatus(error = "Server error: ${e.code()}. Showing saved students.")
            } catch (e: SerializationException) {
                Log.e("Lab8", "Bad JSON", e)
                status.value = RefreshStatus(error = "Unexpected data from the server. Showing saved students.")
            }
        }
    }
}