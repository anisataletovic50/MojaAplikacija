package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ba.untz.attendance1.CheckInStatus
import ba.untz.attendance1.sampleCheckIns
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Text(text="Student: Anisa Taletovic")
            StudentName("ANISA TALETOVIC")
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


