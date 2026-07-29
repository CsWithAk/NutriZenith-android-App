package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_logs")
data class WaterLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val date: String, // YYYY-MM-DD
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "meal_history")
data class MealHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val date: String, // YYYY-MM-DD
    val mealType: String, // Breakfast, Lunch, Dinner, Snack
    val foodName: String,
    val calories: Int,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatsG: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "nutrition_plans")
data class NutritionPlan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val date: String, // YYYY-MM-DD
    val calorieTarget: Int,
    val proteinTargetG: Int,
    val carbsTargetG: Int,
    val fatsTargetG: Int,
    
    // Meal recommendations in JSON format
    val breakfastName: String,
    val breakfastExplanation: String,
    val breakfastCalories: Int,
    
    val lunchName: String,
    val lunchExplanation: String,
    val lunchCalories: Int,
    
    val dinnerName: String,
    val dinnerExplanation: String,
    val dinnerCalories: Int,
    
    val snackName: String,
    val snackExplanation: String,
    val snackCalories: Int,
    
    // Explainable AI Module outputs
    val xaiReasoning: String, // Why this is recommended based on profile
    val xaiBenefits: String, // Medical benefits, heart, PCOS, diabetes, etc.
    val alternatives: String, // Healthy alternatives
    val avoidFoods: String, // Foods to avoid
    val confidenceScore: Int = 95, // Percentage
    val medicalNotes: String = "",
    val lifestyleAdvice: String = "",
    
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_conversations")
data class AIConversation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val message: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val foodName: String,
    val mealType: String,
    val calories: Int,
    val macros: String, // "P: 20g, C: 40g, F: 12g"
    val reason: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
