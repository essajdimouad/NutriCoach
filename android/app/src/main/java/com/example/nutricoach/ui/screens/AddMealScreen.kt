package com.example.nutricoach.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.core.content.ContextCompat
import com.example.nutricoach.data.model.FavoriteMeal
import com.example.nutricoach.data.remote.BackendRepository
import com.example.nutricoach.viewmodel.FavoriteMealViewModel
import com.example.nutricoach.viewmodel.MealViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

private data class MealSuggestion(
    val name: String,
    val type: String,
    val calories: Int,
    val proteins: Double,
    val carbs: Double,
    val fats: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMealScreen(
    viewModel: MealViewModel,
    favoriteMealViewModel: FavoriteMealViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val backendRepository = remember { BackendRepository() }
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Petit-déjeuner") }
    var calories by remember { mutableStateOf("") }
    var proteins by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fats by remember { mutableStateOf("") }
    var addToFavorites by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var scanMessage by remember { mutableStateOf<String?>(null) }
    var scanError by remember { mutableStateOf<String?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    val favoriteMeals by favoriteMealViewModel.favoriteMeals.collectAsState()
    val favoriteError by favoriteMealViewModel.errorMessage.collectAsState()

    val mealTypes = listOf("Petit-déjeuner", "Déjeuner", "Dîner", "Snack")
    val suggestions = remember {
        listOf(
            MealSuggestion("Poulet riz légumes", "Déjeuner", 650, 45.0, 75.0, 15.0),
            MealSuggestion("Omelette pain complet", "Petit-déjeuner", 420, 28.0, 35.0, 18.0),
            MealSuggestion("Yaourt grec banane", "Snack", 250, 18.0, 32.0, 5.0),
            MealSuggestion("Salade thon avocat", "Dîner", 480, 35.0, 20.0, 25.0)
        )
    }
    var expanded by remember { mutableStateOf(false) }

    fun scanImage(uri: Uri) {
        scope.launch {
            isScanning = true
            scanMessage = null
            scanError = null
            try {
                val result = backendRepository.scanMealPhoto(context, uri)
                name = result.name.ifBlank { "Repas détecté" }
                type = type.ifBlank { "Déjeuner" }
                calories = result.calories.coerceAtLeast(0).toString()
                proteins = result.proteins.coerceAtLeast(0.0).toString()
                carbs = result.carbs.coerceAtLeast(0.0).toString()
                fats = result.fats.coerceAtLeast(0.0).toString()
                scanMessage = if (result.confidence.equals("low", ignoreCase = true)) {
                    "Reconnaissance faible. Vérifie ou remplis les valeurs manuellement."
                } else {
                    "Résultat estimé. Vérifie les quantités avant d’enregistrer."
                }
            } catch (e: Exception) {
                scanError = e.localizedMessage ?: "Impossible de scanner ce repas"
            } finally {
                isScanning = false
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { scanImage(it) }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap == null) {
            scanError = "Aucune photo prise"
        } else {
            scanImage(bitmap.saveMealScanPreview(context))
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            scanError = "Permission caméra refusée"
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Ajouter un repas", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Scanner un repas", style = MaterialTheme.typography.titleMedium)

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    cameraLauncher.launch(null)
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            enabled = !isScanning,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Prendre une photo")
                        }
                        Button(
                            onClick = { galleryLauncher.launch("image/*") },
                            enabled = !isScanning,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Importer depuis galerie")
                        }
                    }

                    if (isScanning) {
                        Text(
                            text = "Analyse de l'image en cours...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    scanMessage?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    scanError?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Text(text = "Mes repas favoris", style = MaterialTheme.typography.titleMedium)

            if (favoriteMeals.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Text(
                        text = "Aucun repas favori pour le moment",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                favoriteMeals.forEach { favorite ->
                    FavoriteMealCard(
                        favoriteMeal = favorite,
                        onClick = {
                            name = favorite.name
                            type = favorite.type
                            calories = favorite.calories.toString()
                            proteins = favorite.proteins.toString()
                            carbs = favorite.carbs.toString()
                            fats = favorite.fats.toString()
                        },
                        onDelete = { favoriteMealViewModel.deleteFavoriteMeal(favorite) }
                    )
                }
            }

            Text(text = "Suggestions rapides", style = MaterialTheme.typography.titleMedium)

            suggestions.forEach { suggestion ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            name = suggestion.name
                            type = suggestion.type
                            calories = suggestion.calories.toString()
                            proteins = suggestion.proteins.toString()
                            carbs = suggestion.carbs.toString()
                            fats = suggestion.fats.toString()
                        },
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = suggestion.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${suggestion.type} - ${suggestion.calories} kcal - P ${suggestion.proteins.toInt()}g - G ${suggestion.carbs.toInt()}g - L ${suggestion.fats.toInt()}g",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nom du repas") },
                colors = mealTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = type,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Type de repas") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = mealTextFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    mealTypes.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                type = selectionOption
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = calories,
                onValueChange = { calories = it },
                label = { Text("Calories (kcal)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = mealTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = proteins,
                    onValueChange = { proteins = it },
                    label = { Text("Protéines (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = mealTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it },
                    label = { Text("Glucides (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = mealTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = fats,
                    onValueChange = { fats = it },
                    label = { Text("Lipides (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = mealTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = addToFavorites,
                    onCheckedChange = { addToFavorites = it }
                )
                Text("Ajouter aux favoris")
            }

            favoriteError?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            validationError?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val cleanName = name.trim()
                    val cleanType = type.trim().ifBlank { "Déjeuner" }
                    val caloriesValue = (calories.toIntOrNull() ?: 0).coerceAtLeast(0)
                    val proteinsValue = (proteins.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    val carbsValue = (carbs.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    val fatsValue = (fats.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    validationError = when {
                        cleanName.isBlank() -> "Nom du repas obligatoire"
                        caloriesValue <= 0 -> "Les calories doivent être supérieures à 0"
                        proteinsValue < 0.0 || carbsValue < 0.0 || fatsValue < 0.0 -> "Les macros ne peuvent pas être négatives"
                        else -> null
                    }

                    if (cleanName.isNotBlank() && cleanType.isNotBlank()) {
                        validationError = null
                    }

                    if (validationError == null) {
                        Log.d(
                            "NutriCoachMeal",
                            "Saving scanned meal: name=$cleanName type=$cleanType calories=$caloriesValue proteins=$proteinsValue carbs=$carbsValue fats=$fatsValue"
                        )
                        viewModel.addMeal(
                            name = cleanName,
                            type = cleanType,
                            calories = caloriesValue,
                            proteins = proteinsValue,
                            carbs = carbsValue,
                            fats = fatsValue,
                            onSaved = onNavigateBack
                        )
                        if (addToFavorites) {
                            favoriteMealViewModel.addFavoriteMeal(
                                name = cleanName,
                                type = cleanType,
                                calories = caloriesValue,
                                proteins = proteinsValue,
                                carbs = carbsValue,
                                fats = fatsValue
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
            ) {
                Text("Enregistrer le repas")
            }
        }
    }
}

@Composable
private fun FavoriteMealCard(
    favoriteMeal: FavoriteMeal,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = favoriteMeal.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${favoriteMeal.type} - ${favoriteMeal.calories} kcal - P ${favoriteMeal.proteins.toInt()}g - G ${favoriteMeal.carbs.toInt()}g - L ${favoriteMeal.fats.toInt()}g",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Supprimer le favori")
            }
        }
    }
}

@Composable
private fun mealTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color(0xFF425441),
    unfocusedBorderColor = Color(0xFF6D7B6C),
    focusedContainerColor = MaterialTheme.colorScheme.background,
    unfocusedContainerColor = MaterialTheme.colorScheme.background
)

private fun Bitmap.saveMealScanPreview(context: Context): Uri {
    val file = File(context.cacheDir, "meal_scan_preview.jpg")
    FileOutputStream(file).use { output ->
        compress(Bitmap.CompressFormat.JPEG, 92, output)
    }
    return Uri.fromFile(file)
}
