package com.example.benjamin_co_op_demo_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.benjamin_co_op_demo_2.ui.ParksSearchScreen
import com.example.benjamin_co_op_demo_2.ui.ParksViewModel
import com.example.benjamin_co_op_demo_2.ui.theme.Benjamin_Co_op_Demo_2Theme

// MainActivity hosts our Compose UI. It shows the parks search screen.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Benjamin_Co_op_Demo_2Theme {
                // Create one ViewModel instance for the entire application.
                val vm = remember { ParksViewModel() }

                Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
                    // Show the search screen and pass in the ViewModel.
                    ParksSearchScreen(vm)
                }
            }
        }
    }
}
