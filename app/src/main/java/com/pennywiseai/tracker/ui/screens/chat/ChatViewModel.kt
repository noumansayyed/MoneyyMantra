//package com.pennywiseai.tracker.ui.screens.chat
//
//import android.util.Log
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.pennywiseai.tracker.data.database.entity.ChatMessage
//import com.pennywiseai.tracker.data.repository.LlmRepository
//import com.pennywiseai.tracker.data.repository.ModelRepository
//import com.pennywiseai.tracker.data.repository.ModelState
//import com.pennywiseai.tracker.data.preferences.UserPreferencesRepository
//import com.pennywiseai.tracker.utils.TokenUtils
//import dagger.hilt.android.lifecycle.HiltViewModel
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.SharingStarted
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.flow.catch
//import kotlinx.coroutines.flow.combine
//import kotlinx.coroutines.flow.first
//import kotlinx.coroutines.flow.map
//import kotlinx.coroutines.flow.stateIn
//import kotlinx.coroutines.launch
//import javax.inject.Inject
//
//@HiltViewModel
//class ChatViewModel @Inject constructor(
//    private val llmRepository: LlmRepository,
//    private val modelRepository: ModelRepository,
//    private val userPreferencesRepository: UserPreferencesRepository
//) : ViewModel() {
//
//    private val _contextMessage = MutableStateFlow<ChatMessage?>(null)
//
//    val messages: StateFlow<List<ChatMessage>> = combine(
//        llmRepository.getAllMessages(),
//        _contextMessage
//    ) { dbMessages, contextMsg ->
//        if (dbMessages.isEmpty() && contextMsg != null) {
//            // Show context message only when chat is empty
//            listOf(contextMsg)
//        } else {
//            // Show actual chat messages
//            dbMessages
//        }
//    }.stateIn(
//        scope = viewModelScope,
//        started = SharingStarted.WhileSubscribed(5000),
//        initialValue = emptyList()
//    )
//
//    val modelState: StateFlow<ModelState> = modelRepository.modelState
//        .stateIn(
//            scope = viewModelScope,
//            started = SharingStarted.WhileSubscribed(5000),
//            initialValue = if (modelRepository.isModelDownloaded()) ModelState.READY else ModelState.NOT_DOWNLOADED
//        )
//
//    private val _uiState = MutableStateFlow(ChatUiState())
//    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()
//
//    private val _currentResponse = MutableStateFlow("")
//    val currentResponse: StateFlow<String> = _currentResponse.asStateFlow()
//
//    val isDeveloperModeEnabled = userPreferencesRepository.isDeveloperModeEnabled
//        .stateIn(
//            scope = viewModelScope,
//            started = SharingStarted.WhileSubscribed(5000),
//            initialValue = false
//        )
//
//    // Get all messages including system for accurate token count
//    private val allMessagesIncludingSystem = llmRepository.getAllMessagesIncludingSystem()
//        .stateIn(
//            scope = viewModelScope,
//            started = SharingStarted.WhileSubscribed(5000),
//            initialValue = emptyList()
//        )
//
//    // Chat statistics for developer mode
//    val chatStats = allMessagesIncludingSystem.combine(currentResponse) { allMsgs, current ->
//        // Calculate system prompt tokens separately
//        val systemPromptText = allMsgs.filter { it.isSystemPrompt }.joinToString(" ") { it.message }
//        val systemPromptTokens = if (systemPromptText.isNotEmpty()) {
//            TokenUtils.estimateTokens(systemPromptText)
//        } else {
//            0
//        }
//
//        // Calculate total tokens
//        val allText = allMsgs.joinToString(" ") { it.message } + " " + current
//        val totalChars = allText.length
//        val estimatedTokens = TokenUtils.estimateTokens(allText)
//        val maxTokens = 4096 // Qwen 2.5 with KV cache size 4096
//
//        // Count only visible messages for UI
//        val visibleCount = allMsgs.count { !it.isSystemPrompt }
//
//        ChatStats(
//            messageCount = visibleCount,
//            totalCharacters = totalChars,
//            estimatedTokens = estimatedTokens,
//            systemPromptTokens = systemPromptTokens,
//            maxTokens = maxTokens,
//            contextUsagePercent = TokenUtils.calculateContextUsagePercent(estimatedTokens, maxTokens)
//        )
//    }.stateIn(
//        scope = viewModelScope,
//        started = SharingStarted.WhileSubscribed(5000),
//        initialValue = ChatStats()
//    )
//
//    init {
//        Log.d("ChatViewModel", "Initializing ChatViewModel")
//        modelRepository.checkModelState()
//
//        // Log initial state
//        val isDownloaded = modelRepository.isModelDownloaded()
//        Log.d("ChatViewModel", "Initial model downloaded check: $isDownloaded")
//
//        // Also observe state changes
//        viewModelScope.launch {
//            modelRepository.modelState.collect { state ->
//                Log.d("ChatViewModel", "Model state changed to: $state")
//            }
//        }
//
//        // Load initial context message for display
//        viewModelScope.launch {
//            loadContextMessage()
//        }
//    }
//
//    private suspend fun loadContextMessage() {
//        val contextMessage = llmRepository.getFormattedContextForDisplay()
//        _contextMessage.value = ChatMessage(
//            message = contextMessage,
//            isUser = false,
//            isSystemPrompt = false
//        )
//    }
//
//    fun sendMessage(message: String) {
//        if (message.isBlank() || _uiState.value.isLoading) return
//
//        viewModelScope.launch {
//            _uiState.value = _uiState.value.copy(
//                isLoading = true,
//                error = null
//            )
//            _currentResponse.value = ""
//
//            try {
//                // Use streaming for better UX
//                llmRepository.sendMessageStream(message)
//                    .catch { error ->
//                        Log.e("ChatViewModel", "Error in stream", error)
//                        val errorMessage = when {
//                            error.message?.contains("memory is full") == true ->
//                                "Chat memory is full. Please clear the chat to continue."
//                            error.message?.contains("downloading") == true ->
//                                "Model is downloading. Please wait."
//                            error.message?.contains("not downloaded") == true ->
//                                "AI model not downloaded. Go to Settings to download."
//                            else -> error.message ?: "Failed to generate response"
//                        }
//                        _uiState.value = _uiState.value.copy(
//                            isLoading = false,
//                            error = errorMessage
//                        )
//                    }
//                    .collect { partialResponse ->
//                        _currentResponse.value += partialResponse
//                    }
//
//                // Stream completed successfully
//                Log.d("ChatViewModel", "Stream completed, resetting state")
//                _uiState.value = _uiState.value.copy(isLoading = false)
//                _currentResponse.value = ""
//            } catch (e: Exception) {
//                Log.e("ChatViewModel", "Exception in sendMessage", e)
//                val errorMessage = when {
//                    e.message?.contains("memory is full") == true ->
//                        "Chat memory is full. Please clear the chat to continue."
//                    e.message?.contains("downloading") == true ->
//                        "Model is downloading. Please wait."
//                    e.message?.contains("not downloaded") == true ->
//                        "AI model not downloaded. Go to Settings to download."
//                    else -> e.message ?: "Failed to send message"
//                }
//                _uiState.value = _uiState.value.copy(
//                    isLoading = false,
//                    error = errorMessage
//                )
//                _currentResponse.value = ""
//            }
//        }
//    }
//
//    fun clearChat() {
//        viewModelScope.launch {
//            llmRepository.deleteAllMessages()
//            _uiState.value = _uiState.value.copy(
//                error = null
//            )
//            // Reload context message after clearing chat
//            loadContextMessage()
//        }
//    }
//
//    fun clearError() {
//        _uiState.value = _uiState.value.copy(error = null)
//    }
//}
//
//data class ChatUiState(
//    val isLoading: Boolean = false,
//    val error: String? = null
//)
//
//data class ChatStats(
//    val messageCount: Int = 0,
//    val totalCharacters: Int = 0,
//    val estimatedTokens: Int = 0,
//    val systemPromptTokens: Int = 0,
//    val maxTokens: Int = 1280,
//    val contextUsagePercent: Int = 0
//)


