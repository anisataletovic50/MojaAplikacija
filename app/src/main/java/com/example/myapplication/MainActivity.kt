package com.example.myapplication


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ba.untz.attendance1.CheckIn
import ba.untz.attendance1.CheckInStatus
import ba.untz.attendance1.Window
import ba.untz.attendance1.initials
import ba.untz.attendance1.sampleCheckIns

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Scaffold(modifier = Modifier.fillMaxSize()) {innerPadding->
                Column(modifier= Modifier.padding(innerPadding)){
                    CheckInList(sampleCheckIns.take(4))
                }
            }
                }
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
fun CheckInCard(checkIn: CheckIn){
    Row(modifier=Modifier.padding(all=8.dp)){
        Image(painter=painterResource(R.drawable.student_avatar),
            contentDescription="Avatar",
        modifier=Modifier.size(40.dp).clip(CircleShape))

        Spacer(modifier=Modifier.width(8.dp))

        Column{
            Row{
            Text(text=checkIn.student.initials())
            Spacer(modifier =Modifier.width(4.dp))
            Text(text=checkIn.student.name)
        }
            Spacer(modifier=Modifier.height(4.dp))
            val status= when(checkIn.status) {
                CheckInStatus.OnTime -> "dosao na vrijeme"
                CheckInStatus.Absent -> "izostao"
                is CheckInStatus.Late -> "Late: ${checkIn.status.minutes}"
            }
            Text(text=status)
        }


    }
    }



@Preview(name="on time",showBackground = true)
@Composable
fun CheckInn(){
    CheckInCard(sampleCheckIns[0])
}


@Preview(name="late",showBackground = true)
@Composable
fun CheckInn1(){
    CheckInCard(sampleCheckIns[1])
}


@Preview(name="absent",showBackground = true)
@Composable
fun CheckInn3(){
    CheckInCard(sampleCheckIns[4])
}



@Composable
fun CheckInList(checkIns:List<CheckIn>){
    Column{
        Text(text="Odsutno: ${checkIns.count{it.status == CheckInStatus.Absent}}")
        checkIns.forEach {
            CheckInCard(it)
        }

    }

}

@Preview(showBackground = true)
@Composable
fun CheckInListPreview() {
    CheckInList(sampleCheckIns.take(4))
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

