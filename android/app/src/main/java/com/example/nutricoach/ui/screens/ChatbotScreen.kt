package com.example.nutricoach.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutricoach.viewmodel.ChatMessage
import com.example.nutricoach.viewmodel.ChatbotViewModel
import com.example.nutricoach.viewmodel.UserViewModel

private val ChatBackground = Color(0xFFF8F9FF)
private val PrimaryGreen = Color(0xFF22C55E)
private val DeepGreen = Color(0xFF064E3B)
private val AssistantBubble = Color(0xFFF0FDF4)
private val DeepSlate = Color(0xFF1F2937)
private val SoftBorder = Color(0xFFE5E7EB)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen(
    userViewModel: UserViewModel,
    onNavigateBack: () -> Unit,
    chatbotViewModel: ChatbotViewModel = viewModel()
) {
    val messages by chatbotViewModel.messages.collectAsState()
    val isLoading by chatbotViewModel.isLoading.collectAsState()
    val user by userViewModel.user.collectAsState()
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }
    val userInitial = user?.name?.firstOrNull()?.uppercaseChar()?.toString()

    fun send(question: String) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isBlank()) return
        chatbotViewModel.sendMessage(cleanQuestion)
        inputText = ""
    }

    LaunchedEffect(messages.size, isLoading) {
        val itemCount = messages.size + if (isLoading) 1 else 0
        if (itemCount > 0) {
            listState.animateScrollToItem(itemCount - 1)
        }
    }

    Scaffold(
        containerColor = ChatBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Avatar(
                            icon = Icons.Default.SmartToy,
                            text = "AI",
                            containerColor = AssistantBubble,
                            contentColor = DeepGreen,
                            size = 34.dp
                        )
                        Text(
                            text = "Assistant NutriCoach",
                            fontWeight = FontWeight.Bold,
                            color = DeepSlate
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChatBackground)
            )
        },
        bottomBar = {
            ChatInputBar(
                value = inputText,
                onValueChange = { inputText = it },
                isLoading = isLoading,
                onSend = { send(inputText) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            IntroCard()
            SuggestionChips(
                enabled = !isLoading,
                onSuggestionClick = { send(it) }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(messages) { message ->
                    ChatMessageRow(
                        message = message,
                        userInitial = userInitial
                    )
                }

                if (isLoading) {
                    item {
                        LoadingAssistantRow()
                    }
                }
            }
        }
    }
}

@Composable
private fun IntroCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AssistantBubble),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color(0xFFD9FBE7))
    ) {
        Text(
            text = "Pose une question sur les repas, les calories, les protéines, l’hydratation ou tes objectifs.",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = DeepSlate
        )
    }
}

@Composable
private fun SuggestionChips(
    enabled: Boolean,
    onSuggestionClick: (String) -> Unit
) {
    val suggestions = listOf(
        "Comment augmenter mes protéines ?",
        "Idée repas équilibré",
        "Je veux perdre du poids",
        "Combien d’eau boire ?"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        suggestions.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { suggestion ->
                    OutlinedButton(
                        onClick = { onSuggestionClick(suggestion) },
                        enabled = enabled,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = suggestion,
                            color = DeepSlate,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LoadingAssistantRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Avatar(
            icon = Icons.Default.SmartToy,
            text = "AI",
            containerColor = AssistantBubble,
            contentColor = DeepGreen
        )
        Spacer(modifier = Modifier.width(10.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(0.8f),
            shape = RoundedCornerShape(16.dp),
            color = AssistantBubble,
            contentColor = DeepSlate
        ) {
            Text(
                text = "Assistant réfléchit...",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ChatMessageRow(
    message: ChatMessage,
    userInitial: String?
) {
    val isUser = message.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            Avatar(
                icon = Icons.Default.SmartToy,
                text = "AI",
                containerColor = AssistantBubble,
                contentColor = DeepGreen
            )
            Spacer(modifier = Modifier.width(10.dp))
        }

        Surface(
            modifier = Modifier.fillMaxWidth(0.8f),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 5.dp,
                bottomEnd = if (isUser) 5.dp else 16.dp
            ),
            color = if (isUser) DeepGreen else AssistantBubble,
            contentColor = if (isUser) Color.White else DeepSlate
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (!isUser && message.sources.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sources: ${message.sources.joinToString()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF6B7280)
                    )
                }
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(10.dp))
            Avatar(
                icon = Icons.Default.Person,
                text = userInitial,
                containerColor = PrimaryGreen,
                contentColor = Color.White
            )
        }
    }
}

@Composable
private fun Avatar(
    icon: ImageVector,
    text: String?,
    containerColor: Color,
    contentColor: Color,
    size: androidx.compose.ui.unit.Dp = 38.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        if (!text.isNullOrBlank()) {
            Text(text = text, color = contentColor, fontWeight = FontWeight.Bold)
        } else {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(21.dp))
        }
    }
}

@Composable
private fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    isLoading: Boolean,
    onSend: () -> Unit
) {
    Surface(
        tonalElevation = 3.dp,
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text("Pose ta question...") },
                modifier = Modifier.weight(1f),
                enabled = true,
                minLines = 1,
                maxLines = 4,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGreen,
                    unfocusedBorderColor = SoftBorder,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if (!isLoading && value.isNotBlank()) PrimaryGreen else Color(0xFFB7E4C7))
                    .clickable(enabled = !isLoading && value.isNotBlank(), onClick = onSend),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Envoyer",
                    tint = Color.White
                )
            }
        }
    }
}
