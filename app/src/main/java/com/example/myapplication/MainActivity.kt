package com.example.myapplication

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.getValue
import com.example.myapplication.ui.theme.MyApplicationTheme
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Switch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import ba.untz.attendance1.CheckIn
import ba.untz.attendance1.CheckInStatus
import ba.untz.attendance1.StatusKind
import ba.untz.attendance1.Student
import ba.untz.attendance1.Window
import ba.untz.attendance1.initials
import ba.untz.attendance1.label
import ba.untz.attendance1.sampleCheckIns
import ba.untz.attendance1.timeText
import androidx.compose.material3.Slider
import kotlin.math.roundToInt
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.untz.attendance1.startMinutes
import ba.untz.attendance1.toStatus
import android.util.Log

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Lab6", "Activity onCreate")
        enableEdgeToEdge()
        setContent {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                AppNavigation(modifier = Modifier.padding(innerPadding))
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("Lab6", "Activity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("Lab6", "Activity onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("Lab6", "Activity onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("Lab6", "Activity onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("Lab6", "Activity onDestroy")
    }
}

@Composable
fun StudentName(name:String){
    Text(text="Student: $name")
}

@Preview(name="prvi primjer", showBackground = true)
@Composable
fun PozivStudent(){
    Column(modifier = Modifier.padding(16.dp)){
        Text(text="Student: Anisa Taletovic")
        StudentName("ANISA TALETOVIC")
    }
}


@Composable
fun AttendanceSummary(checkIns:List<CheckIn>,modifier: Modifier= Modifier){
        val onTime=checkIns.count{it.status== CheckInStatus.OnTime}
        val late=checkIns.count{it.status is CheckInStatus.Late}
        val absent=checkIns.count{it.status== CheckInStatus.Absent}
    Text(text="On Time: $onTime  Late: $late  Absent: $absent")
}

@Preview(showBackground = true)
@Composable
fun AttendanceSummaryPreview(){
    AttendanceSummary(sampleCheckIns)
}

@Preview(showBackground = true)
@Composable
fun AttendanceSummaryPreview1(){
    AttendanceSummary(sampleCheckIns.filter{it.window== Window.MIDDLE})
}

@Composable
fun Avatar(checkIn: CheckIn,initials:String,modifier:Modifier=Modifier) {
    Box(modifier=modifier) {
        Box(
            modifier = modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
            if (checkIn.status is CheckInStatus.Late) {
                Box(
                    modifier = modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error)
                        .align(Alignment.BottomEnd)
                )
            }

    }
}
@Composable
fun StatusBadge(status: CheckInStatus,modifier:Modifier=Modifier) {
    Text(
        text=status.label(),
        color=status.color(),
        style= MaterialTheme.typography.labelMedium,
        modifier=modifier

    )
}


@Composable
fun CheckInRow(checkIn: CheckIn, modifier: Modifier= Modifier){
    Row(modifier=modifier.padding(all=8.dp)){
        Avatar(checkIn,checkIn.student.initials())

        Spacer(modifier=Modifier.width(8.dp))

        Column(Modifier.weight(1f)){
            Text(text=checkIn.student.name)
            Spacer(modifier=Modifier.height(4.dp))
            StatusBadge(checkIn.status)
        }
        Text(text=checkIn.timeText(),
            style= MaterialTheme.typography.titleMedium)
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCheckInRow(){
    CheckInRow(sampleCheckIns[1])
}

@Composable
fun CheckInStatus.color(): Color =when(this){
    CheckInStatus.Absent-> MaterialTheme.colorScheme.outline
    CheckInStatus.OnTime-> MaterialTheme.colorScheme.primary
    is CheckInStatus.Late-> MaterialTheme.colorScheme.error
}

@Preview(name="light",showBackground = true)
@Composable
fun PreviewCheckInRowLight(){
    MyApplicationTheme() {//umjesto Attendance1Theme
        Surface {
            CheckInRow(sampleCheckIns[1])
        }
    }
}

@Preview(name="dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewCheckInRowDark(){
    MyApplicationTheme() {//umjesto Attendance1Theme
        Surface {
            CheckInRow(sampleCheckIns[1])
        }
    }
}

@Composable
fun WindowControls(
    openWindow :Window?,
    onOpen:(Window)-> Unit,
    modifier: Modifier= Modifier
    ) {
Column(modifier=modifier) {
    Text(text="Open: ${openWindow?.label ?: "none"}")
    Row {
        Window.entries.forEach { it ->
            Button(
                onClick = { onOpen(it) },//sta se desi na klik definiramo lambdom
                modifier = Modifier,
                enabled = it != openWindow//da li se moze kliknuti
                //klikabilno je ako prozor trenutni nije jednak prozoru na kojem smo
            ) {
                Text(
                    text = it.label
                )
            }
        }

    }
}

}
@Composable
fun CheckInCard(checkIn: CheckIn,allCheckIns: List<CheckIn>, modifier: Modifier= Modifier){
    var otvoreno by remember { mutableStateOf(false) }
    var studentCheckIns=sampleCheckIns.filter{it.student==checkIn.student}
    Column(modifier=modifier.clickable{otvoreno=!otvoreno}){
        CheckInRow(checkIn)

        if(otvoreno){
            studentCheckIns.forEach { it->
                Text(
                    text="${it.window.label} : ${it.status.label()}"
                )
            }
        }

    }
}

//@Composable
//fun LateFilter(
//    onlyLate: Boolean,
//    onToggle:()-> Unit,
//    modifier: Modifier= Modifier,
//    enabled:Boolean=true
//){
//    Button(
//        onClick=onToggle,
//        modifier=modifier,
//        enabled = enabled
//
//    ) {
//        Text("Only Late")
//    }
//}

@Composable
fun SearchField(
    query: String,
    onQueryChange:(String)->Unit,
    modifier: Modifier= Modifier
){
    OutlinedTextField(
        value=query,
        onValueChange = onQueryChange,
        label={Text("Search student")},
        placeholder={Text("e.g.Amir")},
        singleLine = true,
        modifier=modifier.fillMaxWidth()

    )
}

@Composable
fun LateOnlySwitch(
    onlyLate: Boolean,
    onlyLateChange: (Boolean)->Unit,
    modifier: Modifier= Modifier
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = onlyLate, role = Role.Switch, onValueChange = onlyLateChange),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Only late", Modifier.weight(1f))
        Switch(checked = onlyLate, onCheckedChange = null)
    }
}


//onOnlyLateChange = { onlyLate = !onlyLate }
@Preview(showBackground = true)
@Composable
fun PreviewSwitchFalse(){
    LateOnlySwitch(onlyLate = false, onlyLateChange = {})
}
@Preview(showBackground = true)
@Composable
fun PreviewSwitchTrue(){
    LateOnlySwitch(onlyLate =true, onlyLateChange = {})
}
@Preview(showBackground = true)
@Composable
fun PreviewSearcField()
{
    SearchField("ami", onQueryChange = {})
}
//ukoliko isto napisemo i za professorScreen s obzirom da je OnValueChange prazna ona nece javiti da se nesto promjenilo
//tj nece javljati dogadja pa se stanje query ne mijenja i uvijek ostaj isto unutar searchFielda

@Composable
fun StatusPicker(
    selected: StatusKind,
    onSelect: (StatusKind) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.selectableGroup()) {
        StatusKind.entries.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = option == selected,
                        onClick = { onSelect(option) },
                        role = Role.RadioButton
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = option == selected, onClick = null)
                Spacer(Modifier.width(8.dp))
                Text(option.label)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewStatusPicker() {
    StatusPicker(selected = StatusKind.LATE, onSelect = {})
}

@Composable
fun LateMinutesSlider(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = if (enabled) "Late: $minutes min" else "Late: —")
        Slider(
            value = minutes.toFloat(),
            onValueChange = { onMinutesChange(it.roundToInt()) },
            valueRange = 5f..60f,
            steps = 10,
            enabled = enabled
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewLateMinutesSliderEnabled() {
    LateMinutesSlider(minutes = 15, onMinutesChange = {}, enabled = true)
}

@Preview(showBackground = true)
@Composable
fun PreviewLateMinutesSliderDisabled() {
    LateMinutesSlider(minutes = 15, onMinutesChange = {}, enabled = false)
}


@Composable
fun ProfessorScreen(
    state: LectureUiState,
    onOpen: (Window) -> Unit,
    onQueryChange: (String) -> Unit,
    onOnlyLateChange: (Boolean) -> Unit,
    onSave: (CheckIn) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Lecture ${state.lecture.number} · ${state.lecture.title}",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(8.dp))

        WindowControls(state.openWindow, onOpen = onOpen)
        Spacer(Modifier.height(8.dp))

        val window = state.openWindow
        if (window == null) {
            Text(text = "Open a window to see check-ins")
        } else {
            AttendanceSummary(state.inWindow)
            SearchField(query = state.query, onQueryChange = onQueryChange)
            LateOnlySwitch(onlyLate = state.onlyLate, onlyLateChange = onOnlyLateChange)

            if (state.shown.isEmpty()) {
                Text("No check-ins match the filter")
            } else {
                state.shown.forEach { CheckInCard(it, state.checkIns) }
            }

            ManualCheckInForm(
                window = window,
                existing = state.checkIns,
                onSave = onSave
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewProfessorScreenNoWindow() {
    ProfessorScreen(
        state = LectureUiState(lecture = sampleLectures.last(), checkIns = sampleCheckIns),
        onOpen = {}, onQueryChange = {}, onOnlyLateChange = {}, onSave = {}
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewProfessorScreenMiddleLate() {
    ProfessorScreen(
        state = LectureUiState(
            lecture = sampleLectures.last(),
            checkIns = sampleCheckIns,
            openWindow = Window.MIDDLE,
            onlyLate = true
        ),
        onOpen = {}, onQueryChange = {}, onOnlyLateChange = {}, onSave = {}
    )
}

@Preview
@Composable
fun PreviewWindowsControls(){
    WindowControls(Window.MIDDLE,onOpen={})
}

@Composable
fun StudentCard(checkIns: List<CheckIn>, student: Student) {
    var lateCount = 0
    var open by rememberSaveable { mutableStateOf(false)}
    Column(Modifier.background(Color.White).clickable { open = !open }) {
        Text(student.name, color = Color.Black)
        checkIns.filter { it.student == student }.forEach {
            if (it.status is CheckInStatus.Late) lateCount++
        }
        Text("Late: $lateCount")
        if (open) {
            Text(if (lateCount > 0) "PROBLEM" else "OK", color = Color.Red)
        }
    }
}

@Composable
fun ManualCheckInForm(
    window: Window,
    existing: List<CheckIn>,
    onSave: (CheckIn) -> Unit,
    modifier: Modifier = Modifier
) {
    var index by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(StatusKind.ON_TIME) }
    var minutes by rememberSaveable { mutableStateOf(15) }
    var confirmed by rememberSaveable { mutableStateOf(false) }

    val indexValid = Regex("IB\\d{3}").matches(index)
    val nameValid = name.trim().contains(" ")

    Column(modifier = modifier) {
        Text(
            text = "Manual check-in · ${window.label}",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = index,
            onValueChange = { index = it.uppercase() },
            label = { Text("Index") },
            isError = index.isNotEmpty() && !indexValid,
            supportingText = { Text("Format: IB + 3 digits") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("First and last name") },
            isError = name.isNotEmpty() && !nameValid,
            supportingText = { Text("e.g. Tarik Hodžić") },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        StatusPicker(selected = status, onSelect = { status = it })

        LateMinutesSlider(
            minutes = minutes,
            onMinutesChange = { minutes = it },
            enabled = status == StatusKind.LATE
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = confirmed,
                    role = Role.Checkbox,
                    onValueChange = { confirmed = it }
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = confirmed, onCheckedChange = null)
            Spacer(Modifier.width(8.dp))
            Text("Confirmed in person")
        }

        Button(
            onClick = {
                val checkInStatus = when (status) {
                    StatusKind.ON_TIME -> CheckInStatus.OnTime
                    StatusKind.LATE -> CheckInStatus.Late(minutes)
                    StatusKind.ABSENT -> CheckInStatus.Absent
                }
                val start = when (window) {
                    Window.START -> 480
                    Window.MIDDLE -> 600
                    Window.END -> 690
                }
                val time = when (status) {
                    StatusKind.ON_TIME -> window.startMinutes()
                    StatusKind.LATE -> window.startMinutes() + minutes
                    StatusKind.ABSENT -> 0
                }
                onSave(
                    CheckIn(
                        student = Student(index, name.trim()),
                        window = window,
                        minutes = time,
                        status = status.toStatus(minutes)
                    )
                )
                index = ""
                name = ""
                status = StatusKind.ON_TIME
                minutes = 5
                confirmed = false
            },
            enabled = indexValid && nameValid && confirmed
        ) {
            Text("Add check-in")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewManualCheckInForm() {
    ManualCheckInForm(window = Window.MIDDLE, existing = sampleCheckIns, onSave = {})
}

@Composable
fun ProfessorRoute(
    lectureId: String,
    modifier: Modifier = Modifier,
) {
    val viewModel: LectureViewModel = viewModel { LectureViewModel(lectureId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ProfessorScreen(
        state = state,
        onOpen = { viewModel.openWindow(it) },
        onQueryChange = { viewModel.setQuery(it) },
        onOnlyLateChange = { viewModel.setOnlyLate(it) },
        onSave = { viewModel.addCheckIn(it) },
        modifier = modifier
    )
}
/*
 * ZADATAK 8 – tri pokušaja
 *
 * 1. Home, pa povratak iz nedavnih
 *    Predviđanje: onPause, onStop, onStart, onResume (bez onDestroy, bez novog ViewModel created)
 *    Stvarno (Logcat): <upiši šta si vidjela>
 *
 * 2. Rotacija
 *    Predviđanje: onPause, onStop, onDestroy, onCreate, onStart, onResume
 *                 (ViewModel created se NE pojavljuje ponovo)
 *    Stvarno (Logcat): <upiši šta si vidjela>
 *
 * 3. Back do liste, pa Back (izlaz)
 *    Predviđanje: prvi Back: ViewModel cleared: RMAS-5 (aktivnost se ne mijenja);
 *                 drugi Back: onPause, onStop, onDestroy
 *    Stvarno (Logcat): <upiši šta si vidjela>
 *
 * ZADATAK 9 – šta preživi
 *
 * Stanje                        | Gdje živi                    | Home + povratak | Rotacija
 * otvoreni prozor, pretraga     | LectureViewModel             | ostaje          | ostaje
 * Tarikova ručna prijava        | LectureViewModel             | ostaje          | ostaje
 * nacrt forme (upisan index)    | rememberSaveable u formi     | ostaje          | ostaje
 * otvorena kartica              | remember u kartici           | ostaje          | gubi se
 *
 * Objašnjenje: Home samo zaustavlja aktivnost (onStop), ona ostaje u memoriji, pa
 * ostaje sve. Rotacija uništi i ponovo napravi aktivnost, pa se gubi obični remember.
 * ViewModel preživi jer pripada unosu na back stacku, a rememberSaveable se
 * sprema u Bundle i vraća.
 */