package com.example.nutricoach.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nutricoach.viewmodel.MealViewModel
import com.example.nutricoach.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    userViewModel: UserViewModel,
    mealViewModel: MealViewModel,
    onNavigateBack: () -> Unit
) {
    val user by userViewModel.user.collectAsState()
    val todayMeals by mealViewModel.todayMeals.collectAsState()
    val allMeals by mealViewModel.allMeals.collectAsState()

    val totalCaloriesToday = todayMeals.sumOf { it.calories }
    val totalProteins = todayMeals.sumOf { it.proteins }
    val totalCarbs = todayMeals.sumOf { it.carbs }
    val totalFats = todayMeals.sumOf { it.fats }
    val targetCalories = user?.dailyCaloriesTarget ?: 2000
    val remainingCalories = targetCalories - totalCaloriesToday
    val caloriesProgress = (totalCaloriesToday.toFloat() / targetCalories).coerceIn(0f, 1f)
    val mealCountToday = todayMeals.size
    val averageCalories = if (mealCountToday > 0) totalCaloriesToday / mealCountToday else 0
    val mostCaloricMeal = todayMeals.maxByOrNull { it.calories }
    val summaryMessage = when {
        totalCaloriesToday > targetCalories -> "Tu as depasse ton objectif calorique aujourd'hui."
        totalCaloriesToday >= (targetCalories * 0.85f) -> "Tu es proche de ton objectif calorique."
        else -> "Tu es encore dans ton objectif aujourd'hui."
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Statistiques") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Resume nutritionnel",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = summaryMessage,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = "Calories aujourd'hui",
                        value = "$totalCaloriesToday",
                        unit = "kcal",
                        icon = Icons.Default.LocalFireDepartment,
                        color = Color(0xFFF57C00),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Objectif calories",
                        value = "$targetCalories",
                        unit = "kcal",
                        icon = Icons.Default.BarChart,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = "Calories restantes",
                        value = "$remainingCalories",
                        unit = "kcal",
                        icon = Icons.Default.LocalDining,
                        color = if (remainingCalories < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Repas aujourd'hui",
                        value = "$mealCountToday",
                        unit = "",
                        icon = Icons.Default.Restaurant,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = "Proteines",
                        value = String.format("%.0f", totalProteins),
                        unit = "g",
                        icon = Icons.Default.FitnessCenter,
                        color = Color(0xFFE91E63),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Glucides",
                        value = String.format("%.0f", totalCarbs),
                        unit = "g",
                        icon = Icons.Default.LocalDining,
                        color = Color(0xFF1976D2),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        title = "Lipides",
                        value = String.format("%.0f", totalFats),
                        unit = "g",
                        icon = Icons.Default.BarChart,
                        color = Color(0xFFF57C00),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Total repas",
                        value = "${allMeals.size}",
                        unit = "",
                        icon = Icons.Default.Restaurant,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                ProgressCard(
                    caloriesProgress = caloriesProgress,
                    totalCaloriesToday = totalCaloriesToday,
                    targetCalories = targetCalories,
                    proteins = totalProteins,
                    carbs = totalCarbs,
                    fats = totalFats
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailCard(
                        title = "Repas le plus calorique",
                        value = mostCaloricMeal?.let { "${it.name} - ${it.calories} kcal" } ?: "Aucun repas aujourd'hui",
                        modifier = Modifier.weight(1f)
                    )
                    DetailCard(
                        title = "Moyenne par repas",
                        value = "$averageCalories kcal",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    ElevatedCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color)
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (unit.isNotBlank()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressCard(
    caloriesProgress: Float,
    totalCaloriesToday: Int,
    targetCalories: Int,
    proteins: Double,
    carbs: Double,
    fats: Double
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Progression",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            ProgressRow(
                label = "Calories",
                value = "$totalCaloriesToday / $targetCalories kcal",
                progress = caloriesProgress
            )
            ProgressRow(
                label = "Proteines",
                value = String.format("%.0f g", proteins),
                progress = (proteins.toFloat() / 100f).coerceIn(0f, 1f)
            )
            ProgressRow(
                label = "Glucides",
                value = String.format("%.0f g", carbs),
                progress = (carbs.toFloat() / 250f).coerceIn(0f, 1f)
            )
            ProgressRow(
                label = "Lipides",
                value = String.format("%.0f g", fats),
                progress = (fats.toFloat() / 80f).coerceIn(0f, 1f)
            )
        }
    }
}

@Composable
private fun ProgressRow(
    label: String,
    value: String,
    progress: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
private fun DetailCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
