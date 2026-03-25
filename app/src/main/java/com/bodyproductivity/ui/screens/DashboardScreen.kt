package com.bodyproductivity.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bodyproductivity.R
import com.bodyproductivity.ui.components.ProgressRing
import com.bodyproductivity.ui.components.LevelBadge
import com.bodyproductivity.ui.viewmodels.MainViewModel

@Composable
fun DashboardScreen(viewModel: MainViewModel = viewModel()) {
    val steps by viewModel.todaySteps.collectAsState()
    val stats by viewModel.userStats.collectAsState()
    val isActive by com.bodyproductivity.service.MovementStateManager.isActive.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        LevelBadge(stats?.level ?: 1, stats?.totalXp ?: 0L)
        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            ProgressRing(progress = steps / 10000f, label = "Steps", value = "$steps")
            ProgressRing(progress = (stats?.totalXp?.rem(1000)?.toFloat() ?: 0f) / 1000f, 
                         label = "Today XP", value = "${stats?.totalXp?.rem(1000) ?: 0}", color = MaterialTheme.colorScheme.secondary)
        }
        Spacer(modifier = Modifier.height(32.dp))
        StatusCard(isActive)
        Spacer(modifier = Modifier.height(24.dp))
        ActionTaskCard(stringResource(R.string.stand_up)) { viewModel.completeAction("StandUp") }
        Spacer(modifier = Modifier.height(12.dp))
        ActionTaskCard("Focus Mode Start") { viewModel.completeAction("FocusSession") }
    }
}

@Composable
fun StatusCard(isActive: Boolean) {
    Card(colors = CardDefaults.cardColors(containerColor = if (isActive) Color(0xFF4CAF50) else Color(0xFFF44336), contentColor = Color.White),
         modifier = Modifier.fillMaxWidth().height(100.dp)) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(if (isActive) "ACTIVE" else "INACTIVE", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
fun ActionTaskCard(title: String, onComplete: () -> Unit) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, modifier = Modifier.weight(1f))
            Button(onClick = onComplete) { Text("Start") }
        }
    }
}
