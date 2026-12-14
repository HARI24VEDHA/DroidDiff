package com.example.droiddd

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.droiddd.ui.dashboard.DashboardScreen
import com.example.droiddd.ui.dashboard.DashboardViewModel
import com.example.droiddd.ui.theme.DroidDDTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DroidDDTheme {
                val dashboardViewModel: DashboardViewModel = viewModel()
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onStartScan = { v1, v2 ->
                        Toast.makeText(this, "Scan started for V1 (${v1.fileName}) vs V2 (${v2.fileName})", Toast.LENGTH_LONG).show()
                    }
                )
            }
        }
    }
}
