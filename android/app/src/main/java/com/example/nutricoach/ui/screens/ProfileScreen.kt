package com.example.nutricoach.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.nutricoach.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    userViewModel: UserViewModel,
    onNavigateToDashboard: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val user by userViewModel.user.collectAsState()

    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("Maintien") }
    var activityLevel by remember { mutableStateOf("Moyen") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var ageError by remember { mutableStateOf<String?>(null) }
    var weightError by remember { mutableStateOf<String?>(null) }
    var heightError by remember { mutableStateOf<String?>(null) }

    val goals = listOf("Perte de poids", "Maintien", "Prise de masse")
    val activityLevels = listOf("Faible", "Moyen", "Élevé")

    val ageValue = age.toIntOrNull() ?: 0
    val weightValue = weight.toDoubleOrNull() ?: 0.0
    val heightValue = height.toDoubleOrNull() ?: 0.0
    val bmi = if (weightValue > 0.0 && heightValue > 0.0) {
        userViewModel.calculateBMI(weightValue, heightValue)
    } else {
        0.0
    }
    val bmiCategory = when {
        bmi == 0.0 -> "-"
        bmi < 18.5 -> "Insuffisance pondérale"
        bmi < 25.0 -> "Normal"
        bmi < 30.0 -> "Surpoids"
        else -> "Obésité"
    }
    val caloriesTarget = if (ageValue > 0 && weightValue > 0.0 && heightValue > 0.0) {
        userViewModel.calculateDailyCalories(ageValue, weightValue, heightValue, goal, activityLevelForSave(activityLevel))
    } else {
        0
    }

    LaunchedEffect(user) {
        user?.let {
            name = it.name
            age = it.age.toString()
            weight = it.weight.toString()
            height = it.height.toString()
            goal = it.goal.ifBlank { "Maintien" }
            activityLevel = normalizeActivityLevel(it.activityLevel)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Mon profil", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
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
                ProfileSectionCard(title = "Informations personnelles") {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = null
                        },
                        label = { Text("Nom") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        isError = nameError != null,
                        supportingText = { nameError?.let { Text(it) } },
                        singleLine = true,
                        colors = profileTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = age,
                            onValueChange = {
                                age = it.filter(Char::isDigit)
                                ageError = null
                            },
                            label = { Text("Âge") },
                            isError = ageError != null,
                            supportingText = { ageError?.let { Text(it) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = profileTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weight,
                            onValueChange = {
                                weight = it
                                weightError = null
                            },
                            label = { Text("Poids (kg)") },
                            isError = weightError != null,
                            supportingText = { weightError?.let { Text(it) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = profileTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = height,
                        onValueChange = {
                            height = it
                            heightError = null
                        },
                        label = { Text("Taille (cm)") },
                        isError = heightError != null,
                        supportingText = { heightError?.let { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = profileTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                ProfileSectionCard(title = "Objectif") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        goals.forEach { option ->
                            FilterChip(
                                selected = goal == option,
                                onClick = { goal = option },
                                label = { Text(option) },
                                shape = RoundedCornerShape(8.dp),
                                colors = profileChipColors()
                            )
                        }
                    }
                }
            }

            item {
                ProfileSectionCard(title = "Niveau d'activité") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activityLevels.forEach { option ->
                            FilterChip(
                                selected = activityLevel == option,
                                onClick = { activityLevel = option },
                                label = { Text(option) },
                                shape = RoundedCornerShape(8.dp),
                                colors = profileChipColors()
                            )
                        }
                    }
                }
            }

            item {
                ResultsCard(
                    bmi = bmi,
                    bmiCategory = bmiCategory,
                    caloriesTarget = caloriesTarget
                )
            }

            item {
                Button(
                    onClick = {
                        val cleanName = name.trim()
                        val validAge = age.toIntOrNull() ?: 0
                        val validWeight = weight.toDoubleOrNull() ?: 0.0
                        val validHeight = height.toDoubleOrNull() ?: 0.0

                        nameError = if (cleanName.isBlank()) "Nom obligatoire" else null
                        ageError = if (validAge <= 0) "L'âge doit être supérieur à 0" else null
                        weightError = if (validWeight <= 0.0) "Le poids doit être supérieur à 0" else null
                        heightError = if (validHeight <= 0.0) "La taille doit être supérieure à 0" else null

                        if (nameError == null && ageError == null && weightError == null && heightError == null) {
                            userViewModel.saveUserProfile(
                                name = cleanName,
                                age = validAge,
                                weight = validWeight,
                                height = validHeight,
                                goal = goal,
                                activityLevel = activityLevelForSave(activityLevel),
                                onSuccess = onNavigateToDashboard
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) {
                    Text("Enregistrer le profil")
                }
            }
        }
    }
}

@Composable
private fun ProfileSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

@Composable
private fun ResultsCard(
    bmi: Double,
    bmiCategory: String,
    caloriesTarget: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Résultats",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            ResultLine("IMC", if (bmi > 0.0) "%.2f".format(bmi) else "-")
            ResultLine("Catégorie IMC", bmiCategory)
            ResultLine("Calories recommandées", if (caloriesTarget > 0) "$caloriesTarget kcal / jour" else "-")
        }
    }
}

@Composable
private fun ResultLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun normalizeActivityLevel(activityLevel: String): String {
    return when (activityLevel) {
        "Elevé", "Élevé" -> "Élevé"
        "Faible" -> "Faible"
        else -> "Moyen"
    }
}

private fun activityLevelForSave(activityLevel: String): String {
    return if (activityLevel == "Élevé") "Élevé" else activityLevel
}

@Composable
private fun profileTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color(0xFF425441),
    unfocusedBorderColor = Color(0xFF6D7B6C),
    focusedContainerColor = MaterialTheme.colorScheme.background,
    unfocusedContainerColor = MaterialTheme.colorScheme.background
)

@Composable
private fun profileChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
    containerColor = MaterialTheme.colorScheme.background,
    labelColor = MaterialTheme.colorScheme.onSurface
)
