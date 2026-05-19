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
import com.example.nutricoach.data.model.Meal
import com.example.nutricoach.viewmodel.MealViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyReportScreen(
    mealViewModel: MealViewModel,
    onNavigateBack: () -> Unit
) {
    val allMeals by mealViewModel.allMeals.collectAsState()
    val today = LocalDate.now()
    val startDate = today.minusDays(6)
    val weekMeals = allMeals.filter { meal ->
        val mealDate = runCatching { LocalDate.parse(meal.date) }.getOrNull()
        mealDate != null && !mealDate.isBefore(startDate) && !mealDate.isAfter(today)
    }

    val totalCalories = weekMeals.sumOf { it.calories }
    val averageCalories = totalCalories / 7
    val totalProteins = weekMeals.sumOf { it.proteins }
    val totalCarbs = weekMeals.sumOf { it.carbs }
    val totalFats = weekMeals.sumOf { it.fats }
    val mostCaloricMeal = weekMeals.maxByOrNull { it.calories }
    val bestDay = findBestDay(weekMeals, startDate, today)
    val bestDayMessage = bestDay?.let { (date, calories) ->
        "Meilleur jour : $date avec $calories kcal suivies."
    } ?: "Aucune donnée cette semaine."
    val weekProgress = (weekMeals.map { it.date }.distinct().size / 7f).coerceIn(0f, 1f)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Rapport hebdomadaire") },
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "7 derniers jours",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$startDate au $today",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        LinearProgressIndicator(
                            progress = { weekProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                        Text(
                            text = bestDayMessage,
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
                    WeeklyStatCard(
                        title = "Calories totales",
                        value = "$totalCalories",
                        unit = "kcal",
                        icon = Icons.Default.LocalFireDepartment,
                        color = Color(0xFFF57C00),
                        modifier = Modifier.weight(1f)
                    )
                    WeeklyStatCard(
                        title = "Moyenne par jour",
                        value = "$averageCalories",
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
                    WeeklyStatCard(
                        title = "Protéines",
                        value = String.format("%.0f", totalProteins),
                        unit = "g",
                        icon = Icons.Default.FitnessCenter,
                        color = Color(0xFFE91E63),
                        modifier = Modifier.weight(1f)
                    )
                    WeeklyStatCard(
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
                    WeeklyStatCard(
                        title = "Lipides",
                        value = String.format("%.0f", totalFats),
                        unit = "g",
                        icon = Icons.Default.BarChart,
                        color = Color(0xFFF57C00),
                        modifier = Modifier.weight(1f)
                    )
                    WeeklyStatCard(
                        title = "Repas",
                        value = "${weekMeals.size}",
                        unit = "",
                        icon = Icons.Default.Restaurant,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Repas le plus calorique",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = mostCaloricMeal?.let { "${it.name} - ${it.calories} kcal (${it.date})" }
                                ?: "Aucun repas cette semaine",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyStatCard(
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

private fun findBestDay(
    meals: List<Meal>,
    startDate: LocalDate,
    endDate: LocalDate
): Pair<LocalDate, Int>? {
    return generateSequence(startDate) { date ->
        val next = date.plusDays(1)
        if (next.isAfter(endDate)) null else next
    }
        .map { date -> date to meals.filter { it.date == date.toString() }.sumOf { it.calories } }
        .filter { it.second > 0 }
        .maxByOrNull { it.second }
}
