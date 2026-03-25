package com.bodyproductivity.data.dao

import androidx.room.*
import com.bodyproductivity.data.entities.ActivityRecord
import com.bodyproductivity.data.entities.Challenge
import com.bodyproductivity.data.entities.UserStats
import kotlinx.coroutines.flow.Flow

@Dao
interface StatsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: ActivityRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStats(stats: UserStats)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: Challenge)

    // User Data
    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun getUserStatsFlow(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1")
    suspend fun getUserStats(): UserStats?

    // Records
    @Query("SELECT SUM(steps) FROM activity_records WHERE date = :todayDate")
    fun getTodaySteps(todayDate: Long): Flow<Int?>

    @Query("SELECT * FROM activity_records WHERE date = :todayDate ORDER BY timestamp DESC")
    fun getTodayRecords(todayDate: Long): Flow<List<ActivityRecord>>

    @Query("SELECT SUM(xp) FROM activity_records WHERE date = :todayDate")
    fun getTodayXp(todayDate: Long): Flow<Int?>

    // Daily Challenges
    @Query("SELECT * FROM daily_challenges WHERE date = :todayDate")
    fun getTodayChallenges(todayDate: Long): Flow<List<Challenge>>

    @Update
    suspend fun updateChallenge(challenge: Challenge)

    // Analytics (Heatmap and Trends)
    @Query("SELECT strftime('%H', datetime(timestamp / 1000, 'unixepoch')) as hour, SUM(score) as score FROM activity_records GROUP BY hour")
    fun getActivityByHour(): Flow<List<HourScore>>

    @Query("SELECT date, SUM(steps) as steps, SUM(xp) as xp FROM activity_records GROUP BY date ORDER BY date DESC LIMIT 30")
    fun getHistoryTrend(): Flow<List<DailySummary>>
}

data class HourScore(val hour: String, val score: Int)
data class DailySummary(val date: Long, val steps: Int, val xp: Int)
