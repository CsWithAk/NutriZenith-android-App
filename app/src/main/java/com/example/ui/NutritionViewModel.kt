package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.model.*
import com.example.data.repository.NutritionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NutritionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NutritionRepository.getInstance(application)
    private val TAG = "NutritionViewModel"

    // --- Navigation & Flow State ---
    var currentScreen by mutableStateOf("splash")
        private set

    fun navigateTo(screen: String) {
        currentScreen = screen
    }

    // --- Form Fields State ---
    var authEmail by mutableStateOf("")
    var authPassword by mutableStateOf("")
    var authConfirmPassword by mutableStateOf("")
    var authName by mutableStateOf("")
    var authPhone by mutableStateOf("")
    var authError by mutableStateOf("")

    // Forgot Password States
    var resetEmail by mutableStateOf("")
    var resetNewPassword by mutableStateOf("")
    var resetConfirmPassword by mutableStateOf("")
    var resetCodeInput by mutableStateOf("")
    var generatedResetCode by mutableStateOf("")
    var resetStep by mutableStateOf(1) // 1: Enter email, 2: Code verification & New Password
    var resetError by mutableStateOf("")

    // Complete Profile Form Fields State
    var profileGender by mutableStateOf("Male")
    var profileAge by mutableStateOf("25")
    var profileHeight by mutableStateOf("175")
    var profileWeight by mutableStateOf("70")
    var profileTargetWeight by mutableStateOf("70")
    var profileCountry by mutableStateOf("India")
    var profileState by mutableStateOf("")
    var profileCity by mutableStateOf("")
    var profileCuisine by mutableStateOf("Vegetarian")
    var profileBudget by mutableStateOf("Medium")
    var profileActivityLevel by mutableStateOf("Active")
    var profileDailyGoal by mutableStateOf("Healthy Lifestyle")
    var profileSleep by mutableStateOf("8")
    var profileWorkoutFreq by mutableStateOf("3 times/week")
    var profileSmoking by mutableStateOf(false)
    var profileAlcohol by mutableStateOf(false)
    var profileOccupation by mutableStateOf("")
    
    // Checked Map for Medical Conditions & Allergies
    var profileConditions = mutableStateOf(setOf<String>())
    var profileAllergies by mutableStateOf("")
    var profileLikes by mutableStateOf("")
    var profileDislikes by mutableStateOf("")

    // --- Core UI StateFlows ---
    val currentUser: StateFlow<User?> = repository.getCurrentUserFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val todayMeals: StateFlow<List<MealHistory>> = repository.getTodayMealsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayWaterIntake: StateFlow<Int> = repository.getTodayWaterIntakeFlow()
        .map { it ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todayPlan: StateFlow<NutritionPlan?> = repository.getTodayNutritionPlanFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val chatHistory: StateFlow<List<AIConversation>> = repository.getChatHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<Favorite>> = repository.getFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Loading & Interaction Status ---
    private val _isLoadingPlan = MutableStateFlow(false)
    val isLoadingPlan: StateFlow<Boolean> = _isLoadingPlan.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _isImageLoading = MutableStateFlow(false)
    val isImageLoading: StateFlow<Boolean> = _isImageLoading.asStateFlow()

    var imageAnalysisResult by mutableStateOf<String?>(null)
        private set

    var uiNotification by mutableStateOf<String?>(null)
        private set

    init {
        // Run Splash Timer and check session
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000)
            checkUserSession()
        }
    }

    fun dismissNotification() {
        uiNotification = null
    }

    private suspend fun checkUserSession() {
        val user = currentUser.value
        if (user != null) {
            repository.syncCurrentToCloud()
            if (!user.isVerified) {
                navigateTo("email_verification")
            } else if (!user.isCompleted) {
                navigateTo("complete_profile")
            } else {
                navigateTo("dashboard")
                generateOrLoadNutritionPlan()
            }
        } else {
            navigateTo("onboarding")
        }
    }

    // --- Authentication Actions ---
    fun login() {
        if (authEmail.isEmpty() || authPassword.isEmpty()) {
            authError = "Email and Password cannot be empty."
            return
        }
        viewModelScope.launch {
            val success = repository.loginUser(authEmail, authPassword)
            if (success) {
                authError = ""
                val user = repository.getCurrentUser()
                if (user != null) {
                    if (!user.isVerified) {
                        navigateTo("email_verification")
                    } else if (!user.isCompleted) {
                        navigateTo("complete_profile")
                    } else {
                        navigateTo("dashboard")
                        generateOrLoadNutritionPlan()
                    }
                }
            } else {
                authError = "Invalid email or password."
            }
        }
    }

    fun register() {
        if (authEmail.isEmpty() || authPassword.isEmpty()) {
            authError = "Email and Password are required."
            return
        }
        if (authPassword != authConfirmPassword) {
            authError = "Passwords do not match."
            return
        }
        viewModelScope.launch {
            val success = repository.registerUser(authEmail, authPassword)
            if (success) {
                authError = ""
                // Prepopulate form defaults
                val user = repository.getCurrentUser()
                if (user != null) {
                    navigateTo("email_verification")
                }
            } else {
                authError = "Email is already registered."
            }
        }
    }

    fun verifyEmail() {
        viewModelScope.launch {
            val success = repository.verifyEmail()
            if (success) {
                navigateTo("complete_profile")
            }
        }
    }

    fun startForgotPassword() {
        resetEmail = ""
        resetNewPassword = ""
        resetConfirmPassword = ""
        resetCodeInput = ""
        generatedResetCode = ""
        resetStep = 1
        resetError = ""
        navigateTo("forgot_password")
    }

    fun sendResetCode() {
        if (resetEmail.isEmpty()) {
            resetError = "Please enter your email address."
            return
        }
        viewModelScope.launch {
            val exists = repository.checkUserExists(resetEmail)
            if (!exists) {
                resetError = "This email is not registered with NutriZenith."
            } else {
                val code = (100000..999999).random().toString()
                generatedResetCode = code
                resetStep = 2
                resetError = ""
                uiNotification = "Simulated reset code: $code"
            }
        }
    }

    fun submitResetPassword() {
        if (resetCodeInput != generatedResetCode) {
            resetError = "Invalid verification code."
            return
        }
        if (resetNewPassword.isEmpty()) {
            resetError = "New password cannot be empty."
            return
        }
        if (resetNewPassword != resetConfirmPassword) {
            resetError = "Passwords do not match."
            return
        }
        viewModelScope.launch {
            val success = repository.resetPassword(resetEmail, resetNewPassword)
            if (success) {
                uiNotification = "Password reset successfully! Please log in."
                navigateTo("login")
            } else {
                resetError = "Failed to reset password. Please try again."
            }
        }
    }

    fun submitProfile() {
        val ageInt = profileAge.toIntOrNull() ?: 25
        val heightDouble = profileHeight.toDoubleOrNull() ?: 170.0
        val weightDouble = profileWeight.toDoubleOrNull() ?: 70.0
        val targetWeightDouble = profileTargetWeight.toDoubleOrNull() ?: 70.0
        val waterIntakeGoalMl = when (profileActivityLevel) {
            "Sedentary" -> 2000
            "Light" -> 2500
            "Active" -> 3000
            else -> 3500
        }

        val completedUser = User(
            id = repository.getCurrentUserId(),
            email = authEmail.ifEmpty { "user@example.com" },
            passwordHash = authPassword,
            name = authName.ifEmpty { "Fitness Explorer" },
            phone = authPhone,
            gender = profileGender,
            age = ageInt,
            height = heightDouble,
            weight = weightDouble,
            targetWeight = targetWeightDouble,
            country = profileCountry,
            state = profileState,
            city = profileCity,
            preferredCuisine = profileCuisine,
            budget = profileBudget,
            activityLevel = profileActivityLevel,
            dailyGoal = profileDailyGoal,
            waterIntakeGoal = waterIntakeGoalMl,
            sleepHours = profileSleep.toDoubleOrNull() ?: 8.0,
            workoutFrequency = profileWorkoutFreq,
            smoking = profileSmoking,
            alcohol = profileAlcohol,
            occupation = profileOccupation,
            medicalConditions = profileConditions.value.joinToString(", "),
            allergies = profileAllergies,
            foodLikes = profileLikes,
            foodDislikes = profileDislikes,
            isCompleted = true,
            isVerified = true
        )

        viewModelScope.launch {
            val success = repository.completeProfile(completedUser)
            if (success) {
                navigateTo("dashboard")
                generateOrLoadNutritionPlan(forceRefresh = true)
            }
        }
    }

    fun updateUserProfile(updatedUser: User) {
        viewModelScope.launch {
            val success = repository.completeProfile(updatedUser)
            if (success) {
                uiNotification = "Profile updated successfully!"
                generateOrLoadNutritionPlan(forceRefresh = true)
            }
        }
    }

    fun signOut() {
        authEmail = ""
        authPassword = ""
        authConfirmPassword = ""
        authName = ""
        authPhone = ""
        repository.setCurrentUser(-1)
        navigateTo("login")
    }

    fun deleteAccount() {
        viewModelScope.launch {
            val success = repository.deleteUserAccount()
            if (success) {
                signOut()
            }
        }
    }

    // --- Nutrition Plan Engine ---
    fun generateOrLoadNutritionPlan(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _isLoadingPlan.value = true
            try {
                repository.fetchOrGenerateNutritionPlan(forceRefresh)
            } catch (e: Exception) {
                Log.e(TAG, "Failed generating plan", e)
            } finally {
                _isLoadingPlan.value = false
            }
        }
    }

    // --- Water Log Actions ---
    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.logWater(amountMl)
            uiNotification = "Logged $amountMl ml water!"
        }
    }

    fun resetWater() {
        viewModelScope.launch {
            repository.clearWaterLogs()
            uiNotification = "Reset today's water counter."
        }
    }

    // --- Manual Meal Logging Actions ---
    fun logConsumedMeal(type: String, name: String, calories: Int, protein: Double, carbs: Double, fats: Double) {
        viewModelScope.launch {
            repository.logMeal(type, name, calories, protein, carbs, fats)
            uiNotification = "Added meal to food diary!"
        }
    }

    fun removeConsumedMeal(mealId: Int) {
        viewModelScope.launch {
            repository.deleteMeal(mealId)
            uiNotification = "Meal deleted."
        }
    }

    // --- Chat Actions ---
    fun sendMessage(msgText: String) {
        if (msgText.trim().isEmpty()) return
        viewModelScope.launch {
            _isChatLoading.value = true
            try {
                repository.sendMessageToChatbot(msgText)
            } catch (e: Exception) {
                Log.e(TAG, "Chatbot error", e)
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChat()
        }
    }

    // --- Food Image AI Analysis ---
    fun analyzeFoodImage(bitmap: Bitmap, textPrompt: String) {
        viewModelScope.launch {
            _isImageLoading.value = true
            imageAnalysisResult = null
            try {
                val result = repository.analyzeFoodCameraImage(bitmap, textPrompt)
                imageAnalysisResult = result
            } catch (e: Exception) {
                imageAnalysisResult = "Error analyzing food image: ${e.localizedMessage}"
            } finally {
                _isImageLoading.value = false
            }
        }
    }

    fun resetImageAnalysis() {
        imageAnalysisResult = null
    }

    // --- Favorites Toggler ---
    fun toggleFavorite(foodName: String, mealType: String, calories: Int, macros: String, explanation: String) {
        viewModelScope.launch {
            val isFav = repository.isFavoriteFlow(foodName).firstOrNull() ?: false
            if (isFav) {
                val favList = repository.getFavorites().firstOrNull() ?: emptyList()
                val targetFav = favList.find { it.foodName == foodName }
                if (targetFav != null) {
                    repository.removeFavorite(targetFav)
                    uiNotification = "Removed $foodName from favorites"
                }
            } else {
                repository.addFavorite(foodName, mealType, calories, macros, explanation)
                uiNotification = "Added $foodName to favorites"
            }
        }
    }
}
