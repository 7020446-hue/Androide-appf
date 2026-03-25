package com.bodyproductivity.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val sharedPref = remember { context.getSharedPreferences("body_prefs", Context.MODE_PRIVATE) }
    
    var inactivityTime by remember { mutableLongStateOf(sharedPref.getLong("inactivity_time", 45)) }
    var vibrationEnabled by remember { mutableStateOf(sharedPref.getBoolean("vibration", true)) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Settings", style = MaterialTheme.typography.titleLarge)
        
        Spacer(modifier = Modifier.height(24.dp))

        // Inactivity Threshold Slider
        Text("Inactivity Reminder (Minutes): $inactivityTime")
        Slider(
            value = inactivityTime.toFloat(),
            onValueChange = { 
                inactivityTime = it.toLong() 
                sharedPref.edit().putLong("inactivity_time", inactivityTime).apply()
            },
            valueRange = 15f..120f,
            steps = 7 // 15, 30, 45, 60...
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Vibration Switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Enable Vibration")
            Switch(
                checked = vibrationEnabled,
                onCheckedChange = { 
                    vibrationEnabled = it
                    sharedPref.edit().putBoolean("vibration", vibrationEnabled).apply()
                }
            )
        }
    }
}
