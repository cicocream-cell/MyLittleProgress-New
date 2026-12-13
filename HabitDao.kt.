
package com.mylittleprogress

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface HabitDao {

    @Query("SELECT * FROM habits ORDER BY id ASC")
    suspend fun getAllHabits(): List<Habit>

    @Query("SELECT * FROM habits WHERE isActive = 1 ORDER BY id ASC")
    suspend fun getActiveHabits(): List<Habit>

    @Insert
    suspend fun insertHabit(habit: Habit): Long

    @Update
    suspend fun updateHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: HabitCompletion)

    @Query(
        "SELECT * FROM habit_completions " +
        "WHERE habitId = :habitId AND date = :date LIMIT 1"
    )
    suspend fun getCompletion(
        habitId: Long,
        date: String
    ): HabitCompletion?

    @Query(
        "SELECT * FROM habit_completions " +
        "WHERE date = :date AND completed = 1"
    )
    suspend fun getCompletionsForDate(
        date: String
    ): List<HabitCompletion>

    @Query(
        "DELETE FROM habit_completions " +
        "WHERE habitId = :habitId AND date = :date"
    )
    suspend fun deleteCompletion(
        habitId: Long,
        date: String
    )

    @Query(
        "SELECT * FROM habit_completions " +
        "WHERE date BETWEEN :startDate AND :endDate " +
        "ORDER BY date ASC"
    )
    suspend fun getCompletionsBetween(
        startDate: String,
        endDate: String
    ): List<HabitCompletion>
}
