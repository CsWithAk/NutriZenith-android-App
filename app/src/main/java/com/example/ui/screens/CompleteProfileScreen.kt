package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.NutritionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteProfileScreen(
    viewModel: NutritionViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    
    // Dropdown States
    var cuisineExpanded by remember { mutableStateOf(false) }
    var budgetExpanded by remember { mutableStateOf(false) }
    var activityExpanded by remember { mutableStateOf(false) }
    var goalExpanded by remember { mutableStateOf(false) }

    val cuisines = listOf("Vegetarian", "Vegan", "Jain", "Eggetarian", "Non-Vegetarian")
    val budgets = listOf("Low", "Medium", "High")
    val activities = listOf("Sedentary", "Light", "Active", "Very Active")
    val goals = listOf("Lose Weight", "Gain Weight", "Maintain Weight", "Muscle Gain", "Healthy Lifestyle")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Personalize Your Profile",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Text(
            text = "These data variables are used by our Explainable AI (XAI) engine to customize your calorie macros, meals, and explain exactly why they fit you.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        // CARD 1: Physical Metrics
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Physical Metrics & Demographics",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Name & Phone Input
                OutlinedTextField(
                    value = viewModel.authName,
                    onValueChange = { viewModel.authName = it },
                    label = { Text("Display Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Age
                    OutlinedTextField(
                        value = viewModel.profileAge,
                        onValueChange = { viewModel.profileAge = it },
                        label = { Text("Age (yrs)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    
                    // Gender
                    Column(modifier = Modifier.weight(1.5f)) {
                        Text("Gender", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = viewModel.profileGender == "Male",
                                onClick = { viewModel.profileGender = "Male" }
                            )
                            Text("Male", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            RadioButton(
                                selected = viewModel.profileGender == "Female",
                                onClick = { viewModel.profileGender = "Female" }
                            )
                            Text("Female", fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Height
                    OutlinedTextField(
                        value = viewModel.profileHeight,
                        onValueChange = { viewModel.profileHeight = it },
                        label = { Text("Height (cm)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    
                    // Weight
                    OutlinedTextField(
                        value = viewModel.profileWeight,
                        onValueChange = { viewModel.profileWeight = it },
                        label = { Text("Weight (kg)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    // Target Weight
                    OutlinedTextField(
                        value = viewModel.profileTargetWeight,
                        onValueChange = { viewModel.profileTargetWeight = it },
                        label = { Text("Target (kg)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // City
                    OutlinedTextField(
                        value = viewModel.profileCity,
                        onValueChange = { viewModel.profileCity = it },
                        label = { Text("City") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    // Country
                    OutlinedTextField(
                        value = viewModel.profileCountry,
                        onValueChange = { viewModel.profileCountry = it },
                        label = { Text("Country") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        }

        // CARD 2: Daily Objectives & Diet Preferences
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Dietary Preferences & Goal",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Daily Goal Dropdown
                ExposedDropdownMenuBox(
                    expanded = goalExpanded,
                    onExpandedChange = { goalExpanded = !goalExpanded }
                ) {
                    OutlinedTextField(
                        value = viewModel.profileDailyGoal,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Daily Fitness Goal") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = goalExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = goalExpanded,
                        onDismissRequest = { goalExpanded = false }
                    ) {
                        goals.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    viewModel.profileDailyGoal = item
                                    goalExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Cuisine Preference Dropdown
                ExposedDropdownMenuBox(
                    expanded = cuisineExpanded,
                    onExpandedChange = { cuisineExpanded = !cuisineExpanded }
                ) {
                    OutlinedTextField(
                        value = viewModel.profileCuisine,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Dietary Preference") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cuisineExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = cuisineExpanded,
                        onDismissRequest = { cuisineExpanded = false }
                    ) {
                        cuisines.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    viewModel.profileCuisine = item
                                    cuisineExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Likes & Dislikes
                OutlinedTextField(
                    value = viewModel.profileLikes,
                    onValueChange = { viewModel.profileLikes = it },
                    label = { Text("Food Likes (e.g. Almonds, Spinach)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = viewModel.profileDislikes,
                    onValueChange = { viewModel.profileDislikes = it },
                    label = { Text("Food Dislikes (e.g. Olives, Onion)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        // CARD 3: Medical Conditions & Allergies (CRITICAL FOR XAI)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Medical Profile & Allergies",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Text(
                    text = "Required for medical safety and Explainable AI analysis.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val conditionsList = listOf("Diabetes", "Hypertension", "Kidney Disease", "Heart Disease", "Thyroid", "PCOS", "Pregnancy")
                
                conditionsList.forEach { condition ->
                    val checked = viewModel.profileConditions.value.contains(condition)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val currentSet = viewModel.profileConditions.value.toMutableSet()
                                if (checked) currentSet.remove(condition) else currentSet.add(condition)
                                viewModel.profileConditions.value = currentSet
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                val currentSet = viewModel.profileConditions.value.toMutableSet()
                                if (isChecked == true) currentSet.add(condition) else currentSet.remove(condition)
                                viewModel.profileConditions.value = currentSet
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(condition, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = viewModel.profileAllergies,
                    onValueChange = { viewModel.profileAllergies = it },
                    label = { Text("Allergies (e.g., Peanuts, Dairy, Gluten)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        // CARD 4: Lifestyle, Habits & Budget
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Lifestyle & Habits",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Activity level Dropdown
                ExposedDropdownMenuBox(
                    expanded = activityExpanded,
                    onExpandedChange = { activityExpanded = !activityExpanded }
                ) {
                    OutlinedTextField(
                        value = viewModel.profileActivityLevel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Daily Activity Level") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = activityExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = activityExpanded,
                        onDismissRequest = { activityExpanded = false }
                    ) {
                        activities.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    viewModel.profileActivityLevel = item
                                    activityExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Budget dropdown
                ExposedDropdownMenuBox(
                    expanded = budgetExpanded,
                    onExpandedChange = { budgetExpanded = !budgetExpanded }
                ) {
                    OutlinedTextField(
                        value = viewModel.profileBudget,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Weekly Grocery Budget") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = budgetExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = budgetExpanded,
                        onDismissRequest = { budgetExpanded = false }
                    ) {
                        budgets.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    viewModel.profileBudget = item
                                    budgetExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Sleep Hours
                    OutlinedTextField(
                        value = viewModel.profileSleep,
                        onValueChange = { viewModel.profileSleep = it },
                        label = { Text("Sleep (hrs)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    // Workout rate
                    OutlinedTextField(
                        value = viewModel.profileWorkoutFreq,
                        onValueChange = { viewModel.profileWorkoutFreq = it },
                        label = { Text("Workout Freq") },
                        modifier = Modifier.weight(1.2f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Habits (Smoking / Alcohol)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = viewModel.profileSmoking,
                            onCheckedChange = { viewModel.profileSmoking = it ?: false }
                        )
                        Text("Smoke Habit", fontSize = 13.sp)
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = viewModel.profileAlcohol,
                            onCheckedChange = { viewModel.profileAlcohol = it ?: false }
                        )
                        Text("Consume Alcohol", fontSize = 13.sp)
                    }
                }
            }
        }

        // Submit Profile Button
        Button(
            onClick = { viewModel.submitProfile() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("submit_profile_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Create AI Nutrition Plan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}
