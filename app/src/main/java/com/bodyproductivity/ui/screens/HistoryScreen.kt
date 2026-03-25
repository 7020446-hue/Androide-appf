package com.bodyproductivity.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bodyproductivity.data.entities.ActivityRecord
import com.bodyproductivity.ui.viewmodels.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(viewModel: HistoryViewModel = viewModel()) {
    val recent by viewModel.recentActivity.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Today's Activity", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn {
            items(recent) { record ->
                RecordRow(record)
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun RecordRow(record: ActivityRecord) {
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(record.timestamp))
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(record.type, style = MaterialTheme.typography.bodyMedium)
            Text("${record.metadata} @ $time", style = MaterialTheme.typography.labelSmall)
        }
        Text("+ ${record.xp} XP", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    }
}

import androidx.compose.ui.text.font.FontWeight
