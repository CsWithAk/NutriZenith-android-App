package com.example.ui.screens

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.api.GeminiClient
import com.example.data.model.*
import com.example.ui.NutritionViewModel
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    viewModel: NutritionViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Listen to ViewModel Notifications
    LaunchedEffect(viewModel.uiNotification) {
        viewModel.uiNotification?.let { msg ->
            scope.launch {
                snackbarHostState.showSnackbar(msg)
                viewModel.dismissNotification()
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(if (selectedTab == 0) Icons.Filled.LocalDining else Icons.Outlined.LocalDining, "AI Plan") },
                    label = { Text("AI Plan", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_home")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(if (selectedTab == 1) Icons.Filled.SmartToy else Icons.Outlined.SmartToy, "AI Chat") },
                    label = { Text("AI Advisor", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_chat")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(if (selectedTab == 2) Icons.Filled.MenuBook else Icons.Outlined.MenuBook, "Diary") },
                    label = { Text("Food Diary", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_diary")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(if (selectedTab == 3) Icons.Filled.Settings else Icons.Outlined.Settings, "Profile") },
                    label = { Text("Settings", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_settings")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomePlanView(viewModel)
                1 -> AIAdvisorView(viewModel)
                2 -> FoodDiaryView(viewModel)
                3 -> ProfileSettingsView(viewModel)
            }
        }
    }
}

// ==================== TAB 1: AI NUTRITION PLAN VIEW ====================
@Composable
fun HomePlanView(viewModel: NutritionViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val plan by viewModel.todayPlan.collectAsState(null)
    val isLoadingPlan by viewModel.isLoadingPlan.collectAsState()
    val todayMeals by viewModel.todayMeals.collectAsState()
    val todayWater by viewModel.todayWaterIntake.collectAsState()

    val scrollState = rememberScrollState()

    var showMealDialog by remember { mutableStateOf<String?>(null) } // "breakfast", "lunch", "dinner", "snack"

    // Calculate dynamic calories eaten
    val totalCaloriesEaten = todayMeals.sumOf { it.calories }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // App Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Hello, ${user?.name ?: "Fitness User"} 👋",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Goal: ${user?.dailyGoal ?: "Healthy Lifestyle"}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
            // Badge for API Key status
            val isKeyConfigured = GeminiClient.isApiKeyConfigured()
            AssistChip(
                onClick = {},
                label = { Text(if (isKeyConfigured) "Gemini Cloud Online" else "Local AI Mode") },
                leadingIcon = {
                    Icon(
                        imageVector = if (isKeyConfigured) Icons.Default.CloudQueue else Icons.Default.CloudOff,
                        contentDescription = "Status",
                        tint = if (isKeyConfigured) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Stats Dashboard Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // BMI Card
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Speed, "BMI", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Your BMI", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                    Text(
                        text = String.format("%.1f", user?.bmi ?: 0.0),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = user?.bmiCategory ?: "Normal",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Water Tracker Card
            Card(
                modifier = Modifier.weight(1.2f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WaterDrop, "Water", tint = Color(0xFF2196F3), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Water Intake", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        IconButton(onClick = { viewModel.resetWater() }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Refresh, "Reset", tint = Color.Gray, modifier = Modifier.size(14.dp))
                        }
                    }
                    
                    Text(
                        text = "$todayWater / ${user?.waterIntakeGoal ?: 2500} ml",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.addWater(250) },
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.height(26.dp).weight(1f),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
                        ) {
                            Text("+250ml", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.addWater(500) },
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.height(26.dp).weight(1f),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
                        ) {
                            Text("+500ml", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI Daily Nutrition Goals
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, "AI", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Today's AI Targets",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    
                    IconButton(
                        onClick = { viewModel.generateOrLoadNutritionPlan(forceRefresh = true) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Loop, "Refresh", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                if (isLoadingPlan) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else if (plan == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No Nutrition Plan Generated Today", fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.generateOrLoadNutritionPlan() }) {
                            Text("Generate AI Plan Now")
                        }
                    }
                } else {
                    val actualPlan = plan!!
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Target Calories", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                            Text("${actualPlan.calorieTarget} kcal", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        
                        Divider(
                            modifier = Modifier
                                .height(40.dp)
                                .width(1.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        )

                        Column {
                            Text("Eaten Today", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                            Text("$totalCaloriesEaten kcal", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (totalCaloriesEaten > actualPlan.calorieTarget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary)
                        }

                        Divider(
                            modifier = Modifier
                                .height(40.dp)
                                .width(1.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        )

                        Column {
                            Text("Confidence Score", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                            Text("${actualPlan.confidenceScore}%", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    // Macronutrients breakdown progress linear bar
                    Text(
                        text = "Macros Target: P:${actualPlan.proteinTargetG}g | C:${actualPlan.carbsTargetG}g | F:${actualPlan.fatsTargetG}g",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI Personalized Meal Schedule Cards
        if (plan != null) {
            val actualPlan = plan!!

            val locationText = listOfNotNull(
                user?.city?.takeIf { it.isNotBlank() },
                user?.state?.takeIf { it.isNotBlank() },
                user?.country?.takeIf { it.isNotBlank() }
            ).joinToString(", ").ifEmpty { "Your Region" }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = "Location",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Location Sourcing Active: $locationText",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Text(
                text = "Personalized Meal Schedule",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            MealScheduleCard(
                title = "Breakfast",
                foodName = actualPlan.breakfastName,
                calories = actualPlan.breakfastCalories,
                explanation = actualPlan.breakfastExplanation,
                onClickDetails = { showMealDialog = "breakfast" }
            )

            MealScheduleCard(
                title = "Lunch",
                foodName = actualPlan.lunchName,
                calories = actualPlan.lunchCalories,
                explanation = actualPlan.lunchExplanation,
                onClickDetails = { showMealDialog = "lunch" }
            )

            MealScheduleCard(
                title = "Dinner",
                foodName = actualPlan.dinnerName,
                calories = actualPlan.dinnerCalories,
                explanation = actualPlan.dinnerExplanation,
                onClickDetails = { showMealDialog = "dinner" }
            )

            MealScheduleCard(
                title = "Snack",
                foodName = actualPlan.snackName,
                calories = actualPlan.snackCalories,
                explanation = actualPlan.snackExplanation,
                onClickDetails = { showMealDialog = "snack" }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Explainable AI Module Section (XAI Details)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.HelpOutline, "XAI Reasoning", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Explainable AI (XAI) Insight",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Why is this recommended?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = actualPlan.xaiReasoning,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Text(
                        text = "Medical & Health Benefits:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = actualPlan.xaiBenefits,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Text(
                        text = "Alternatives:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = actualPlan.alternatives,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Text(
                        text = "Foods To Avoid:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = actualPlan.avoidFoods,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (actualPlan.medicalNotes.isNotEmpty()) {
                        Text(
                            text = "Medical Notes:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = actualPlan.medicalNotes,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    if (actualPlan.lifestyleAdvice.isNotEmpty()) {
                        Text(
                            text = "Lifestyle Advice:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = actualPlan.lifestyleAdvice,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }

    // MEAL EXPLORER / DETAILS DIALOG
    if (showMealDialog != null) {
        val type = showMealDialog!!
        val actualPlan = plan!!
        val mealName = when (type) {
            "breakfast" -> actualPlan.breakfastName
            "lunch" -> actualPlan.lunchName
            "dinner" -> actualPlan.dinnerName
            else -> actualPlan.snackName
        }
        val mealCals = when (type) {
            "breakfast" -> actualPlan.breakfastCalories
            "lunch" -> actualPlan.lunchCalories
            "dinner" -> actualPlan.dinnerCalories
            else -> actualPlan.snackCalories
        }
        val mealExp = when (type) {
            "breakfast" -> actualPlan.breakfastExplanation
            "lunch" -> actualPlan.lunchExplanation
            "dinner" -> actualPlan.dinnerExplanation
            else -> actualPlan.snackExplanation
        }

        AlertDialog(
            onDismissRequest = { showMealDialog = null },
            title = { Text(type.replaceFirstChar { it.uppercase() } + " Details", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(text = mealName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Estimated Calories: $mealCals kcal", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "AI Scientific Explanation:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(text = mealExp, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        // Fast log eaten meal shortcut
                        viewModel.logConsumedMeal(
                            type = type.replaceFirstChar { it.uppercase() },
                            name = mealName,
                            calories = mealCals,
                            protein = (mealCals * 0.18 / 4).coerceAtLeast(10.0),
                            carbs = (mealCals * 0.5 / 4).coerceAtLeast(30.0),
                            fats = (mealCals * 0.25 / 9).coerceAtLeast(5.0)
                        )
                        showMealDialog = null
                    }
                ) {
                    Text("Add to Eaten Diary")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMealDialog = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun MealScheduleCard(
    title: String,
    foodName: String,
    calories: Int,
    explanation: String,
    onClickDetails: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClickDetails() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = foodName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = explanation,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$calories",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("kcal", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

// ==================== TAB 2: AI NUTRITION CHATBOT & PHOTO SCANNER ====================
@Composable
fun AIAdvisorView(viewModel: NutritionViewModel) {
    val chatHistory by viewModel.chatHistory.collectAsState(emptyList())
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    val isImageLoading by viewModel.isImageLoading.collectAsState()
    val imageResult = viewModel.imageAnalysisResult

    var activeSubMode by remember { mutableStateOf(0) } // 0 = Chatbot, 1 = Food Image Scanner

    val listState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    var chatInputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Mode Selector Headers
        TabRow(
            selectedTabIndex = activeSubMode,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = activeSubMode == 0,
                onClick = { activeSubMode = 0 },
                text = { Text("Food Chatbot", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeSubMode == 1,
                onClick = { activeSubMode = 1 },
                text = { Text("Plate Scanner", fontWeight = FontWeight.Bold) }
            )
        }

        if (activeSubMode == 0) {
            // FOOD CHATBOT SUB-MODE
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (chatHistory.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartToy,
                            contentDescription = "Robot",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "NutriZenith Personal Dietitian Chatbot",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            "Ask any questions regarding ingredients, macros, recipe recommendations, dietary restrictions or allergy friendly replacements. I have complete memory of your physical BMI profile!",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )
                        
                        // Suggest quick actions
                        QuickActionChip("What are rich protein foods for my goal?") { chatInputText = it }
                        QuickActionChip("Can you draft a fast recipe for Oats?") { chatInputText = it }
                        QuickActionChip("Substitute suggestion for peanuts?") { chatInputText = it }
                    }
                } else {
                    // Chat messages list
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(chatHistory) { chat ->
                            ChatBubble(chat)
                        }
                        if (isChatLoading) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                }
                            }
                        }
                    }
                }
            }

            // Chat input bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = chatInputText,
                        onValueChange = { chatInputText = it },
                        placeholder = { Text("Ask anything regarding nutrition...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input"),
                        maxLines = 3,
                        shape = RoundedCornerShape(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (chatInputText.trim().isNotEmpty()) {
                                viewModel.sendMessage(chatInputText)
                                chatInputText = ""
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_send_button")
                    ) {
                        Icon(Icons.Default.Send, "Send", tint = Color.White)
                    }
                }
            }
        } else {
            // MULTIMODAL CAMERA PLATE SCANNER SUB-MODE
            val context = LocalContext.current
            val plateScrollState = rememberScrollState()
            var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }

            val galleryLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri ->
                if (uri != null) {
                    try {
                        val bitmap = if (Build.VERSION.SDK_INT < 28) {
                            @Suppress("DEPRECATION")
                            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                        } else {
                            val source = ImageDecoder.createSource(context.contentResolver, uri)
                            ImageDecoder.decodeBitmap(source)
                        }
                        selectedBitmap = bitmap
                        if (bitmap != null) {
                            viewModel.analyzeFoodImage(
                                bitmap,
                                "Analyze this food plate photo for nutritional content, macronutrients, estimated calories, and health recommendations."
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("DashboardScreen", "Error loading selected image", e)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(plateScrollState)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "AI Food Plate Photo Scanner",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Upload or capture a food photograph, then call our Gemini Vision AI engine to estimate macronutrients, calories, and healthy meal replacements!",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                // Photo Selection Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (selectedBitmap != null) {
                            Image(
                                bitmap = selectedBitmap!!.asImageBitmap(),
                                contentDescription = "Selected Plate Photo",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = "Upload Plate",
                                        modifier = Modifier.size(36.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "No photo selected",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        Button(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("upload_plate_button")
                        ) {
                            Icon(Icons.Default.UploadFile, "Upload Photo")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Select Food Photo from Gallery", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                val bitmap = selectedBitmap ?: BitmapFactory.decodeResource(context.resources, R.drawable.img_app_icon)
                                if (bitmap != null) {
                                    viewModel.analyzeFoodImage(
                                        bitmap,
                                        "Analyze this food plate photo for nutritional content, macronutrients, estimated calories, and health recommendations."
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("scan_plate_button")
                        ) {
                            Icon(Icons.Default.PhotoCamera, "Scan Plate")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyze Plate via Vision AI", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isImageLoading) {
                    CircularProgressIndicator()
                    Text("Vision AI analyzing plate parameters...", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
                } else if (imageResult != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Vision AI Scan Results:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                IconButton(onClick = { viewModel.resetImageAnalysis() }) {
                                    Icon(Icons.Default.Clear, "Clear")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = imageResult, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

@Composable
fun QuickActionChip(title: String, onClick: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick(title) },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun ChatBubble(chat: AIConversation) {
    val alignment = if (chat.isUser) Alignment.End else Alignment.Start
    val color = if (chat.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (chat.isUser) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    val shape = if (chat.isUser) RoundedCornerShape(16.dp, 1.dp, 16.dp, 16.dp) else RoundedCornerShape(1.dp, 16.dp, 16.dp, 16.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Card(
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = color),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = chat.message,
                    fontSize = 13.sp,
                    color = textColor
                )
            }
        }
        Text(
            text = if (chat.isUser) "You" else "NutriZenith Advisor",
            fontSize = 10.sp,
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}

// ==================== TAB 3: FOOD DIARY LOGGER ====================
@Composable
fun FoodDiaryView(viewModel: NutritionViewModel) {
    val plan by viewModel.todayPlan.collectAsState(null)
    val mealsEaten by viewModel.todayMeals.collectAsState(emptyList())

    val totalCalsEaten = mealsEaten.sumOf { it.calories }
    val targetCals = plan?.calorieTarget ?: 2000

    // Form inputs to log consumed food manually
    var mealType by remember { mutableStateOf("Breakfast") }
    var foodName by remember { mutableStateOf("") }
    var caloriesText by remember { mutableStateOf("") }
    var proteinText by remember { mutableStateOf("") }
    var carbsText by remember { mutableStateOf("") }
    var fatsText by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "Your Food Diary Tracker",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Manually record what you eat to keep macro targets in balance.",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Progress linear indicator card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily Calorie Progress", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("$totalCalsEaten / $targetCals kcal", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                val fraction = if (targetCals > 0) (totalCalsEaten.toFloat() / targetCals.toFloat()).coerceIn(0f, 1f) else 0f
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = if (totalCalsEaten > targetCals) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    trackColor = Color.LightGray.copy(alpha = 0.3f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 2: Manual Log Meal Form
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Log Consumed Food", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))

                // Meal type selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Breakfast", "Lunch", "Dinner", "Snack").forEach { type ->
                        FilterChip(
                            selected = mealType == type,
                            onClick = { mealType = type },
                            label = { Text(type, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = foodName,
                    onValueChange = { foodName = it },
                    label = { Text("Food Name") },
                    placeholder = { Text("e.g. Boiled Oatmeal") },
                    modifier = Modifier.fillMaxWidth().testTag("food_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = it },
                        label = { Text("Calories") },
                        modifier = Modifier.weight(1f).testTag("food_calories_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it },
                        label = { Text("Protein (g)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it },
                        label = { Text("Carbs (g)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = fatsText,
                        onValueChange = { fatsText = it },
                        label = { Text("Fats (g)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val cals = caloriesText.toIntOrNull() ?: 0
                        val proteinVal = proteinText.toDoubleOrNull() ?: 0.0
                        val carbsVal = carbsText.toDoubleOrNull() ?: 0.0
                        val fatsVal = fatsText.toDoubleOrNull() ?: 0.0

                        if (foodName.trim().isNotEmpty() && cals > 0) {
                            viewModel.logConsumedMeal(mealType, foodName, cals, proteinVal, carbsVal, fatsVal)
                            // Reset inputs
                            foodName = ""
                            caloriesText = ""
                            proteinText = ""
                            carbsText = ""
                            fatsText = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("submit_food_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Add Food Entry", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Consumed Meals List
        Text("Today's Diary Entries", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        if (mealsEaten.isEmpty()) {
            Text(
                "No foods eaten logged yet.",
                fontSize = 13.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            mealsEaten.forEach { meal ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = meal.mealType,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = meal.foodName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "P: ${meal.proteinG}g | C: ${meal.carbsG}g | F: ${meal.fatsG}g",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Text(
                            text = "${meal.calories} kcal",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(onClick = { viewModel.removeConsumedMeal(meal.id) }) {
                            Icon(Icons.Default.Delete, "Delete", tint = Color.Red, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}

// ==================== TAB 4: SETTINGS & PDF REPORTS ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsView(viewModel: NutritionViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val plan by viewModel.todayPlan.collectAsState(null)
    val mealsEaten by viewModel.todayMeals.collectAsState(emptyList())

    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var isEditingProfile by remember { mutableStateOf(false) }
    var showPDFReportDialog by remember { mutableStateOf(false) }
    var pdfSavedPath by remember { mutableStateOf<String?>(null) }

    val u = user

    // States for Editing
    var editName by remember(u) { mutableStateOf(u?.name ?: "") }
    var editPhone by remember(u) { mutableStateOf(u?.phone ?: "") }
    var editAge by remember(u) { mutableStateOf(u?.age?.toString() ?: "25") }
    var editGender by remember(u) { mutableStateOf(u?.gender ?: "Male") }
    var editHeight by remember(u) { mutableStateOf(u?.height?.toString() ?: "170") }
    var editWeight by remember(u) { mutableStateOf(u?.weight?.toString() ?: "70") }
    var editTargetWeight by remember(u) { mutableStateOf(u?.targetWeight?.toString() ?: "70") }
    var editCountry by remember(u) { mutableStateOf(u?.country ?: "India") }
    var editState by remember(u) { mutableStateOf(u?.state ?: "") }
    var editCity by remember(u) { mutableStateOf(u?.city ?: "") }
    var editCuisine by remember(u) { mutableStateOf(u?.preferredCuisine ?: "Vegetarian") }
    var editBudget by remember(u) { mutableStateOf(u?.budget ?: "Medium") }
    var editActivityLevel by remember(u) { mutableStateOf(u?.activityLevel ?: "Active") }
    var editDailyGoal by remember(u) { mutableStateOf(u?.dailyGoal ?: "Healthy Lifestyle") }
    var editSleepHours by remember(u) { mutableStateOf(u?.sleepHours?.toString() ?: "8") }
    var editWorkoutFrequency by remember(u) { mutableStateOf(u?.workoutFrequency ?: "3 times/week") }
    var editSmoking by remember(u) { mutableStateOf(u?.smoking ?: false) }
    var editAlcohol by remember(u) { mutableStateOf(u?.alcohol ?: false) }
    var editOccupation by remember(u) { mutableStateOf(u?.occupation ?: "") }
    var editMedicalConditions by remember(u) { mutableStateOf(u?.medicalConditions ?: "") }
    var editAllergies by remember(u) { mutableStateOf(u?.allergies ?: "") }
    var editLikes by remember(u) { mutableStateOf(u?.foodLikes ?: "") }
    var editDislikes by remember(u) { mutableStateOf(u?.foodDislikes ?: "") }

    if (isEditingProfile && u != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { isEditingProfile = false }) {
                    Icon(Icons.Default.ArrowBack, "Back")
                }
                Text(
                    text = "Edit Detailed Profile",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "Update your physical metrics, preferences, and goals used by the Gemini AI engine to personalize and explain your diet.",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(start = 4.dp, bottom = 16.dp)
            )

            // Physical Metrics Section
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Physical Metrics & Personal Info", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Display Name") },
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_name"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editAge,
                            onValueChange = { editAge = it },
                            label = { Text("Age (yrs)") },
                            modifier = Modifier.weight(1.1f),
                            singleLine = true
                        )
                        Column(modifier = Modifier.weight(1.5f)) {
                            Text("Gender", fontSize = 11.sp, color = Color.Gray)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = editGender == "Male", onClick = { editGender = "Male" })
                                Text("Male", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                RadioButton(selected = editGender == "Female", onClick = { editGender = "Female" })
                                Text("Female", fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editHeight,
                            onValueChange = { editHeight = it },
                            label = { Text("Height (cm)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = editWeight,
                            onValueChange = { editWeight = it },
                            label = { Text("Weight (kg)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = editTargetWeight,
                            onValueChange = { editTargetWeight = it },
                            label = { Text("Target (kg)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }
            }

            // Location
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Location", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editCity,
                        onValueChange = { editCity = it },
                        label = { Text("City") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editState,
                            onValueChange = { editState = it },
                            label = { Text("State") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = editCountry,
                            onValueChange = { editCountry = it },
                            label = { Text("Country") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }
            }

            // Dietary and Goals Selection
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Dietary Preferences & Goals", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text("Daily Goal:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val goalOptions = listOf("Lose Weight", "Gain Weight", "Maintain Weight", "Muscle Gain", "Healthy Lifestyle")
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        goalOptions.forEach { goal ->
                            FilterChip(
                                selected = editDailyGoal == goal,
                                onClick = { editDailyGoal = goal },
                                label = { Text(goal, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Preferred Cuisine:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val cuisineOptions = listOf("Vegetarian", "Vegan", "Jain", "Eggetarian", "Non-Vegetarian")
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        cuisineOptions.forEach { cuisine ->
                            FilterChip(
                                selected = editCuisine == cuisine,
                                onClick = { editCuisine = cuisine },
                                label = { Text(cuisine, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Activity Level:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val activityOptions = listOf("Sedentary", "Light", "Active", "Very Active")
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activityOptions.forEach { activity ->
                            FilterChip(
                                selected = editActivityLevel == activity,
                                onClick = { editActivityLevel = activity },
                                label = { Text(activity, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Budget Level:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val budgetOptions = listOf("Low", "Medium", "High")
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        budgetOptions.forEach { budget ->
                            FilterChip(
                                selected = editBudget == budget,
                                onClick = { editBudget = budget },
                                label = { Text(budget, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            // Habits and Lifestyle Details
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Lifestyle & Habits", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editSleepHours,
                            onValueChange = { editSleepHours = it },
                            label = { Text("Sleep (hrs/day)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = editWorkoutFrequency,
                            onValueChange = { editWorkoutFrequency = it },
                            label = { Text("Workout Freq") },
                            modifier = Modifier.weight(1.2f),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editOccupation,
                        onValueChange = { editOccupation = it },
                        label = { Text("Occupation") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = editSmoking, onCheckedChange = { editSmoking = it })
                        Text("Smoker", fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Checkbox(checked = editAlcohol, onCheckedChange = { editAlcohol = it })
                        Text("Alcohol Consumption", fontSize = 13.sp)
                    }
                }
            }

            // Health, Allergies, Preferences Section
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Health, Allergies & Preferences", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = editMedicalConditions,
                        onValueChange = { editMedicalConditions = it },
                        label = { Text("Medical Conditions") },
                        placeholder = { Text("e.g. Diabetes, None") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editAllergies,
                        onValueChange = { editAllergies = it },
                        label = { Text("Allergies") },
                        placeholder = { Text("e.g. Peanuts, Dairy") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editLikes,
                        onValueChange = { editLikes = it },
                        label = { Text("Food Likes") },
                        placeholder = { Text("e.g. Oats, Chicken") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editDislikes,
                        onValueChange = { editDislikes = it },
                        label = { Text("Food Dislikes") },
                        placeholder = { Text("e.g. Soda, Onions") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { isEditingProfile = false },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val ageVal = editAge.toIntOrNull() ?: u.age
                        val hVal = editHeight.toDoubleOrNull() ?: u.height
                        val wVal = editWeight.toDoubleOrNull() ?: u.weight
                        val tVal = editTargetWeight.toDoubleOrNull() ?: u.targetWeight
                        val waterIntakeGoalMl = when (editActivityLevel) {
                            "Sedentary" -> 2000
                            "Light" -> 2500
                            "Active" -> 3000
                            else -> 3500
                        }

                        val updated = u.copy(
                            name = editName,
                            phone = editPhone,
                            age = ageVal,
                            gender = editGender,
                            height = hVal,
                            weight = wVal,
                            targetWeight = tVal,
                            country = editCountry,
                            state = editState,
                            city = editCity,
                            preferredCuisine = editCuisine,
                            budget = editBudget,
                            activityLevel = editActivityLevel,
                            dailyGoal = editDailyGoal,
                            sleepHours = editSleepHours.toDoubleOrNull() ?: u.sleepHours,
                            workoutFrequency = editWorkoutFrequency,
                            smoking = editSmoking,
                            alcohol = editAlcohol,
                            occupation = editOccupation,
                            medicalConditions = editMedicalConditions,
                            allergies = editAllergies,
                            foodLikes = editLikes,
                            foodDislikes = editDislikes,
                            waterIntakeGoal = waterIntakeGoalMl
                        )
                        viewModel.updateUserProfile(updated)
                        isEditingProfile = false
                    },
                    modifier = Modifier.weight(1.5f).height(48.dp).testTag("save_profile_button")
                ) {
                    Text("Save Updates", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // User Profile Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Circle avatar
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Avatar",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = user?.name ?: "Personalized User",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = user?.email ?: "user@example.com",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Age", fontSize = 11.sp, color = Color.Gray)
                            Text("${user?.age ?: 25} yrs", fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Height", fontSize = 11.sp, color = Color.Gray)
                            Text("${user?.height ?: 170.0} cm", fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Weight", fontSize = 11.sp, color = Color.Gray)
                            Text("${user?.weight ?: 70.0} kg", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { isEditingProfile = true },
                        modifier = Modifier.fillMaxWidth().height(42.dp).testTag("edit_detailed_profile_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Edit, "Edit", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Detailed Profile", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Nutrition Reports", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        // PDF Generation Trigger
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showPDFReportDialog = true },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "PDF",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Generate Doctor-Friendly PDF Report", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Detailed daily summary with BMI, calories, active meal plans, and XAI scientific explanations.", fontSize = 12.sp, color = Color.Gray)
                }
                Icon(Icons.Default.ArrowRight, "Arrow")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("General Settings", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        // Clear Chat Settings
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.clearChat() }
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.DeleteOutline, "Delete", tint = Color.Gray)
                Spacer(modifier = Modifier.width(12.dp))
                Text("Clear Chatbot Conversations", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }

        // Sign Out Settings
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.signOut() }
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.ExitToApp, "Sign Out", tint = Color.Gray)
                Spacer(modifier = Modifier.width(12.dp))
                Text("Sign Out", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }

        // Delete Account
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.deleteAccount() }
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Cancel, "Delete Account", tint = Color.Red)
                Spacer(modifier = Modifier.width(12.dp))
                Text("Delete Account Records", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Red)
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
    }

    // DOCTOR FRIENDLY REPORT DIALOG
    if (showPDFReportDialog) {
        AlertDialog(
            onDismissRequest = { showPDFReportDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, "Check", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Doctor-Friendly Report", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text("NUTRI ZENITH CLINICAL NUTRITION SUMMARY", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    val formattedDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
                    Text("Date Compiled: $formattedDate", fontSize = 12.sp, color = Color.Gray)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Patient metrics:", fontWeight = FontWeight.Bold)
                    Text("• Name: ${user?.name ?: "Personalized User"}")
                    Text("• Demographics: ${user?.age} yrs, Gender: ${user?.gender}")
                    Text("• BMI Parameters: ${String.format("%.1f", user?.bmi)} (${user?.bmiCategory})")
                    Text("• Active Medical Status: ${user?.medicalConditions?.ifEmpty { "Nil declared" }}")
                    Text("• Known Allergies: ${user?.allergies?.ifEmpty { "Nil declared" }}")

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Active Nutrition Plan details:", fontWeight = FontWeight.Bold)
                    Text("• Prescribed Daily Energy Limit: ${plan?.calorieTarget ?: 2000} kcal")
                    Text("• Macro breakdown: Proteins ${plan?.proteinTargetG}g, Carbs ${plan?.carbsTargetG}g, Fats ${plan?.fatsTargetG}g")
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("XAI Clinical Rationale:", fontWeight = FontWeight.Bold)
                    Text(plan?.xaiReasoning ?: "Compiled from patient profile constraints.", fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("XAI Health Benefits Summary:", fontWeight = FontWeight.Bold)
                    Text(plan?.xaiBenefits ?: "Tailored meal planning supports cardiovascular repair and metabolic protection.", fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(12.dp))
                    if (pdfSavedPath != null) {
                        Text(
                            "PDF Report saved successfully to:\n$pdfSavedPath",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    } else {
                        Text(
                            "Click 'Download PDF' to save your clinical report into your device's Documents directory.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val path = generateAndSavePdfReport(context, user, plan, mealsEaten)
                    if (path != null) {
                        pdfSavedPath = path
                        Toast.makeText(context, "Report saved to $path", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Failed to download PDF report", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("Download PDF")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pdfSavedPath = null
                    showPDFReportDialog = false
                }) {
                    Text(if (pdfSavedPath != null) "Close" else "Cancel")
                }
            }
        )
    }
}

fun generateAndSavePdfReport(
    context: android.content.Context,
    user: com.example.data.model.User?,
    plan: com.example.data.model.NutritionPlan?,
    meals: List<com.example.data.model.MealHistory>
): String? {
    val pdfDocument = android.graphics.pdf.PdfDocument()
    val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = pdfDocument.startPage(pageInfo)
    val canvas: android.graphics.Canvas = page.canvas

    val paint = android.graphics.Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.BLACK
        textSize = 11f
    }
    val titlePaint = android.graphics.Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.rgb(18, 100, 60)
        textSize = 18f
        isFakeBoldText = true
    }
    val headerPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.rgb(30, 30, 30)
        textSize = 13f
        isFakeBoldText = true
    }
    val linePaint = android.graphics.Paint().apply {
        color = android.graphics.Color.LTGRAY
        strokeWidth = 1f
    }

    var y = 50f
    val x = 40f
    val maxX = 555f
    val formattedDate = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())

    canvas.drawText("NUTRIZENITH CLINICAL NUTRITION SUMMARY", x, y, titlePaint)
    y += 24f

    paint.textSize = 10f
    paint.color = android.graphics.Color.GRAY
    canvas.drawText("Date Compiled: $formattedDate", x, y, paint)
    y += 15f
    canvas.drawLine(x, y, maxX, y, linePaint)
    y += 20f

    paint.textSize = 11f
    paint.color = android.graphics.Color.BLACK

    fun drawSectionHeader(title: String) {
        canvas.drawText(title, x, y, headerPaint)
        y += 18f
    }

    fun drawWrappedText(text: String, indent: Float = 0f) {
        val maxLineWidth = maxX - (x + indent)
        val words = text.split(" ")
        var currentLine = ""
        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(testLine) <= maxLineWidth) {
                currentLine = testLine
            } else {
                canvas.drawText(currentLine, x + indent, y, paint)
                y += 15f
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) {
            canvas.drawText(currentLine, x + indent, y, paint)
            y += 15f
        }
    }

    // 1. Patient Profile
    drawSectionHeader("1. Patient Demographic & Medical Profile")
    drawWrappedText("• Name: ${user?.name ?: "Personalized User"}")
    drawWrappedText("• Demographics: ${user?.age ?: "--"} yrs | Gender: ${user?.gender ?: "--"}")
    drawWrappedText("• Height/Weight: ${user?.height ?: "--"} cm / ${user?.weight ?: "--"} kg (Target: ${user?.targetWeight ?: "--"} kg)")
    drawWrappedText("• BMI Parameters: ${if (user != null) String.format("%.1f", user.bmi) else "--"} (${user?.bmiCategory ?: "Normal"})")
    drawWrappedText("• Active Medical Status: ${user?.medicalConditions?.ifEmpty { "Nil declared" } ?: "Nil declared"}")
    drawWrappedText("• Known Allergies: ${user?.allergies?.ifEmpty { "Nil declared" } ?: "Nil declared"}")
    drawWrappedText("• Lifestyle: ${user?.activityLevel ?: "Active"} | Goal: ${user?.dailyGoal ?: "Healthy Lifestyle"}")
    y += 10f

    // 2. Nutrition Plan Details
    drawSectionHeader("2. Prescribed Clinical Nutrition Plan")
    drawWrappedText("• Daily Energy Target: ${plan?.calorieTarget ?: 2000} kcal")
    drawWrappedText("• Macronutrient Targets: Proteins ${plan?.proteinTargetG ?: 0}g | Carbs ${plan?.carbsTargetG ?: 0}g | Fats ${plan?.fatsTargetG ?: 0}g")
    drawWrappedText("• Diet Type / Cuisine: ${user?.preferredCuisine ?: "General"}")
    y += 10f

    // 3. XAI Rationale & Health Benefits
    drawSectionHeader("3. AI Clinical Rationale & Health Benefits")
    drawWrappedText("Rationale: ${plan?.xaiReasoning ?: "Compiled from patient profile constraints."}")
    y += 4f
    drawWrappedText("Health Benefits: ${plan?.xaiBenefits ?: "Tailored meal planning supports cardiovascular repair and metabolic protection."}")
    y += 10f

    // 4. Logged Meals Summary
    if (meals.isNotEmpty()) {
        drawSectionHeader("4. Logged Daily Intake Summary (${meals.size} items)")
        for (meal in meals.take(5)) {
            drawWrappedText("• ${meal.mealType}: ${meal.foodName} - ${meal.calories} kcal (P: ${meal.proteinG}g, C: ${meal.carbsG}g, F: ${meal.fatsG}g)")
        }
        y += 10f
    }

    canvas.drawLine(x, y, maxX, y, linePaint)
    y += 15f
    paint.textSize = 9f
    paint.color = android.graphics.Color.GRAY
    canvas.drawText("Generated securely by NutriZenith AI Medical Nutrition Engine. Confidential Record.", x, y, paint)

    pdfDocument.finishPage(page)

    val fileName = "NutriZenith_Clinical_Report_${System.currentTimeMillis()}.pdf"
    var savedPath: String? = null

    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/NutriZenith")
            }
            val uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                }
                savedPath = "Documents/NutriZenith/$fileName"
            }
        }
        
        if (savedPath == null) {
            @Suppress("DEPRECATION")
            val docsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            val nutriDir = java.io.File(docsDir, "NutriZenith")
            if (!nutriDir.exists()) {
                nutriDir.mkdirs()
            }
            val file = java.io.File(nutriDir, fileName)
            java.io.FileOutputStream(file).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            savedPath = file.absolutePath
        }
    } catch (e: Exception) {
        e.printStackTrace()
        try {
            val appDocsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            val fallbackFile = java.io.File(appDocsDir, fileName)
            java.io.FileOutputStream(fallbackFile).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            savedPath = fallbackFile.absolutePath
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    } finally {
        pdfDocument.close()
    }

    return savedPath
}
