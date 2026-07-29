package com.example.data.database

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun getUserByIdFlow(id: Int): Flow<User?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUser(id: Int)
}

@Dao
interface WaterLogDao {
    @Query("SELECT * FROM water_logs WHERE userId = :userId AND date = :date")
    fun getWaterLogsFlow(userId: Int, date: String): Flow<List<WaterLog>>

    @Query("SELECT SUM(amountMl) FROM water_logs WHERE userId = :userId AND date = :date")
    fun getTotalWaterForDate(userId: Int, date: String): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(waterLog: WaterLog)

    @Query("DELETE FROM water_logs WHERE userId = :userId AND date = :date")
    suspend fun clearWaterLogsForDate(userId: Int, date: String)
}

@Dao
interface MealHistoryDao {
    @Query("SELECT * FROM meal_history WHERE userId = :userId AND date = :date ORDER BY timestamp DESC")
    fun getMealHistoryForDate(userId: Int, date: String): Flow<List<MealHistory>>

    @Query("SELECT * FROM meal_history WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllMealHistory(userId: Int): Flow<List<MealHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealHistory)

    @Delete
    suspend fun deleteMeal(meal: MealHistory)

    @Query("DELETE FROM meal_history WHERE id = :id")
    suspend fun deleteMealById(id: Int)
}

@Dao
interface NutritionPlanDao {
    @Query("SELECT * FROM nutrition_plans WHERE userId = :userId AND date = :date LIMIT 1")
    fun getNutritionPlanForDateFlow(userId: Int, date: String): Flow<NutritionPlan?>

    @Query("SELECT * FROM nutrition_plans WHERE userId = :userId AND date = :date LIMIT 1")
    suspend fun getNutritionPlanForDate(userId: Int, date: String): NutritionPlan?

    @Query("SELECT * FROM nutrition_plans WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllNutritionPlansFlow(userId: Int): Flow<List<NutritionPlan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNutritionPlan(plan: NutritionPlan)
}

@Dao
interface AIConversationDao {
    @Query("SELECT * FROM ai_conversations WHERE userId = :userId ORDER BY timestamp ASC")
    fun getChatHistoryFlow(userId: Int): Flow<List<AIConversation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AIConversation)

    @Query("DELETE FROM ai_conversations WHERE userId = :userId")
    suspend fun clearChatHistory(userId: Int)
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY timestamp DESC")
    fun getFavoritesFlow(userId: Int): Flow<List<Favorite>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: Favorite)

    @Delete
    suspend fun deleteFavorite(favorite: Favorite)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND foodName = :foodName LIMIT 1)")
    fun isFavoriteFlow(userId: Int, foodName: String): Flow<Boolean>
}
