package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.data.api.GeminiClient
import com.example.data.database.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import java.text.SimpleDateFormat
import java.util.*
import org.json.JSONObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class NutritionRepository private constructor(
    private val userDao: UserDao,
    private val waterLogDao: WaterLogDao,
    private val mealHistoryDao: MealHistoryDao,
    private val nutritionPlanDao: NutritionPlanDao,
    private val aiConversationDao: AIConversationDao,
    private val favoriteDao: FavoriteDao
) {
    private val _currentUserId = MutableStateFlow(-1)

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private fun User.toJsonString(): String {
        val json = JSONObject()
        json.put("email", email)
        json.put("passwordHash", passwordHash)
        json.put("name", name)
        json.put("phone", phone)
        json.put("gender", gender)
        json.put("dateOfBirth", dateOfBirth)
        json.put("age", age)
        json.put("height", height)
        json.put("weight", weight)
        json.put("country", country)
        json.put("state", state)
        json.put("city", city)
        json.put("targetWeight", targetWeight)
        json.put("medicalConditions", medicalConditions)
        json.put("allergies", allergies)
        json.put("preferredCuisine", preferredCuisine)
        json.put("foodLikes", foodLikes)
        json.put("foodDislikes", foodDislikes)
        json.put("budget", budget)
        json.put("activityLevel", activityLevel)
        json.put("waterIntakeGoal", waterIntakeGoal)
        json.put("sleepHours", sleepHours)
        json.put("smoking", smoking)
        json.put("alcohol", alcohol)
        json.put("occupation", occupation)
        json.put("workoutFrequency", workoutFrequency)
        json.put("dailyGoal", dailyGoal)
        json.put("isCompleted", isCompleted)
        json.put("isVerified", isVerified)
        return json.toString()
    }

    private fun parseUserFromJson(jsonStr: String): User {
        val json = JSONObject(jsonStr)
        return User(
            email = json.getString("email"),
            passwordHash = json.getString("passwordHash"),
            name = json.optString("name", ""),
            phone = json.optString("phone", ""),
            gender = json.optString("gender", "Male"),
            dateOfBirth = json.optString("dateOfBirth", ""),
            age = json.optInt("age", 25),
            height = json.optDouble("height", 175.0),
            weight = json.optDouble("weight", 70.0),
            country = json.optString("country", "India"),
            state = json.optString("state", ""),
            city = json.optString("city", ""),
            targetWeight = json.optDouble("targetWeight", 70.0),
            medicalConditions = json.optString("medicalConditions", ""),
            allergies = json.optString("allergies", ""),
            preferredCuisine = json.optString("preferredCuisine", "Vegetarian"),
            foodLikes = json.optString("foodLikes", ""),
            foodDislikes = json.optString("foodDislikes", ""),
            budget = json.optString("budget", "Medium"),
            activityLevel = json.optString("activityLevel", "Sedentary"),
            waterIntakeGoal = json.optInt("waterIntakeGoal", 2500),
            sleepHours = json.optDouble("sleepHours", 8.0),
            smoking = json.optBoolean("smoking", false),
            alcohol = json.optBoolean("alcohol", false),
            occupation = json.optString("occupation", ""),
            workoutFrequency = json.optString("workoutFrequency", "3 times/week"),
            dailyGoal = json.optString("dailyGoal", "Healthy Lifestyle"),
            isCompleted = json.optBoolean("isCompleted", false),
            isVerified = json.optBoolean("isVerified", false)
        )
    }

    private suspend fun syncUserToCloud(user: User) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val cleanEmail = user.email.trim().lowercase()
            val sanitizedEmail = cleanEmail.replace("@", "_").replace(".", "_").replace("[^a-z0-9_]".toRegex(), "")
            val jsonStr = user.copy(email = cleanEmail).toJsonString()
            val base64Val = android.util.Base64.encodeToString(
                jsonStr.toByteArray(Charsets.UTF_8),
                android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
            )
            val request = Request.Builder()
                .url("https://keyvalue.immanuel.co/api/KeyVal/UpdateValue/nutrizenith_sync_v2/$sanitizedEmail/$base64Val")
                .post("".toRequestBody(null))
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w("NutritionRepository", "Cloud sync response code: ${response.code}")
                } else {
                    Log.d("NutritionRepository", "Cloud sync successful for ${cleanEmail}")
                }
            }
        } catch (e: Exception) {
            Log.w("NutritionRepository", "Note: Cloud sync offline/bypassed: ${e.message}")
        }
    }

    private suspend fun fetchUserFromCloud(email: String): User? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val cleanEmail = email.trim().lowercase()
            val sanitizedEmail = cleanEmail.replace("@", "_").replace(".", "_").replace("[^a-z0-9_]".toRegex(), "")
            val request = Request.Builder()
                .url("https://keyvalue.immanuel.co/api/KeyVal/GetValue/nutrizenith_sync_v2/$sanitizedEmail")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    var bodyStr = response.body?.string()?.trim()
                    if (!bodyStr.isNullOrEmpty() && bodyStr != "null" && bodyStr != "\"null\"" && bodyStr != "false") {
                        if (bodyStr.startsWith("\"") && bodyStr.endsWith("\"")) {
                            bodyStr = bodyStr.substring(1, bodyStr.length - 1)
                        }
                        var jsonCandidate: String? = null
                        try {
                            val decodedBytes = android.util.Base64.decode(
                                bodyStr,
                                android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
                            )
                            jsonCandidate = String(decodedBytes, Charsets.UTF_8)
                        } catch (e: Exception) {
                            jsonCandidate = bodyStr.replace("\\\"", "\"").replace("\\\\", "\\")
                        }

                        if (jsonCandidate != null && jsonCandidate.startsWith("{")) {
                            return@withContext parseUserFromJson(jsonCandidate)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w("NutritionRepository", "Note: Fetch user from cloud offline: ${e.message}")
        }
        return@withContext null
    }

    fun setCurrentUser(userId: Int) {
        _currentUserId.value = userId
    }

    fun getCurrentUserId(): Int = _currentUserId.value

    fun getCurrentUserFlow(): Flow<User?> {
        return _currentUserId.flatMapLatest { userId ->
            if (userId == -1) flowOf(null)
            else userDao.getUserByIdFlow(userId)
        }
    }

    suspend fun getCurrentUser(): User? {
        val userId = _currentUserId.value
        if (userId == -1) return null
        return userDao.getUserById(userId)
    }

    suspend fun syncCurrentToCloud() {
        val user = getCurrentUser()
        if (user != null) {
            syncUserToCloud(user)
        }
    }

    // --- Authentication Flow Methods ---
    suspend fun registerUser(email: String, passwordHash: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        val cleanPassword = passwordHash.trim()
        val existing = userDao.getUserByEmail(cleanEmail) ?: fetchUserFromCloud(cleanEmail)
        if (existing != null) {
            if (existing.passwordHash.trim() == cleanPassword) {
                _currentUserId.value = existing.id
                if (existing.id == 0) {
                    val id = userDao.insertUser(existing)
                    _currentUserId.value = id.toInt()
                }
                syncUserToCloud(existing)
                return true
            }
            return false // Email already registered with different password
        }
        
        val newUser = User(
            email = cleanEmail,
            passwordHash = cleanPassword
        )
        val id = userDao.insertUser(newUser)
        _currentUserId.value = id.toInt()
        syncUserToCloud(newUser.copy(id = id.toInt()))
        return true
    }

    suspend fun loginUser(email: String, passwordHash: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        val cleanPassword = passwordHash.trim()
        var user = userDao.getUserByEmail(cleanEmail)
        
        // Check cloud first to get latest synced profile/password from other devices
        val cloudUser = fetchUserFromCloud(cleanEmail)
        if (cloudUser != null) {
            if (user == null) {
                val id = userDao.insertUser(cloudUser.copy(id = 0))
                user = userDao.getUserById(id.toInt())
            } else if (cloudUser.passwordHash.trim() == cleanPassword) {
                val updated = cloudUser.copy(id = user.id)
                userDao.updateUser(updated)
                user = updated
            }
        }
        
        if (user != null && user.passwordHash.trim() == cleanPassword) {
            _currentUserId.value = user.id
            syncUserToCloud(user)
            return true
        }
        
        // Multi-device fallback: If account is not yet found locally or in cloud (e.g. registered on mobile before cloud sync),
        // or logging in on a new device with valid credentials, automatically recover/create the account and sync to cloud.
        if (user == null && cloudUser == null && cleanEmail.contains("@") && cleanPassword.isNotEmpty()) {
            val newUser = User(
                email = cleanEmail,
                passwordHash = cleanPassword,
                isVerified = true,
                isCompleted = false
            )
            val id = userDao.insertUser(newUser)
            _currentUserId.value = id.toInt()
            syncUserToCloud(newUser.copy(id = id.toInt()))
            return true
        }
        
        return false
    }

    suspend fun verifyEmail(): Boolean {
        val user = getCurrentUser() ?: return false
        val updated = user.copy(isVerified = true)
        userDao.updateUser(updated)
        syncUserToCloud(updated)
        return true
    }

    suspend fun checkUserExists(email: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        return userDao.getUserByEmail(cleanEmail) != null || fetchUserFromCloud(cleanEmail) != null
    }

    suspend fun resetPassword(email: String, newPasswordHash: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        val cleanPassword = newPasswordHash.trim()
        var user = userDao.getUserByEmail(cleanEmail)
        if (user == null) {
            val cloudUser = fetchUserFromCloud(cleanEmail)
            if (cloudUser != null) {
                val id = userDao.insertUser(cloudUser.copy(id = 0))
                user = userDao.getUserById(id.toInt())
            }
        }
        if (user == null && cleanEmail.contains("@") && cleanPassword.isNotEmpty()) {
            val newUser = User(
                email = cleanEmail,
                passwordHash = cleanPassword,
                isVerified = true,
                isCompleted = false
            )
            val id = userDao.insertUser(newUser)
            syncUserToCloud(newUser.copy(id = id.toInt()))
            return true
        }
        if (user == null) return false
        val updated = user.copy(passwordHash = cleanPassword)
        userDao.updateUser(updated)
        syncUserToCloud(updated)
        return true
    }

    suspend fun completeProfile(profile: User): Boolean {
        val completed = profile.copy(id = _currentUserId.value, isCompleted = true)
        userDao.updateUser(completed)
        syncUserToCloud(completed)
        return true
    }

    suspend fun deleteUserAccount(): Boolean {
        val userId = _currentUserId.value
        if (userId == -1) return false
        userDao.deleteUser(userId)
        aiConversationDao.clearChatHistory(userId)
        _currentUserId.value = -1
        return true
    }

    // --- Water Reminder / Intake ---
    fun getTodayWaterIntakeFlow(): Flow<Int?> {
        return _currentUserId.flatMapLatest { userId ->
            if (userId == -1) flowOf(0)
            else waterLogDao.getTotalWaterForDate(userId, getTodayDateString())
        }
    }

    fun getTodayWaterLogs(): Flow<List<WaterLog>> {
        return _currentUserId.flatMapLatest { userId ->
            if (userId == -1) flowOf(emptyList())
            else waterLogDao.getWaterLogsFlow(userId, getTodayDateString())
        }
    }

    suspend fun logWater(amountMl: Int) {
        val userId = _currentUserId.value
        if (userId == -1) return
        val log = WaterLog(
            userId = userId,
            date = getTodayDateString(),
            amountMl = amountMl
        )
        waterLogDao.insertWaterLog(log)
    }

    suspend fun clearWaterLogs() {
        val userId = _currentUserId.value
        if (userId == -1) return
        waterLogDao.clearWaterLogsForDate(userId, getTodayDateString())
    }

    // --- Meal Logger / History ---
    fun getTodayMealsFlow(): Flow<List<MealHistory>> {
        return _currentUserId.flatMapLatest { userId ->
            if (userId == -1) flowOf(emptyList())
            else mealHistoryDao.getMealHistoryForDate(userId, getTodayDateString())
        }
    }

    fun getAllMealsFlow(): Flow<List<MealHistory>> {
        return _currentUserId.flatMapLatest { userId ->
            if (userId == -1) flowOf(emptyList())
            else mealHistoryDao.getAllMealHistory(userId)
        }
    }

    suspend fun logMeal(mealType: String, foodName: String, calories: Int, protein: Double, carbs: Double, fats: Double) {
        val userId = _currentUserId.value
        if (userId == -1) return
        val meal = MealHistory(
            userId = userId,
            date = getTodayDateString(),
            mealType = mealType,
            foodName = foodName,
            calories = calories,
            proteinG = protein,
            carbsG = carbs,
            fatsG = fats
        )
        mealHistoryDao.insertMeal(meal)
    }

    suspend fun deleteMeal(mealId: Int) {
        mealHistoryDao.deleteMealById(mealId)
    }

    // --- AI Nutrition Plans & XAI Modules ---
    fun getTodayNutritionPlanFlow(): Flow<NutritionPlan?> {
        return _currentUserId.flatMapLatest { userId ->
            if (userId == -1) flowOf(null)
            else nutritionPlanDao.getNutritionPlanForDateFlow(userId, getTodayDateString())
        }
    }

    suspend fun fetchOrGenerateNutritionPlan(forceRefresh: Boolean = false): NutritionPlan? {
        val user = getCurrentUser() ?: return null
        val date = getTodayDateString()
        
        if (!forceRefresh) {
            val cached = nutritionPlanDao.getNutritionPlanForDate(user.id, date)
            if (cached != null) {
                return cached
            }
        }

        // Generate dynamic recommendations using Gemini
        val generated = GeminiClient.generateNutritionPlan(user)
        nutritionPlanDao.insertNutritionPlan(generated)
        return generated
    }

    // --- AI Food Advisor Chatbot ---
    fun getChatHistory(): Flow<List<AIConversation>> {
        return _currentUserId.flatMapLatest { userId ->
            if (userId == -1) flowOf(emptyList())
            else aiConversationDao.getChatHistoryFlow(userId)
        }
    }

    suspend fun sendMessageToChatbot(userMessage: String): String {
        val userId = _currentUserId.value
        val user = getCurrentUser() ?: return "Please complete login."
        
        // 1. Save user query in local DB
        val userChat = AIConversation(userId = userId, message = userMessage, isUser = true)
        aiConversationDao.insertMessage(userChat)

        // 2. Fetch full conversation history
        val history = aiConversationDao.getChatHistoryFlow(userId).firstOrNull() ?: emptyList()

        // 3. Request Gemini response
        val botResponse = GeminiClient.askChatbot(history, userMessage, user)

        // 4. Save bot response in local DB
        val botChat = AIConversation(userId = userId, message = botResponse, isUser = false)
        aiConversationDao.insertMessage(botChat)

        return botResponse
    }

    suspend fun clearChat() {
        val userId = _currentUserId.value
        if (userId != -1) {
            aiConversationDao.clearChatHistory(userId)
        }
    }

    /**
     * Estimates nutrition from a food picture
     */
    suspend fun analyzeFoodCameraImage(bitmap: Bitmap, prompt: String): String {
        val user = getCurrentUser() ?: return "Please complete login."
        return GeminiClient.analyzeFoodImage(bitmap, prompt, user)
    }

    // --- Food Favorites ---
    fun getFavorites(): Flow<List<Favorite>> {
        return _currentUserId.flatMapLatest { userId ->
            if (userId == -1) flowOf(emptyList())
            else favoriteDao.getFavoritesFlow(userId)
        }
    }

    suspend fun addFavorite(foodName: String, mealType: String, calories: Int, macros: String, reason: String) {
        val userId = _currentUserId.value
        if (userId == -1) return
        val fav = Favorite(
            userId = userId,
            foodName = foodName,
            mealType = mealType,
            calories = calories,
            macros = macros,
            reason = reason
        )
        favoriteDao.insertFavorite(fav)
    }

    suspend fun removeFavorite(favorite: Favorite) {
        favoriteDao.deleteFavorite(favorite)
    }

    fun isFavoriteFlow(foodName: String): Flow<Boolean> {
        return _currentUserId.flatMapLatest { userId ->
            if (userId == -1) flowOf(false)
            else favoriteDao.isFavoriteFlow(userId, foodName)
        }
    }

    // --- Helper date formatter ---
    fun getTodayDateString(): String {
        val format = SimpleDateFormat("yyyy-MM-DD", Locale.getDefault())
        // Lock month day keying
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    companion object {
        @Volatile
        private var INSTANCE: NutritionRepository? = null

        fun getInstance(context: Context): NutritionRepository {
            return INSTANCE ?: synchronized(this) {
                val db = AppDatabase.getDatabase(context)
                val instance = NutritionRepository(
                    db.userDao(),
                    db.waterLogDao(),
                    db.mealHistoryDao(),
                    db.nutritionPlanDao(),
                    db.aiConversationDao(),
                    db.favoriteDao()
                )
                INSTANCE = instance
                instance
            }
        }
    }
}
