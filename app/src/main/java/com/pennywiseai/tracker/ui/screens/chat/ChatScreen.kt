//package com.pennywiseai.tracker.ui.screens.chat
//
//import androidx.compose.animation.*
//import androidx.compose.animation.core.*
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.lazy.rememberLazyListState
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.automirrored.filled.Send
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material.icons.outlined.Delete
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.focus.FocusRequester
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.focus.focusRequester
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import com.pennywiseai.tracker.data.repository.ModelState
//import com.pennywiseai.tracker.ui.theme.Dimensions
//import com.pennywiseai.tracker.ui.theme.Spacing
//import com.pennywiseai.tracker.utils.TokenUtils
//import kotlinx.coroutines.launch
//import java.text.SimpleDateFormat
//import java.util.Date
//import java.util.Locale
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun ChatScreen(
//    modifier: Modifier = Modifier,
//    viewModel: ChatViewModel = hiltViewModel(),
//    onNavigateToSettings: () -> Unit
//) {
//    val messages by viewModel.messages.collectAsStateWithLifecycle()
//    val modelState by viewModel.modelState.collectAsStateWithLifecycle()
//    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
//    val currentResponse by viewModel.currentResponse.collectAsStateWithLifecycle()
//    val isDeveloperMode by viewModel.isDeveloperModeEnabled.collectAsStateWithLifecycle()
//    val chatStats by viewModel.chatStats.collectAsStateWithLifecycle()
//
//    var inputText by remember { mutableStateOf("") }
//    val listState = rememberLazyListState()
//    val scope = rememberCoroutineScope()
//    val focusRequester = remember { FocusRequester() }
//
//    // Auto-scroll to bottom when new messages arrive
//    LaunchedEffect(messages.size, currentResponse) {
//        if (messages.isNotEmpty() || currentResponse.isNotEmpty()) {
//            scope.launch {
//                listState.animateScrollToItem(
//                    index = if (currentResponse.isNotEmpty()) messages.size else messages.size - 1
//                )
//            }
//        }
//    }
//
//    Box(
//        modifier = modifier.fillMaxSize()
//    ) {
//        when (modelState) {
//            ModelState.NOT_DOWNLOADED, ModelState.ERROR -> {
//                // Show existing messages if any, but disable input
//                Column(
//                    modifier = Modifier.fillMaxSize()
//                ) {
//                    // If no messages, show the download prompt centered
//                    if (messages.isEmpty()) {
//                        Box(
//                            modifier = Modifier
//                                .weight(1f)
//                                .fillMaxWidth(),
//                            contentAlignment = Alignment.Center
//                        ) {
//                            Column(
//                                horizontalAlignment = Alignment.CenterHorizontally,
//                                verticalArrangement = Arrangement.spacedBy(Spacing.md)
//                            ) {
//                                Icon(
//                                    Icons.Default.CloudDownload,
//                                    contentDescription = null,
//                                    modifier = Modifier.size(64.dp),
//                                    tint = MaterialTheme.colorScheme.primary
//                                )
//                                Text(
//                                    text = "Qwen Model Required",
//                                    style = MaterialTheme.typography.headlineSmall
//                                )
//                                Text(
//                                    text = "Download the AI model from Settings to start chatting",
//                                    style = MaterialTheme.typography.bodyMedium,
//                                    textAlign = TextAlign.Center,
//                                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                                )
//                                Button(onClick = onNavigateToSettings) {
//                                    Text("Go to Settings")
//                                }
//                            }
//                        }
//                    } else {
//                        // Show existing messages (read-only)
//                        LazyColumn(
//                            state = listState,
//                            modifier = Modifier
//                                .weight(1f)
//                                .fillMaxWidth(),
//                            contentPadding = PaddingValues(
//                                start = Dimensions.Padding.content,
//                                end = Dimensions.Padding.content,
//                                top = Dimensions.Padding.content,
//                                bottom = Spacing.lg
//                            ),
//                            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
//                        ) {
//                            items(messages) { message ->
//                                ChatMessageItem(message = message)
//                            }
//                        }
//                    }
//
//                    // Show model required banner at bottom
//                    Surface(
//                        modifier = Modifier.fillMaxWidth(),
//                        color = MaterialTheme.colorScheme.tertiaryContainer,
//                        tonalElevation = 3.dp
//                    ) {
//                        Row(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .padding(Dimensions.Padding.content),
//                            verticalAlignment = Alignment.CenterVertically,
//                            horizontalArrangement = Arrangement.SpaceBetween
//                        ) {
//                            Column(modifier = Modifier.weight(1f)) {
//                                Text(
//                                    text = "Model Required",
//                                    style = MaterialTheme.typography.titleSmall,
//                                    fontWeight = FontWeight.Bold
//                                )
//                                Text(
//                                    text = "Download to continue chatting",
//                                    style = MaterialTheme.typography.bodySmall
//                                )
//                            }
//                            Button(
//                                onClick = onNavigateToSettings,
//                                modifier = Modifier.padding(start = Spacing.sm)
//                            ) {
//                                Text("Download")
//                            }
//                        }
//                    }
//                }
//            }
//
//            ModelState.DOWNLOADING -> {
//                Box(
//                    modifier = Modifier
//                        .fillMaxSize(),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Column(
//                        horizontalAlignment = Alignment.CenterHorizontally,
//                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
//                    ) {
//                        CircularProgressIndicator()
//                        Text(
//                            text = "Downloading Model...",
//                            style = MaterialTheme.typography.bodyLarge
//                        )
//                        Text(
//                            text = "Check Settings for progress",
//                            style = MaterialTheme.typography.bodyMedium,
//                            color = MaterialTheme.colorScheme.onSurfaceVariant
//                        )
//                    }
//                }
//            }
//
//            ModelState.READY, ModelState.LOADING -> {
//                // Show loading overlay when model is loading
//                if (modelState == ModelState.LOADING) {
//                    Box(
//                        modifier = Modifier.fillMaxSize(),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Column(
//                            horizontalAlignment = Alignment.CenterHorizontally,
//                            verticalArrangement = Arrangement.spacedBy(Spacing.md)
//                        ) {
//                            CircularProgressIndicator()
//                            Text(
//                                text = "Initializing AI Model...",
//                                style = MaterialTheme.typography.bodyLarge
//                            )
//                            Text(
//                                text = "This may take a few seconds",
//                                style = MaterialTheme.typography.bodyMedium,
//                                color = MaterialTheme.colorScheme.onSurfaceVariant
//                            )
//                        }
//                    }
//                } else {
//                    Column(
//                        modifier = Modifier.fillMaxSize()
//                    ) {
//                        // Developer info card
//                        AnimatedVisibility(
//                            visible = isDeveloperMode && messages.isNotEmpty(),
//                            enter = expandVertically() + fadeIn(),
//                            exit = shrinkVertically() + fadeOut()
//                        ) {
//                            DeveloperInfoCard(chatStats = chatStats)
//                        }
//
//                        // Token limit warning
//                        AnimatedVisibility(
//                            visible = chatStats.contextUsagePercent >= 80,
//                            enter = expandVertically() + fadeIn(),
//                            exit = shrinkVertically() + fadeOut()
//                        ) {
//                            TokenLimitWarning(
//                                usagePercent = chatStats.contextUsagePercent,
//                                onClearChat = { viewModel.clearChat() }
//                            )
//                        }
//
//                        // Clear chat button when there are messages
//                        AnimatedVisibility(
//                            visible = messages.isNotEmpty(),
//                            enter = expandVertically() + fadeIn(),
//                            exit = shrinkVertically() + fadeOut()
//                        ) {
//                            Surface(
//                                modifier = Modifier.fillMaxWidth(),
//                                color = MaterialTheme.colorScheme.surface,
//                                tonalElevation = 1.dp
//                            ) {
//                                Row(
//                                    modifier = Modifier
//                                        .fillMaxWidth()
//                                        .padding(
//                                            horizontal = Dimensions.Padding.content,
//                                            vertical = Spacing.sm
//                                        ),
//                                    horizontalArrangement = Arrangement.End
//                                ) {
//                                    TextButton(
//                                        onClick = { viewModel.clearChat() },
//                                        colors = ButtonDefaults.textButtonColors(
//                                            contentColor = MaterialTheme.colorScheme.error
//                                        )
//                                    ) {
//                                        Icon(
//                                            Icons.Outlined.Delete,
//                                            contentDescription = null,
//                                            modifier = Modifier.size(18.dp)
//                                        )
//                                        Spacer(modifier = Modifier.width(Spacing.xs))
//                                        Text("Clear Chat")
//                                    }
//                                }
//                            }
//                        }
//
//                        // Messages list
//                        LazyColumn(
//                            state = listState,
//                            modifier = Modifier
//                                .weight(1f)
//                                .fillMaxWidth(),
//                            contentPadding = PaddingValues(
//                                start = Dimensions.Padding.content,
//                                end = Dimensions.Padding.content,
//                                top = Dimensions.Padding.content,
//                                bottom = Spacing.lg
//                            ),
//                            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
//                            reverseLayout = false
//                        ) {
//                            // Example prompts when no messages
//                            if (messages.isEmpty() && currentResponse.isEmpty() && !uiState.isLoading) {
//                                item {
//                                    ChatEmptyState(
//                                        onPromptClick = { prompt ->
//                                            viewModel.sendMessage(prompt)
//                                        }
//                                    )
//                                }
//                            }
//
//                            items(messages) { message ->
//                                ChatMessageItem(message = message)
//                            }
//
//                            // Show streaming response if available
//                            if (currentResponse.isNotEmpty()) {
//                                item {
//                                    ChatMessageItem(
//                                        message = com.pennywiseai.tracker.data.database.entity.ChatMessage(
//                                            message = currentResponse,
//                                            isUser = false,
//                                            timestamp = System.currentTimeMillis()
//                                        ),
//                                        isStreaming = true
//                                    )
//                                }
//                            } else if (uiState.isLoading) {
//                                // Show typing indicator while waiting for response
//                                item {
//                                    TypingIndicator()
//                                }
//                            }
//                        }
//
//                        // Error message
//                        AnimatedVisibility(
//                            visible = uiState.error != null,
//                            enter = expandVertically() + fadeIn(),
//                            exit = shrinkVertically() + fadeOut()
//                        ) {
//                            Card(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .padding(horizontal = Dimensions.Padding.content),
//                                colors = CardDefaults.cardColors(
//                                    containerColor = MaterialTheme.colorScheme.errorContainer
//                                )
//                            ) {
//                                Row(
//                                    modifier = Modifier
//                                        .fillMaxWidth()
//                                        .padding(Dimensions.Padding.content),
//                                    horizontalArrangement = Arrangement.SpaceBetween,
//                                    verticalAlignment = Alignment.CenterVertically
//                                ) {
//                                    Text(
//                                        text = uiState.error ?: "",
//                                        style = MaterialTheme.typography.bodyMedium,
//                                        color = MaterialTheme.colorScheme.onErrorContainer,
//                                        modifier = Modifier.weight(1f)
//                                    )
//                                    IconButton(onClick = { viewModel.clearError() }) {
//                                        Icon(
//                                            Icons.Default.Close,
//                                            contentDescription = "Dismiss",
//                                            tint = MaterialTheme.colorScheme.onErrorContainer
//                                        )
//                                    }
//                                }
//                            }
//                        }
//
//                        // Input field
//                        Surface(
//                            modifier = Modifier.fillMaxWidth(),
//                            color = MaterialTheme.colorScheme.surface,
//                            tonalElevation = 3.dp
//                        ) {
//                            Row(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .padding(Dimensions.Padding.content),
//                                verticalAlignment = Alignment.Bottom
//                            ) {
//                                OutlinedTextField(
//                                    value = inputText,
//                                    onValueChange = { inputText = it },
//                                    modifier = Modifier
//                                        .weight(1f)
//                                        .focusRequester(focusRequester),
//                                    placeholder = { Text("Ask about your expenses...") },
//                                    enabled = !uiState.isLoading,
//                                    maxLines = 3,
//                                    shape = RoundedCornerShape(24.dp)
//                                )
//
//                                Spacer(modifier = Modifier.width(Spacing.sm))
//
//                                FilledIconButton(
//                                    onClick = {
//                                        viewModel.sendMessage(inputText)
//                                        inputText = ""
//                                        // Keep keyboard open by requesting focus
//                                        focusRequester.requestFocus()
//                                    },
//                                    enabled = inputText.isNotBlank() && !uiState.isLoading,
//                                    modifier = Modifier.size(48.dp)
//                                ) {
//                                    if (uiState.isLoading) {
//                                        CircularProgressIndicator(
//                                            modifier = Modifier.size(24.dp),
//                                            strokeWidth = 2.dp
//                                        )
//                                    } else {
//                                        Icon(
//                                            Icons.AutoMirrored.Filled.Send,
//                                            contentDescription = "Send"
//                                        )
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }
//}
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun TokenLimitWarning(
//    usagePercent: Int,
//    onClearChat: () -> Unit,
//    modifier: Modifier = Modifier
//) {
//    val backgroundColor = when {
//        usagePercent >= 95 -> MaterialTheme.colorScheme.errorContainer
//        usagePercent >= 90 -> Color(0xFFFFF3E0) // Orange container
//        else -> MaterialTheme.colorScheme.secondaryContainer
//    }
//
//    val contentColor = when {
//        usagePercent >= 95 -> MaterialTheme.colorScheme.onErrorContainer
//        usagePercent >= 90 -> Color(0xFF5D4037) // Dark orange
//        else -> MaterialTheme.colorScheme.onSecondaryContainer
//    }
//
//    val icon = when {
//        usagePercent >= 95 -> Icons.Default.Error
//        else -> Icons.Default.Warning
//    }
//
//    val message = when {
//        usagePercent >= 95 -> "Chat memory almost full! Clear chat to continue."
//        usagePercent >= 90 -> "Chat memory is ${usagePercent}% full. Consider clearing soon."
//        else -> "Chat memory is ${usagePercent}% full."
//    }
//
//    Surface(
//        modifier = modifier.fillMaxWidth(),
//        color = backgroundColor,
//        tonalElevation = 2.dp
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(Dimensions.Padding.content),
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            Row(
//                modifier = Modifier.weight(1f),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Icon(
//                    icon,
//                    contentDescription = null,
//                    tint = contentColor,
//                    modifier = Modifier.size(20.dp)
//                )
//                Spacer(modifier = Modifier.width(Spacing.sm))
//                Text(
//                    text = message,
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = contentColor
//                )
//            }
//            if (usagePercent >= 90) {
//                TextButton(
//                    onClick = onClearChat,
//                    colors = ButtonDefaults.textButtonColors(
//                        contentColor = contentColor
//                    )
//                ) {
//                    Text("Clear", fontWeight = FontWeight.Bold)
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun DeveloperInfoCard(
//    chatStats: ChatStats,
//    modifier: Modifier = Modifier
//) {
//    var isExpanded by remember { mutableStateOf(false) }
//    val usageHint = remember(chatStats.contextUsagePercent) {
//        TokenUtils.getUsageColorHint(chatStats.contextUsagePercent)
//    }
//    val usageColor = when (usageHint) {
//        "critical" -> MaterialTheme.colorScheme.error
//        "warning" -> MaterialTheme.colorScheme.tertiary
//        else -> MaterialTheme.colorScheme.primary
//    }
//
//    Card(
//        modifier = modifier
//            .fillMaxWidth()
//            .padding(horizontal = Dimensions.Padding.content)
//            .padding(bottom = Spacing.sm),
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
//        ),
//        onClick = { isExpanded = !isExpanded }
//    ) {
//        Column(
//            modifier = Modifier.padding(Dimensions.Padding.content)
//        ) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Row(
//                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Icon(
//                        Icons.Default.Code,
//                        contentDescription = null,
//                        modifier = Modifier.size(16.dp),
//                        tint = MaterialTheme.colorScheme.onSurfaceVariant
//                    )
//                    Text(
//                        text = "Qwen 2.5 • ${chatStats.messageCount} messages",
//                        style = MaterialTheme.typography.labelSmall,
//                        color = MaterialTheme.colorScheme.onSurfaceVariant
//                    )
//                }
//
//                Row(
//                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Text(
//                        text = "${TokenUtils.formatNumber(chatStats.estimatedTokens)} tokens",
//                        style = MaterialTheme.typography.labelSmall,
//                        fontWeight = FontWeight.Medium,
//                        color = usageColor
//                    )
//                    Icon(
//                        if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
//                        contentDescription = if (isExpanded) "Collapse" else "Expand",
//                        modifier = Modifier.size(16.dp),
//                        tint = MaterialTheme.colorScheme.onSurfaceVariant
//                    )
//                }
//            }
//
//            AnimatedVisibility(
//                visible = isExpanded,
//                enter = expandVertically() + fadeIn(),
//                exit = shrinkVertically() + fadeOut()
//            ) {
//                Column(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(top = Spacing.sm),
//                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
//                ) {
//                    HorizontalDivider(
//                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
//                    )
//
//                    Spacer(modifier = Modifier.height(Spacing.xs))
//
//                    // Context usage
//                    Row(
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.SpaceBetween
//                    ) {
//                        Text(
//                            text = "Context Usage",
//                            style = MaterialTheme.typography.bodySmall,
//                            color = MaterialTheme.colorScheme.onSurfaceVariant
//                        )
//                        Text(
//                            text = "${chatStats.contextUsagePercent}%",
//                            style = MaterialTheme.typography.bodySmall,
//                            fontWeight = FontWeight.Medium,
//                            color = usageColor
//                        )
//                    }
//
//                    LinearProgressIndicator(
//                        progress = { chatStats.contextUsagePercent / 100f },
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(4.dp)
//                            .clip(RoundedCornerShape(2.dp)),
//                        color = usageColor,
//                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
//                        drawStopIndicator = {}
//                    )
//
//                    Row(
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalArrangement = Arrangement.SpaceBetween
//                    ) {
//                        Text(
//                            text = "${TokenUtils.formatNumber(chatStats.estimatedTokens)} / ${TokenUtils.formatNumber(chatStats.maxTokens)} tokens",
//                            style = MaterialTheme.typography.labelSmall,
//                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
//                        )
//                        if (chatStats.systemPromptTokens > 0) {
//                            Text(
//                                text = "System: ${TokenUtils.formatNumber(chatStats.systemPromptTokens)}",
//                                style = MaterialTheme.typography.labelSmall,
//                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
//                            )
//                        }
//                    }
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun TypingIndicator(
//    modifier: Modifier = Modifier
//) {
//    Row(
//        modifier = modifier.fillMaxWidth(),
//        horizontalArrangement = Arrangement.Start
//    ) {
//        Card(
//            modifier = Modifier.widthIn(max = 280.dp),
//            colors = CardDefaults.cardColors(
//                containerColor = MaterialTheme.colorScheme.secondaryContainer
//            )
//        ) {
//            Row(
//                modifier = Modifier.padding(
//                    horizontal = Dimensions.Padding.content,
//                    vertical = Spacing.md
//                ),
//                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                // Three animated dots
//                val infiniteTransition = rememberInfiniteTransition(label = "typing")
//
//                for (i in 0..2) {
//                    val alpha by infiniteTransition.animateFloat(
//                        initialValue = 0.3f,
//                        targetValue = 1f,
//                        animationSpec = infiniteRepeatable(
//                            animation = keyframes {
//                                durationMillis = 1200
//                                0.3f at 0
//                                1f at 400
//                                0.3f at 800
//                            },
//                            repeatMode = RepeatMode.Restart,
//                            initialStartOffset = StartOffset(i * 200)
//                        ),
//                        label = "dot_alpha_$i"
//                    )
//
//                    Box(
//                        modifier = Modifier
//                            .size(8.dp)
//                            .background(
//                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = alpha),
//                                shape = RoundedCornerShape(50)
//                            )
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun ChatMessageItem(
//    message: com.pennywiseai.tracker.data.database.entity.ChatMessage,
//    isStreaming: Boolean = false
//) {
//    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
//
//    Row(
//        modifier = Modifier.fillMaxWidth(),
//        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
//    ) {
//        Card(
//            modifier = Modifier
//                .widthIn(max = 280.dp)
//                .animateContentSize(),
//            colors = CardDefaults.cardColors(
//                containerColor = if (message.isUser)
//                    MaterialTheme.colorScheme.primaryContainer
//                else
//                    MaterialTheme.colorScheme.secondaryContainer
//            )
//        ) {
//            Column(
//                modifier = Modifier.padding(Dimensions.Padding.content)
//            ) {
//                Text(
//                    text = message.message,
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = if (message.isUser)
//                        MaterialTheme.colorScheme.onPrimaryContainer
//                    else
//                        MaterialTheme.colorScheme.onSecondaryContainer
//                )
//
//                Spacer(modifier = Modifier.height(Spacing.xs))
//
//                Row(
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
//                ) {
//                    if (isStreaming) {
//                        CircularProgressIndicator(
//                            modifier = Modifier.size(12.dp),
//                            strokeWidth = 1.dp
//                        )
//                    }
//                    Text(
//                        text = timeFormat.format(Date(message.timestamp)),
//                        style = MaterialTheme.typography.labelSmall,
//                        color = if (message.isUser)
//                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
//                        else
//                            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
//                    )
//                }
//            }
//        }
//    }
//}
//
//@OptIn(ExperimentalLayoutApi::class)
//@Composable
//private fun ChatEmptyState(
//    onPromptClick: (String) -> Unit
//) {
//    val examplePrompts = listOf(
//        "What did I spend on food this month?",
//        "My biggest expense?",
//        "Am I over budget?",
//        "Compare this month to last month"
//    )
//
//    Column(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(vertical = Spacing.lg),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.spacedBy(Spacing.md)
//    ) {
//        Icon(
//            Icons.Default.AutoAwesome,
//            contentDescription = null,
//            modifier = Modifier.size(48.dp),
//            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
//        )
//
//        Text(
//            text = "Ask about your spending",
//            style = MaterialTheme.typography.titleMedium,
//            color = MaterialTheme.colorScheme.onSurface
//        )
//
//        Text(
//            text = "Try one of these prompts",
//            style = MaterialTheme.typography.bodyMedium,
//            color = MaterialTheme.colorScheme.onSurfaceVariant
//        )
//
//        Spacer(modifier = Modifier.height(Spacing.sm))
//
//        FlowRow(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
//            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
//        ) {
//            examplePrompts.forEach { prompt ->
//                SuggestionChip(
//                    onClick = { onPromptClick(prompt) },
//                    label = { Text(prompt) },
//                    icon = {
//                        Icon(
//                            Icons.Default.AutoAwesome,
//                            contentDescription = null,
//                            modifier = Modifier.size(16.dp)
//                        )
//                    }
//                )
//            }
//        }
//    }
//}


package com.pennywiseai.tracker.ui.screens.chat

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pennywiseai.tracker.data.repository.ModelState
import com.pennywiseai.tracker.ui.theme.Dimensions
import com.pennywiseai.tracker.ui.theme.Spacing
import com.pennywiseai.tracker.utils.TokenUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ─────────────────────────────────────────────────────────────────────────────
// ChatScreen
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = hiltViewModel(),
    onNavigateToSettings: () -> Unit = {}
) {
    val messages        by viewModel.messages.collectAsStateWithLifecycle()
    val modelState      by viewModel.modelState.collectAsStateWithLifecycle()
    val uiState         by viewModel.uiState.collectAsStateWithLifecycle()
    val currentResponse by viewModel.currentResponse.collectAsStateWithLifecycle()
    val isDeveloperMode by viewModel.isDeveloperModeEnabled.collectAsStateWithLifecycle()
    val chatStats       by viewModel.chatStats.collectAsStateWithLifecycle()
    val isListening     by viewModel.isListening.collectAsStateWithLifecycle()
    val speakingMsgId   by viewModel.speakingMessageId.collectAsStateWithLifecycle()
    val voiceModeActive by viewModel.voiceModeActive.collectAsStateWithLifecycle()
    val pendingTtsText  by viewModel.pendingTtsText.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    val listState      = rememberLazyListState()
    val scope          = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val context        = LocalContext.current

    // ─── PERMISSION LAUNCHER ────────────────────────────────────────────────
    var pendingVoiceRequest by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingVoiceRequest) {
            pendingVoiceRequest = false
        }
    }

    // ─── SPEECH RECOGNIZER (voice INPUT) ────────────────────────────────────
    var startListening by remember { mutableStateOf(false) }
    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context))
            SpeechRecognizer.createSpeechRecognizer(context)
        else null
    }

    DisposableEffect(Unit) {
        onDispose { speechRecognizer?.destroy() }
    }

    LaunchedEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                viewModel.onVoiceListeningStarted()
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                viewModel.onVoiceListeningStopped()
            }
            override fun onResults(results: Bundle?) {
                val text = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull() ?: ""
                inputText = ""
                viewModel.onVoiceResult(text)
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull() ?: ""
                if (partial.isNotBlank()) inputText = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    LaunchedEffect(startListening) {
        if (startListening && speechRecognizer != null) {
            startListening = false
            inputText = ""
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            speechRecognizer.startListening(intent)
        }
    }

    // ─── TEXT-TO-SPEECH (voice OUTPUT) ──────────────────────────────────────
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(Unit) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault()
            }
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
            tts = null
        }
    }

    DisposableEffect(Unit) {
        onDispose { tts?.stop() }
    }

    /**
     * Speak a message or stop if already speaking it.
     * messageId is String (Room primary key as stored in ChatMessage.id).
     */
    fun speakMessage(messageId: String, text: String) {
        val engine = tts ?: return
        if (speakingMsgId.toString() == messageId) {
            engine.stop()
            viewModel.onTtsSpeakingStopped()
        } else {
            engine.stop()
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    viewModel.onTtsSpeakingStarted(messageId.toLongOrNull() ?: 0L)
                }
                override fun onDone(utteranceId: String?) {
                    viewModel.onTtsSpeakingStopped()
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    viewModel.onTtsSpeakingStopped()
                }
            })
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, messageId)
        }
    }

    // ─── AUTO SPEAK AI REPLY (voice mode) ────────────────────────────────────
    // When ViewModel emits a pending TTS text, speak it immediately
    LaunchedEffect(pendingTtsText) {
        if (pendingTtsText.isNotBlank() && tts != null) {
            val engine = tts ?: return@LaunchedEffect
            engine.stop()
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    // use a fixed id for auto-spoken replies
                    viewModel.onTtsSpeakingStarted(-1L)
                }
                override fun onDone(utteranceId: String?) {
                    viewModel.onTtsSpeakingStopped()  // this re-arms the mic in ViewModel
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    viewModel.onTtsSpeakingStopped()
                }
            })
            engine.speak(pendingTtsText, TextToSpeech.QUEUE_FLUSH, null, "auto_reply")
            viewModel.onPendingTtsConsumed()
        }
    }

    // ─── RE-ARM MIC after TTS finishes (continuous voice loop) ───────────────
    // When ViewModel sets isListening=true after TTS done, kick off the recognizer
    LaunchedEffect(isListening) {
        if (isListening && voiceModeActive && speechRecognizer != null) {
            inputText = ""
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            speechRecognizer.startListening(intent)
        }
    }

    // ─── AUTO SCROLL ─────────────────────────────────────────────────────────
    LaunchedEffect(messages.size, currentResponse) {
        if (messages.isNotEmpty() || currentResponse.isNotEmpty()) {
            scope.launch {
                listState.animateScrollToItem(
                    index = if (currentResponse.isNotEmpty()) messages.size else messages.size - 1
                )
            }
        }
    }

    // ─── UI ──────────────────────────────────────────────────────────────────
    Box(modifier = modifier.fillMaxSize()) {
        // ModelState.READY is always true for OpenAI mode, but we keep the
        // when() for structural parity with the original
        when (modelState) {

            ModelState.NOT_DOWNLOADED, ModelState.ERROR -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            Icons.Default.CloudDownload,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "AI Model Required",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Download the AI model to start chatting with MoneyyMantra",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onNavigateToSettings) {
                            Icon(
                                Icons.Default.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(Spacing.sm))
                            Text("Download Model")
                        }
                        Text(
                            text = "You will be able to chat once the download is complete",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            ModelState.DOWNLOADING, ModelState.LOADING -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            ModelState.READY -> {
                Column(modifier = Modifier.fillMaxSize()) {

                    // Developer token info
                    AnimatedVisibility(
                        visible = isDeveloperMode && messages.isNotEmpty(),
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) { DeveloperInfoCard(chatStats = chatStats) }

                    // Token limit warning
                    AnimatedVisibility(
                        visible = chatStats.contextUsagePercent >= 80,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        TokenLimitWarning(
                            usagePercent = chatStats.contextUsagePercent,
                            onClearChat = { viewModel.clearChat() }
                        )
                    }

                    // Clear chat strip
                    AnimatedVisibility(
                        visible = messages.isNotEmpty(),
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimensions.Padding.content, vertical = Spacing.sm),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { viewModel.clearChat() },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(Spacing.xs))
                                    Text("Clear Chat")
                                }
                            }
                        }
                    }

                    // Messages list
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = Dimensions.Padding.content,
                            end = Dimensions.Padding.content,
                            top = Dimensions.Padding.content,
                            bottom = Spacing.lg
                        ),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        if (messages.isEmpty() && currentResponse.isEmpty() && !uiState.isLoading) {
                            item {
                                ChatEmptyState(onPromptClick = { viewModel.sendMessage(it) })
                            }
                        }

                        items(messages, key = { it.id }) { message ->
                            ChatMessageItem(
                                message = message,
                                isSpeaking = !message.isUser && speakingMsgId.toString() == message.id,
                                onSpeakClick = if (!message.isUser) {
                                    { speakMessage(message.id, message.message) }
                                } else null
                            )
                        }

                        if (currentResponse.isNotEmpty()) {
                            item {
                                ChatMessageItem(
                                    message = com.pennywiseai.tracker.data.database.entity.ChatMessage(
                                        message = currentResponse,
                                        isUser = false,
                                        timestamp = System.currentTimeMillis()
                                    ),
                                    isStreaming = true
                                )
                            }
                        } else if (uiState.isLoading) {
                            item { TypingIndicator() }
                        }
                    }

                    // Error card
                    AnimatedVisibility(
                        visible = uiState.error != null,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimensions.Padding.content),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(Dimensions.Padding.content),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiState.error ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { viewModel.clearError() }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Dismiss",
                                        tint = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }

                    // ─── Input bar ────────────────────────────────────────────
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Dimensions.Padding.content),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            // Mic button
                            MicButton(
                                isListening = isListening,
                                voiceModeActive = voiceModeActive,
                                enabled = !uiState.isLoading,
                                onClick = {
                                    if (voiceModeActive) {
                                        // Stop the whole voice loop
                                        speechRecognizer?.stopListening()
                                        viewModel.stopVoiceMode()
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        pendingVoiceRequest = true
                                        startListening = true
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.width(Spacing.xs))

                            OutlinedTextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(focusRequester),
                                placeholder = {
                                    Text(
                                        if (isListening) "Listening…" else "Ask about your expenses…"
                                    )
                                },
                                enabled = !uiState.isLoading && !isListening,
                                maxLines = 3,
                                shape = RoundedCornerShape(24.dp)
                            )

                            Spacer(modifier = Modifier.width(Spacing.xs))

                            // Send button
                            FilledIconButton(
                                onClick = {
                                    viewModel.sendMessage(inputText)
                                    inputText = ""
                                    focusRequester.requestFocus()
                                },
                                enabled = inputText.isNotBlank() && !uiState.isLoading && !isListening,
                                modifier = Modifier.size(48.dp)
                            ) {
                                if (uiState.isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Mic button with animated "listening" pulse
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun MicButton(
    isListening: Boolean,
    voiceModeActive: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_scale"
    )

    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(48.dp)
            .then(if (isListening) Modifier.scale(scale) else Modifier),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = when {
                isListening    -> MaterialTheme.colorScheme.error           // red = recording
                voiceModeActive -> MaterialTheme.colorScheme.tertiary        // tinted = voice mode on, waiting
                else           -> MaterialTheme.colorScheme.secondaryContainer
            },
            contentColor = when {
                isListening     -> MaterialTheme.colorScheme.onError
                voiceModeActive -> MaterialTheme.colorScheme.onTertiary
                else            -> MaterialTheme.colorScheme.onSecondaryContainer
            }
        )
    ) {
        Icon(
            imageVector = if (voiceModeActive) Icons.Default.MicOff else Icons.Default.Mic,
            contentDescription = if (voiceModeActive) "Stop voice mode" else "Start voice input"
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// ChatMessageItem — updated signature: id is Long, TTS speak button included
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun ChatMessageItem(
    message: com.pennywiseai.tracker.data.database.entity.ChatMessage,
    isStreaming: Boolean = false,
    isSpeaking: Boolean = false,
    onSpeakClick: (() -> Unit)? = null
) {
    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .animateContentSize(),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isUser)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(Dimensions.Padding.content)) {
                Text(
                    text = message.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.isUser)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.height(Spacing.xs))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    if (isStreaming) {
                        CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.dp)
                    }
                    Text(
                        text = timeFormat.format(Date(message.timestamp)),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (message.isUser)
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        else
                            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )

                    // TTS speak/stop button for assistant messages
                    if (onSpeakClick != null) {
                        Spacer(modifier = Modifier.width(Spacing.xs))
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = if (isSpeaking) "Stop speaking" else "Read aloud",
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { onSpeakClick() },
                            tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// The rest of the composables below are unchanged from the original
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TokenLimitWarning(
    usagePercent: Int,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when {
        usagePercent >= 95 -> MaterialTheme.colorScheme.errorContainer
        usagePercent >= 90 -> Color(0xFFFFF3E0)
        else               -> MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = when {
        usagePercent >= 95 -> MaterialTheme.colorScheme.onErrorContainer
        usagePercent >= 90 -> Color(0xFF5D4037)
        else               -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    val icon = if (usagePercent >= 95) Icons.Default.Error else Icons.Default.Warning
    val message = when {
        usagePercent >= 95 -> "Chat memory almost full! Clear chat to continue."
        usagePercent >= 90 -> "Chat memory is ${usagePercent}% full. Consider clearing soon."
        else               -> "Chat memory is ${usagePercent}% full."
    }

    Surface(modifier = modifier.fillMaxWidth(), color = backgroundColor, tonalElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimensions.Padding.content),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(Spacing.sm))
                Text(text = message, style = MaterialTheme.typography.bodyMedium, color = contentColor)
            }
            if (usagePercent >= 90) {
                TextButton(
                    onClick = onClearChat,
                    colors = ButtonDefaults.textButtonColors(contentColor = contentColor)
                ) { Text("Clear", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun DeveloperInfoCard(chatStats: ChatStats, modifier: Modifier = Modifier) {
    var isExpanded by remember { mutableStateOf(false) }
    val usageHint = remember(chatStats.contextUsagePercent) {
        TokenUtils.getUsageColorHint(chatStats.contextUsagePercent)
    }
    val usageColor = when (usageHint) {
        "critical" -> MaterialTheme.colorScheme.error
        "warning"  -> MaterialTheme.colorScheme.tertiary
        else       -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimensions.Padding.content)
            .padding(bottom = Spacing.sm),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        onClick = { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.padding(Dimensions.Padding.content)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Code,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "GPT-4o-mini • ${chatStats.messageCount} messages",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${TokenUtils.formatNumber(chatStats.estimatedTokens)} tokens",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = usageColor
                    )
                    Icon(
                        if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(Spacing.xs))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Context Usage", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${chatStats.contextUsagePercent}%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = usageColor)
                    }
                    LinearProgressIndicator(
                        progress = { chatStats.contextUsagePercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = usageColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        drawStopIndicator = {}
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "${TokenUtils.formatNumber(chatStats.estimatedTokens)} / ${TokenUtils.formatNumber(chatStats.maxTokens)} tokens",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        if (chatStats.systemPromptTokens > 0) {
                            Text(
                                "System: ${TokenUtils.formatNumber(chatStats.systemPromptTokens)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TypingIndicator(modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Card(
            modifier = Modifier.widthIn(max = 280.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = Dimensions.Padding.content, vertical = Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val infiniteTransition = rememberInfiniteTransition(label = "typing")
                for (i in 0..2) {
                    val alpha by infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = keyframes {
                                durationMillis = 1200
                                0.3f at 0
                                1f at 400
                                0.3f at 800
                            },
                            repeatMode = RepeatMode.Restart,
                            initialStartOffset = StartOffset(i * 200)
                        ),
                        label = "dot_alpha_$i"
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = alpha),
                                shape = RoundedCornerShape(50)
                            )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatEmptyState(onPromptClick: (String) -> Unit) {
    val examplePrompts = listOf(
        "What did I spend on food this month?",
        "My biggest expense?",
        "Am I over budget?",
        "Compare this month to last month"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Icon(
            Icons.Default.AutoAwesome,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
        )
        Text("Ask about your spending", style = MaterialTheme.typography.titleMedium)
        Text("Try one of these prompts", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(Spacing.sm))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            examplePrompts.forEach { prompt ->
                SuggestionChip(
                    onClick = { onPromptClick(prompt) },
                    label = { Text(prompt) },
                    icon = {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                )
            }
        }
    }
}

//error
