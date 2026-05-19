package com.example.nutricoach.ui.screens

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.rememberDrawerState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutricoach.data.remote.CoachAdviceRequest
import com.example.nutricoach.viewmodel.AuthViewModel
import com.example.nutricoach.viewmodel.BackendViewModel
import com.example.nutricoach.viewmodel.MealViewModel
import com.example.nutricoach.viewmodel.UserViewModel
import com.example.nutricoach.viewmodel.WaterViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    userViewModel: UserViewModel,
    mealViewModel: MealViewModel,
    waterViewModel: WaterViewModel,
    authViewModel: AuthViewModel,
    backendViewModel: BackendViewModel = viewModel(),
    onNavigateToDashboard: () -> Unit,
    onNavigateToAddMeal: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToWater: () -> Unit,
    onNavigateToWeeklyReport: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToChatbot: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onLogout: () -> Unit
) {
    val currentFirebaseUser by authViewModel.currentUser.collectAsState()
    val currentUid = currentFirebaseUser?.uid
    val user by userViewModel.user.collectAsState()
    val todayMeals by mealViewModel.todayMeals.collectAsState()
    val todayWaterTotal by waterViewModel.todayWaterTotal.collectAsState()
    val coachAdvice by backendViewModel.coachAdvice.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val totalCalories = todayMeals.sumOf { it.calories }
    val totalProteins = todayMeals.sumOf { it.proteins }
    val totalCarbs = todayMeals.sumOf { it.carbs }
    val totalFats = todayMeals.sumOf { it.fats }
    val targetCalories = user?.dailyCaloriesTarget ?: 0
    val rawCaloriesRemaining = targetCalories - totalCalories
    val caloriesRemaining = rawCaloriesRemaining.coerceAtLeast(0)
    val caloriesProgress = if (targetCalories > 0) {
        (totalCalories.toFloat() / targetCalories.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val calorieStatus = when {
        targetCalories <= 0 -> "Définis ton objectif calorique dans le profil"
        rawCaloriesRemaining < 0 -> "Objectif dépassé de ${kotlin.math.abs(rawCaloriesRemaining)} kcal"
        else -> "Calories restantes : $caloriesRemaining kcal"
    }
    val nutritionScore = calculateNutritionScore(
        targetCalories = targetCalories,
        totalCalories = totalCalories,
        totalProteins = totalProteins,
        todayWaterTotal = todayWaterTotal,
        mealsCount = todayMeals.size
    )

    LaunchedEffect(currentUid) {
        if (currentUid == null) {
            backendViewModel.clearState()
        } else {
            val uid = currentUid
            backendViewModel.clearState()
            Log.d("NutriCoachDashboard", "Dashboard reload for UID: $uid")
            userViewModel.loadCurrentUserProfile()
            mealViewModel.loadMeals()
            waterViewModel.loadTodayWater()
        }
    }

    LaunchedEffect(totalCalories, totalProteins, totalCarbs, totalFats, todayWaterTotal, targetCalories) {
        if (targetCalories > 0) {
            backendViewModel.getCoachAdvice(
                CoachAdviceRequest(
                    caloriesTarget = targetCalories.coerceAtLeast(0),
                    caloriesToday = totalCalories.coerceAtLeast(0),
                    proteinsToday = totalProteins.coerceAtLeast(0.0),
                    carbsToday = totalCarbs.coerceAtLeast(0.0),
                    fatsToday = totalFats.coerceAtLeast(0.0),
                    waterToday = todayWaterTotal.coerceAtLeast(0)
                )
            )
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            val drawerItemColors = NavigationDrawerItemDefaults.colors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurface
            )
            val logoutColors = NavigationDrawerItemDefaults.colors(
                unselectedIconColor = MaterialTheme.colorScheme.error,
                unselectedTextColor = MaterialTheme.colorScheme.error
            )
            fun closeAndRun(action: () -> Unit) {
                scope.launch { drawerState.close() }
                action()
            }

            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.background
            ) {
                Text(
                    text = "NutriCoach",
                    modifier = Modifier.padding(start = 20.dp, top = 20.dp, end = 20.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Menu principal",
                    modifier = Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                NavigationDrawerItem(
                    label = { Text("Dashboard") },
                    selected = true,
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                    onClick = { closeAndRun(onNavigateToDashboard) },
                    colors = drawerItemColors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Ajouter un repas") },
                    selected = false,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    onClick = { closeAndRun(onNavigateToAddMeal) },
                    colors = drawerItemColors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Historique des repas") },
                    selected = false,
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    onClick = { closeAndRun(onNavigateToHistory) },
                    colors = drawerItemColors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Statistiques") },
                    selected = false,
                    icon = { Icon(Icons.Default.BarChart, contentDescription = null) },
                    onClick = { closeAndRun(onNavigateToStats) },
                    colors = drawerItemColors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Rapport hebdomadaire") },
                    selected = false,
                    icon = { Icon(Icons.Default.Assessment, contentDescription = null) },
                    onClick = { closeAndRun(onNavigateToWeeklyReport) },
                    colors = drawerItemColors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Suivi eau") },
                    selected = false,
                    icon = { Icon(Icons.Default.WaterDrop, contentDescription = null) },
                    onClick = { closeAndRun(onNavigateToWater) },
                    colors = drawerItemColors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Repas favoris") },
                    selected = false,
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    onClick = { closeAndRun(onNavigateToFavorites) },
                    colors = drawerItemColors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Assistant IA") },
                    selected = false,
                    icon = { Icon(Icons.Default.SmartToy, contentDescription = null) },
                    onClick = { closeAndRun(onNavigateToChatbot) },
                    colors = drawerItemColors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Carte santé") },
                    selected = false,
                    icon = { Icon(Icons.Default.Explore, contentDescription = null) },
                    onClick = { closeAndRun(onNavigateToMap) },
                    colors = drawerItemColors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Profil") },
                    selected = false,
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    onClick = { closeAndRun(onNavigateToProfile) },
                    colors = drawerItemColors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                NavigationDrawerItem(
                    label = { Text("Déconnexion") },
                    selected = false,
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    onClick = { closeAndRun(onLogout) },
                    colors = logoutColors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    ) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NutriCoachTopBar(
                userInitial = user?.name?.firstOrNull()?.uppercaseChar()?.toString() ?: "N",
                onMenuClick = { scope.launch { drawerState.open() } },
                onSettingsClick = onNavigateToProfile,
                onAssistantClick = onNavigateToChatbot,
                onLogoutClick = onLogout
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAddMeal,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Log") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(28.dp),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
            )
        },
        bottomBar = {
            DashboardBottomBar(
                onHome = onNavigateToDashboard,
                onMeals = onNavigateToHistory,
                onReport = onNavigateToWeeklyReport,
                onMap = onNavigateToMap,
                onProfile = onNavigateToProfile
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                CalorieRingCard(
                    remaining = caloriesRemaining,
                    goal = targetCalories,
                    food = totalCalories,
                    progress = caloriesProgress,
                    status = calorieStatus
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BmiStatusCard(
                        bmi = user?.bmi ?: 0.0,
                        status = user?.bmiCategory.orEmpty(),
                        modifier = Modifier.weight(1f)
                    )
                    NutritionScoreCard(
                        score = nutritionScore,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MacroSummaryCard(
                        label = "Protein",
                        value = "${totalProteins.toInt()}g",
                        target = "120g",
                        progress = (totalProteins / 120.0).toFloat().coerceIn(0f, 1f),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MacroSummaryCard(
                        label = "Carbs",
                        value = "${totalCarbs.toInt()}g",
                        target = "250g",
                        progress = (totalCarbs / 250.0).toFloat().coerceIn(0f, 1f),
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    MacroSummaryCard(
                        label = "Fats",
                        value = "${totalFats.toInt()}g",
                        target = "65g",
                        progress = (totalFats / 65.0).toFloat().coerceIn(0f, 1f),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                WaterIntakeCard(
                    todayWaterTotal = todayWaterTotal,
                    onClick = onNavigateToWater
                )
            }

            item {
                DailyStepsCard()
            }

            item {
                AssistantQuickCard(onClick = onNavigateToChatbot)
            }

            coachAdvice?.advice?.takeIf { it.isNotBlank() }?.let { advice ->
                item {
                    CoachAdviceCard(advice = advice)
                }
            }

            item {
                QuickMealLogCard(onClick = onNavigateToAddMeal)
            }
        }
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NutriCoachTopBar(
    userInitial: String,
    onMenuClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAssistantClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(3.dp, MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userInitial,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Text(
                    text = "NutriCoach",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        actions = {
            IconButton(onClick = onAssistantClick) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = "Assistant IA",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onLogoutClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Logout",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
private fun CalorieRingCard(
    remaining: Int,
    goal: Int,
    food: Int,
    progress: Float,
    status: String
) {
    VitalityCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                CalorieProgressRing(progress = progress)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%,d".format(remaining),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "REMAINING",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatPair(label = "Goal", value = "%,d".format(goal.coerceAtLeast(0)))
                Box(
                    modifier = Modifier
                        .padding(horizontal = 32.dp)
                        .height(56.dp)
                        .width(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                StatPair(label = "Food", value = "%,d".format(food.coerceAtLeast(0)))
            }
            Text(
                text = status,
                style = MaterialTheme.typography.bodyMedium,
                color = if (status.startsWith("Objectif dépassé")) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CalorieProgressRing(progress: Float) {
    val primary = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant

    Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = 14.dp.toPx()
        val diameter = size.minDimension - strokeWidth
        val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
        val arcSize = Size(diameter, diameter)

        drawArc(
            color = track,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        drawArc(
            color = primary,
            startAngle = -90f,
            sweepAngle = progress * 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun StatPair(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun BmiStatusCard(
    bmi: Double,
    status: String,
    modifier: Modifier = Modifier
) {
    VitalityCard(
        modifier = modifier.height(112.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "IMC",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (bmi > 0.0) "%.2f".format(bmi) else "-",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = status.ifBlank { "Profil incomplet" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NutritionScoreCard(
    score: Int,
    modifier: Modifier = Modifier
) {
    VitalityCard(
        modifier = modifier.height(112.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Score nutrition",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$score/100",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            LinearProgressIndicator(
                progress = { (score / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun MacroSummaryCard(
    label: String,
    value: String,
    target: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    VitalityCard(
        modifier = modifier.height(168.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = color,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )
            Text(
                text = "$value /\n$target",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WaterIntakeCard(
    todayWaterTotal: Int,
    onClick: () -> Unit
) {
    val cupsGoal = 8
    val cups = (todayWaterTotal / 250).coerceIn(0, cupsGoal)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Water Intake",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "Keep hydrating!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.72f)
                    )
                }
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.size(44.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(cupsGoal) { index ->
                        Icon(
                            imageVector = Icons.Default.LocalDrink,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = if (index < cups) 1f else 0.28f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$cups/$cupsGoal\ncups",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyStepsCard() {
    VitalityCard {
        Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Daily Steps",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "6,432 / 10,000",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "walk",
                        modifier = Modifier.padding(top = 18.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val bars = listOf(0.55f, 0.75f, 0.36f, 0.64f, 0.46f, 0.55f, 0.92f)
                bars.forEachIndexed { index, height ->
                    val color = if (index == bars.lastIndex) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(height)
                            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                            .background(color)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun CoachAdviceCard(advice: String) {
    VitalityCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Conseil du coach",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = advice,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickMealLogCard(onClick: () -> Unit) {
    VitalityCard(contentPadding = PaddingValues(20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.12f)
            ) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Log Lunch",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Recommended:\n600 - 800 kcal",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Surface(
                modifier = Modifier.clickable(onClick = onClick),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Log",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun AssistantQuickCard(onClick: () -> Unit) {
    VitalityCard(contentPadding = PaddingValues(20.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Assistant IA",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Pose une question nutrition",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@Composable
private fun DashboardBottomBar(
    onHome: () -> Unit,
    onMeals: () -> Unit,
    onReport: () -> Unit,
    onMap: () -> Unit,
    onProfile: () -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomBarItem("Home", Icons.Default.Dashboard, true, onHome, Modifier.weight(1f))
            BottomBarItem("Meals", Icons.Default.Restaurant, false, onMeals, Modifier.weight(1f))
            BottomBarItem("Report", Icons.Default.Assessment, false, onReport, Modifier.weight(1f))
            BottomBarItem("Maps", Icons.Default.Explore, false, onMap, Modifier.weight(1f))
            BottomBarItem("Profile", Icons.Default.Person, false, onProfile, Modifier.weight(1f))
        }
    }
}

@Composable
private fun BottomBarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                .padding(horizontal = 18.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onSurface else contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun VitalityCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(24.dp),
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

private fun calculateNutritionScore(
    targetCalories: Int,
    totalCalories: Int,
    totalProteins: Double,
    todayWaterTotal: Int,
    mealsCount: Int
): Int {
    val caloriesScore = if (targetCalories > 0) {
        val ratio = totalCalories.toFloat() / targetCalories
        if (ratio in 0.8f..1.2f) 40 else 0
    } else {
        0
    }

    return caloriesScore +
        if (totalProteins >= 60.0) 25 else 0 +
        if (todayWaterTotal >= 2000) 20 else 0 +
        if (mealsCount >= 3) 15 else 0
}
