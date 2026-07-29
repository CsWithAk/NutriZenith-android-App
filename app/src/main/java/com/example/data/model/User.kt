package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val passwordHash: String,
    val name: String = "",
    val phone: String = "",
    val gender: String = "Male",
    val dateOfBirth: String = "",
    val age: Int = 25,
    val height: Double = 175.0, // in cm
    val weight: Double = 70.0,  // in kg
    val country: String = "India",
    val state: String = "",
    val city: String = "",
    val targetWeight: Double = 70.0,
    val medicalConditions: String = "", // Comma-separated: Diabetes, PCOS, Heart Disease, etc.
    val allergies: String = "",
    val preferredCuisine: String = "Vegetarian", // Vegetarian, Vegan, Jain, Eggetarian, Non-Vegetarian
    val foodLikes: String = "",
    val foodDislikes: String = "",
    val budget: String = "Medium", // Low, Medium, High
    val activityLevel: String = "Sedentary", // Sedentary, Light, Active, Very Active
    val waterIntakeGoal: Int = 2500, // in ml
    val sleepHours: Double = 8.0,
    val smoking: Boolean = false,
    val alcohol: Boolean = false,
    val occupation: String = "",
    val workoutFrequency: String = "3 times/week",
    val dailyGoal: String = "Healthy Lifestyle", // Lose Weight, Gain Weight, Maintain, Muscle Gain, Healthy Lifestyle
    val isCompleted: Boolean = false,
    val isVerified: Boolean = false
) {
    val bmi: Double
        get() = if (height > 0) weight / ((height / 100.0) * (height / 100.0)) else 0.0

    val bmiCategory: String
        get() {
            val score = bmi
            return when {
                score < 18.5 -> "Underweight"
                score < 25.0 -> "Normal"
                score < 30.0 -> "Overweight"
                else -> "Obese"
            }
        }
}