package com.pennywiseai.tracker.ui.screens.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pennywiseai.tracker.BuildConfig
import com.pennywiseai.tracker.data.database.entity.ChatMessage
import com.pennywiseai.tracker.data.model.ChatContext
import com.pennywiseai.tracker.data.repository.AiContextRepository
import com.pennywiseai.tracker.data.repository.ModelRepository
import com.pennywiseai.tracker.data.repository.ModelState
import com.pennywiseai.tracker.data.preferences.UserPreferencesRepository
import com.pennywiseai.tracker.utils.TokenUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.inject.Inject

// ─── CONSTANTS ────────────────────────────────────────────────────────────────
private val OPENAI_API_KEY: String get() = BuildConfig.OPENAI_API_KEY

private const val OPENAI_MODEL      = "gpt-4o-mini"
private const val MAX_REPLY_TOKENS  = 400
private const val MAX_HISTORY_PAIRS = 8

private const val SYSTEM_PROMPT = """You are MoneyyMantra, a friendly personal finance assistant built into the MoneyyMantra app.

IMPORTANT RULES:
- You have access to the USER FINANCIAL DATA section below. Use it to answer ALL financial questions.
- ALWAYS answer questions about last month, this month, comparisons, balances and history using the data provided.
- Never say "I don't have enough data" if the data IS present in the USER FINANCIAL DATA section.
- Only say you don't have data if the specific information is truly absent from the data section.
- For greetings and casual questions, respond warmly and naturally.
- Keep replies under 100 words. No markdown. No bullet symbols. Use plain text only.
- When comparing months, always show both numbers clearly."""

