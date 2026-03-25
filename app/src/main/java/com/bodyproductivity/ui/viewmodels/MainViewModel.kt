package com.bodyproductivity.ui.viewmodels

import android.app.Application
import androidx.lifecycle.*
import com.bodyproductivity.data.AppDatabase
import com.bodyproductivity.data.entities.UserStats
import com.bodyproductivity.data.entities.ActivityRecord
import com.bodyproductivity.data.repository.ActivityRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ActivityRepository
    
    val todaySteps: StateFlow<Int>
    val userStats: StateFlow<UserStats?>
    val todayRecords: StateFlow<List<ActivityRecord>>

    init {
        val dao = AppDatabase.getDatabase(application).statsDao()
        repository = ActivityRepository(dao)
        
        todaySteps = repository.getTodaySteps()
            .map { it ?: 0 }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
            
        userStats = repository.getUserStats()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserStats())
            
        todayRecords = AppDatabase.getDatabase(application).statsDao()
            .getTodayRecords(getTodayMidnight())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    private fun getTodayMidnight(): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun completeAction(taskName: String) {
        viewModelScope.launch {
            repository.completeTask(taskName, verified = false)
        }
    }
}
