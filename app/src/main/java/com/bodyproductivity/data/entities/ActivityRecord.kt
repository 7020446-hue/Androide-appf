package com.bodyproductivity.data.entities

import androidx.room.*

@Entity(tableName = "activity_records")
data class ActivityRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long, // Midnight of the day
    val timestamp: Long, // Exact time of session completion
    val type: String, // "STEP", "SESSION", "ACTION", "FOCUS"
    val metadata: String = "", // e.g., "Walk 50 steps" or "Neck Stretch"
    val steps: Int = 0,
    val score: Int = 0,
    val xp: Int = 0,
    val verified: Boolean = false // If sensor confirmed the move
)

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1, // Singleton (one user)
    val totalXp: Long = 0,
    val level: Int = 1,
    val currentStreak: Int = 0,
    val lastActiveDay: Long = 0, // Last date goal was met
    val bestStreak: Int = 0
)

@Entity(tableName = "daily_challenges")
data class Challenge(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val title: String,
    val goalValue: Int,
    val currentValue: Int = 0,
    val completed: Boolean = false,
    val xpReward: Int = 50
)
