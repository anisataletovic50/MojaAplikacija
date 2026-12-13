package com.example.myapplication

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StudentRow(
    student: StudentDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth().clickable { onClick() }) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = student.photoUrl,
                contentDescription = student.name,
                placeholder = ColorPainter(Color.LightGray),
                error = ColorPainter(Color(0xFFE57373)),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(56.dp).clip(CircleShape)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(student.name, style = MaterialTheme.typography.titleMedium)
                Text("${student.index} · year ${student.year}")
            }
        }
    }
}

// minSdk je 24, a java.time radi tek od 26, zato SimpleDateFormat
fun lastSyncLabel(time: Long?): String =
    if (time == null) "Never synced"
    else "Last sync: " + SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(time))

// Zadatak 7 + 10: stateless ekran, jedan Column
@Composable
fun StudentsScreen(
    state: StudentsUiState,
    onRefresh: () -> Unit,
    onSortChange: (SortOrder) -> Unit,
    onStudentClick: (StudentDto) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Students (${state.students.size})",
                style = MaterialTheme.typography.titleLarge
            )
            TextButton(onClick = onRefresh, enabled = !state.refreshing) { Text("Refresh") }
        }

        Text(
            lastSyncLabel(state.lastSync),
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SortOrder.entries.forEach { option ->
                FilterChip(
                    selected = state.sort == option,
                    onClick = { onSortChange(option) },
                    label = { Text(if (option == SortOrder.NAME) "Name" else "Index") }
                )
            }
        }

        if (state.refreshing) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        state.error?.let {
            Spacer(Modifier.height(4.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        if (state.students.isEmpty() && !state.refreshing) {
            Spacer(Modifier.height(16.dp))
            Text("No saved students yet. Connect to the internet and tap Refresh.")
        }

        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.students, key = { it.id }) { student ->
                StudentRow(student, onClick = { onStudentClick(student) })
            }
        }
    }
}

private val previewStudents = listOf(
    StudentDto(1, "Amina Bajrektarević", "IB101", 2, null),
    StudentDto(2, "Amir Imširović", "IB102", 2, null)
)

@Preview(showBackground = true)
@Composable
fun PreviewStudentsList() {
    StudentsScreen(StudentsUiState(students = previewStudents), {}, {}, {})
}

@Preview(showBackground = true)
@Composable
fun PreviewStudentsOffline() {
    StudentsScreen(
        StudentsUiState(students = previewStudents, error = "Offline. Showing saved students."),
        {}, {}, {}
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewStudentsEmpty() {
    StudentsScreen(StudentsUiState(), {}, {}, {})
}

@Composable
fun StudentsRoute(
    onStudentClick: (StudentDto) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current.applicationContext // ne Activity: ViewModel živi duže
    val vm: StudentsViewModel = viewModel {
        StudentsViewModel(
            StudentsRepository(Network.api, AppDatabase.get(context).studentDao()),
            SettingsRepository(context.settingsDataStore)
        )
    }
    val state by vm.uiState.collectAsStateWithLifecycle()

    StudentsScreen(
        state = state,
        onRefresh = vm::refresh,
        onSortChange = vm::setSort,
        onStudentClick = onStudentClick,
        modifier = modifier
    )
}
// Predvidi Dio 5 a): Ostaje izabran Index jer je sortiranje zapisano u DataStore na disku.
// Predvidi Dio 5 b): Clear storage briše i bazu i DataStore, pa je sortiranje opet Name,
// piše "Never synced", a bez interneta je lista prazna sa porukom "No saved students yet...".