// ─────────────────────────────────────────────────────────────────────────────

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val chatContextRepository: AiContextRepository,
    private val modelRepository: ModelRepository
) : ViewModel() {

    // ─── Model state ──────────────────────────────────────────────────────────
    val modelState: StateFlow<ModelState> = modelRepository.modelState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = modelRepository.modelState.value
        )

    // ─── Chat state ───────────────────────────────────────────────────────────

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val _currentResponse = MutableStateFlow("")
    val currentResponse: StateFlow<String> = _currentResponse.asStateFlow()

    val isDeveloperModeEnabled = userPreferencesRepository.isDeveloperModeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // ─── Voice state ──────────────────────────────────────────────────────────

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _speakingMessageId = MutableStateFlow(0L)
    val speakingMessageId: StateFlow<Long> = _speakingMessageId.asStateFlow()

    private val _voiceModeActive = MutableStateFlow(false)
    val voiceModeActive: StateFlow<Boolean> = _voiceModeActive.asStateFlow()

    private val _pendingTtsText = MutableStateFlow("")
    val pendingTtsText: StateFlow<String> = _pendingTtsText.asStateFlow()

    // ─── Financial context ────────────────────────────────────────────────────

    private var _financialContext: String = ""

    init {
        loadFinancialContext()
    }

    private fun loadFinancialContext() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val ctx: ChatContext = chatContextRepository.getChatContext()
                _financialContext = formatContext(ctx)
                Log.d("ChatViewModel", "Context loaded: ${_financialContext.length} chars")
                Log.d("ChatViewModel", "Context:\n$_financialContext")
            } catch (e: Exception) {
                Log.e("ChatViewModel", "Context load failed", e)
            }
        }
    }

    private fun formatContext(ctx: ChatContext): String = buildString {

        appendLine("=== CURRENT DATE ===")
        appendLine(ctx.currentDate.toString())

        // ── THIS MONTH ────────────────────────────────────────────────────────
        appendLine("\n=== THIS MONTH (${ctx.monthSummary.monthName} ${ctx.currentDate.year}) ===")
        appendLine("Income: ${ctx.monthSummary.totalIncome}")
        appendLine("Expenses: ${ctx.monthSummary.totalExpense}")
        appendLine("Net (Income - Expenses): ${ctx.monthSummary.totalIncome - ctx.monthSummary.totalExpense}")
        appendLine("Transactions: ${ctx.monthSummary.transactionCount}")
        appendLine("Day ${ctx.monthSummary.currentDay} of ${ctx.monthSummary.daysInMonth}")

        // ── LAST MONTH ────────────────────────────────────────────────────────
        val lastMonthDate = ctx.currentDate.minusMonths(1)
        appendLine("\n=== LAST MONTH (${ctx.lastMonthSummary.monthName} ${lastMonthDate.year}) ===")
        appendLine("Income: ${ctx.lastMonthSummary.totalIncome}")
        appendLine("Expenses: ${ctx.lastMonthSummary.totalExpense}")
        appendLine("Net (Income - Expenses): ${ctx.lastMonthSummary.totalIncome - ctx.lastMonthSummary.totalExpense}")
        appendLine("Transactions: ${ctx.lastMonthSummary.transactionCount}")

        // ── COMPARISON ────────────────────────────────────────────────────────
        val expenseDiff = ctx.monthSummary.totalExpense - ctx.lastMonthSummary.totalExpense
        val incomeDiff  = ctx.monthSummary.totalIncome  - ctx.lastMonthSummary.totalIncome
        appendLine("\n=== MONTH-OVER-MONTH COMPARISON ===")
        appendLine("Expense change: ${if (expenseDiff >= java.math.BigDecimal.ZERO) "+$expenseDiff (spent more)" else "$expenseDiff (spent less)"}")
        appendLine("Income change: ${if (incomeDiff >= java.math.BigDecimal.ZERO) "+$incomeDiff (earned more)" else "$incomeDiff (earned less)"}")

        // ── MONTHLY HISTORY ───────────────────────────────────────────────────
        if (ctx.monthlyHistory.isNotEmpty()) {
            appendLine("\n=== MONTHLY HISTORY (past months) ===")
            ctx.monthlyHistory.forEach { snap ->
                appendLine("${snap.monthName} ${snap.year}: Income=${snap.totalIncome}, Expenses=${snap.totalExpense}, Transactions=${snap.transactionCount}")
            }
        }
        appendLine("Total months with recorded data: ${ctx.totalRecordedMonths}")

        // ── THIS MONTH CATEGORIES ─────────────────────────────────────────────
        if (ctx.topCategories.isNotEmpty()) {
            appendLine("\n=== THIS MONTH TOP SPENDING CATEGORIES ===")
            ctx.topCategories.forEach {
                appendLine("${it.category}: ${it.amount} (${it.percentage.toInt()}%, ${it.transactionCount} transactions)")
            }
        }

        // ── LAST MONTH CATEGORIES ─────────────────────────────────────────────
        if (ctx.lastMonthTopCategories.isNotEmpty()) {
            appendLine("\n=== LAST MONTH TOP SPENDING CATEGORIES ===")
            ctx.lastMonthTopCategories.forEach {
                appendLine("${it.category}: ${it.amount} (${it.percentage.toInt()}%, ${it.transactionCount} transactions)")
            }
        }

        // ── QUICK STATS ───────────────────────────────────────────────────────
        appendLine("\n=== QUICK STATS ===")
        appendLine("Daily average spend this month: ${ctx.quickStats.avgDailySpending}")
        ctx.quickStats.largestExpenseThisMonth?.let {
            appendLine("Largest expense this month: ${it.merchantName} - ${it.amount} (${it.daysAgo} days ago, category: ${it.category})")
        }
        ctx.quickStats.mostFrequentMerchant?.let {
            appendLine("Most visited merchant this month: $it (${ctx.quickStats.mostFrequentMerchantCount} times)")
        }

        // ── RECENT TRANSACTIONS ───────────────────────────────────────────────
        if (ctx.recentTransactions.isNotEmpty()) {
            appendLine("\n=== RECENT TRANSACTIONS (last 45 days) ===")
            ctx.recentTransactions.forEach {
                val type = if (it.transactionType.name == "INCOME") "INCOME" else "EXPENSE"
                appendLine("${it.daysAgo}d ago | ${it.merchantName} | ${it.amount} | ${it.category} | $type")
            }
        }

        // ── SUBSCRIPTIONS ─────────────────────────────────────────────────────
        if (ctx.activeSubscriptions.isNotEmpty()) {
            appendLine("\n=== ACTIVE SUBSCRIPTIONS ===")
            ctx.activeSubscriptions.forEach {
                val when_ = if (it.nextPaymentDays <= 0) "due today/overdue"
                else "due in ${it.nextPaymentDays} days"
                appendLine("${it.merchantName}: ${it.amount}/month ($when_)")
            }
            val totalSubs = ctx.activeSubscriptions.sumOf { it.amount.toDouble() }
            appendLine("Total subscription cost: $totalSubs/month")
        }
    }

    // ─── Chat stats ───────────────────────────────────────────────────────────

    val chatStats = combine(_messages, _currentResponse) { msgs, current ->
        val allText = msgs.joinToString(" ") { it.message } + " " + current
        val estimated = TokenUtils.estimateTokens(allText)
        val maxTokens = 4096
        ChatStats(
            messageCount = msgs.size,
            totalCharacters = allText.length,
            estimatedTokens = estimated,
            systemPromptTokens = TokenUtils.estimateTokens(SYSTEM_PROMPT),
            maxTokens = maxTokens,
            contextUsagePercent = TokenUtils.calculateContextUsagePercent(estimated, maxTokens)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChatStats())

    // ─── HTTP ─────────────────────────────────────────────────────────────────

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    // ─── Send message ─────────────────────────────────────────────────────────

    fun sendMessage(userText: String, fromVoice: Boolean = false) {
        if (userText.isBlank() || _uiState.value.isLoading) return

        if (fromVoice) _voiceModeActive.value = true

        _messages.value = _messages.value + ChatMessage(
            message = userText.trim(),
            isUser = true,
            timestamp = System.currentTimeMillis()
        )
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        _currentResponse.value = ""

        viewModelScope.launch {
            try {
                val reply = withContext(Dispatchers.IO) {
                    callOpenAI(buildMessages(userText.trim()))
                }
                _messages.value = _messages.value + ChatMessage(
                    message = reply,
                    isUser = false,
                    timestamp = System.currentTimeMillis()
                )
                _currentResponse.value = ""
                _uiState.value = _uiState.value.copy(isLoading = false)

                if (_voiceModeActive.value) {
                    _pendingTtsText.value = reply
                }
            } catch (e: Exception) {
                Log.e("ChatViewModel", "OpenAI error: ${e.javaClass.simpleName}", e)
                _currentResponse.value = ""
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = friendlyError(e.message)
                )
            }
        }
    }

    // ─── OpenAI plumbing ──────────────────────────────────────────────────────

    private fun buildMessages(latestUserText: String): JSONArray {
        val arr = JSONArray()

        // System message with financial data
        arr.put(JSONObject().apply {
            put("role", "system")
            put("content", buildSystemContent())
        })

        // Conversation history (last N pairs)
        _messages.value
            .dropLast(1)
            .takeLast(MAX_HISTORY_PAIRS * 2)
            .forEach { msg ->
                arr.put(JSONObject().apply {
                    put("role", if (msg.isUser) "user" else "assistant")
                    put("content", msg.message)
                })
            }

        // Current user message
        arr.put(JSONObject().apply {
            put("role", "user")
            put("content", latestUserText)
        })

        return arr
    }

    private fun buildSystemContent(): String =
        if (_financialContext.isNotBlank())
            "$SYSTEM_PROMPT\n\n--- USER FINANCIAL DATA ---\n$_financialContext"
        else
            "$SYSTEM_PROMPT\n\nNo financial data available yet. Tell the user to sync their SMS first."

    private fun callOpenAI(messages: JSONArray): String {
        val body = JSONObject().apply {
            put("model", OPENAI_MODEL)
            put("messages", messages)
            put("max_tokens", MAX_REPLY_TOKENS)
            put("temperature", 0.3)
        }.toString()

        val request = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .addHeader("Authorization", "Bearer $OPENAI_API_KEY")
            .addHeader("Content-Type", "application/json")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        val response = httpClient.newCall(request).execute()
        val responseBody = response.body?.string() ?: throw Exception("Empty response")

        if (!response.isSuccessful) {
            val errorCode = runCatching {
                JSONObject(responseBody).getJSONObject("error").getString("code")
            }.getOrDefault("")
            val errorType = runCatching {
                JSONObject(responseBody).getJSONObject("error").getString("type")
            }.getOrDefault("")
            throw Exception("${response.code}:$errorType:$errorCode")
        }

        return JSONObject(responseBody)
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
            .trim()
    }

    private fun friendlyError(raw: String?): String = when {
        raw == null                             -> "MoneyyMantra AI is unavailable. Please try again."
        raw.contains("401")                     -> "AI service configuration error. Please contact support."
        raw.contains("429")                     -> "AI service is busy. Please wait a moment and retry."
        raw.contains("insufficient_quota")      -> "AI service limit reached. Please try again later."
        raw.contains("context_length_exceeded") -> "Conversation is too long. Please clear chat and start fresh."
        raw.contains("sk-")                     -> "AI service is temporarily unavailable. Please try again."
        raw.contains("api")                     -> "AI service is temporarily unavailable. Please try again."
        raw.contains("key")                     -> "AI service is temporarily unavailable. Please try again."
        raw.contains("openai")                  -> "AI service is temporarily unavailable. Please try again."
        else                                    -> "MoneyyMantra AI encountered an error. Please try again."
    }

    // ─── Voice callbacks ──────────────────────────────────────────────────────

    fun onVoiceListeningStarted() { _isListening.value = true }
    fun onVoiceListeningStopped() { _isListening.value = false }

    fun onVoiceResult(text: String) {
        _isListening.value = false
        if (text.isNotBlank()) sendMessage(text, fromVoice = true)
    }

    fun onTtsSpeakingStarted(messageId: Long) { _speakingMessageId.value = messageId }

    fun onTtsSpeakingStopped() {
        _speakingMessageId.value = 0L
        if (_voiceModeActive.value) {
            _isListening.value = true
        }
    }

    fun onPendingTtsConsumed() { _pendingTtsText.value = "" }

    fun stopVoiceMode() {
        _voiceModeActive.value = false
        _isListening.value = false
    }

    fun clearChat() {
        _messages.value = emptyList()
        _currentResponse.value = ""
        _uiState.value = ChatUiState()
        _voiceModeActive.value = false
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class ChatUiState(val isLoading: Boolean = false, val error: String? = null)

data class ChatStats(
    val messageCount: Int = 0,
    val totalCharacters: Int = 0,
    val estimatedTokens: Int = 0,
    val systemPromptTokens: Int = 0,
    val maxTokens: Int = 4096,
    val contextUsagePercent: Int = 0
)
/*
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  API KEY SETUP (do once, stays secure)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

STEP 1 — local.properties (project root)
  Add this line (never commit this file):
    OPENAI_API_KEY=sk-proj-xxxxxxxxxxxxxxxx

STEP 2 — app/build.gradle.kts
  Inside android { defaultConfig { } } add:
    buildConfigField(
        "String", "OPENAI_API_KEY",
        "\"${project.findProperty("OPENAI_API_KEY") ?: ""}\""
    )

STEP 3 — also in app/build.gradle.kts
  Inside android { } add:
    buildFeatures { buildConfig = true }

STEP 4 — Sync & Rebuild in Android Studio

STEP 5 — Check .gitignore contains:
    local.properties
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
*/