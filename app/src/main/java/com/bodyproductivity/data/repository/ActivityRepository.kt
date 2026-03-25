package com.bodyproductivity.data.repository

import com.bodyproductivity.data.dao.StatsDao
import com.bodyproductivity.data.entities.ActivityRecord
import com.bodyproductivity.data.entities.UserStats
import kotlinx.coroutines.flow.Flow
import java.util.*

class ActivityRepository(private val statsDao: StatsDao) {

    private fun getTodayMidnight(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    // High level data
    fun getTodaySteps(): Flow<Int?> = statsDao.getTodaySteps(getTodayMidnight())
    fun getTodayXp(date: Long = getTodayMidnight()): Flow<Int?> = statsDao.getTodayXp(date)
    fun getUserStats(): Flow<UserStats?> = statsDao.getUserStatsFlow()

    suspend fun addSteps(count: Int) {
        val xp = (count * 0.1).toInt() // +1 XP per 10 steps
        if (count > 0) {
            statsDao.insertRecord(ActivityRecord(
                date = getTodayMidnight(),
                timestamp = System.currentTimeMillis(),
                type = "STEP",
                steps = count,
                xp = xp,
                score = count / 20
            ))
            updateXpAndLevel(xp)
        }
    }

    suspend fun completeTask(name: String, verified: Boolean = false) {
        val xpReward = if (verified) 50 else 25
        statsDao.insertRecord(ActivityRecord(
            date = getTodayMidnight(),
            timestamp = System.currentTimeMillis(),
            type = "TASK",
            metadata = name,
            xp = xpReward,
            score = 10,
            verified = verified
        ))
        updateXpAndLevel(xpReward)
    }

    private suspend fun updateXpAndLevel(xpEarned: Int) {
        val currentStats = statsDao.getUserStats() ?: UserStats()
        val totalXp = currentStats.totalXp + xpEarned
        val level = (totalXp / 1000).toInt() + 1 // Level every 1000 XP
        
        statsDao.insertStats(currentStats.copy(
            totalXp = totalXp,
            level = level
        ))
    }

    suspend fun startFocusSession() {
        statsDao.insertRecord(ActivityRecord(
            date = getTodayMidnight(),
            timestamp = System.currentTimeMillis(),
            type = "FOCUS_START",
            xp = 5
        ))
    }
}
