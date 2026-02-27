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


import kotlinx.coroutines.flow.first
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pennywiseai.tracker.BuildConfig
import com.pennywiseai.tracker.data.database.entity.ChatMessage
import com.pennywiseai.tracker.data.model.ChatContext
import com.pennywiseai.tracker.data.repository.AiContextRepository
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
import com.pennywiseai.tracker.data.repository.ModelRepository

// ─── CONSTANTS ────────────────────────────────────────────────────────────────
// Key is read from BuildConfig — see setup instructions at bottom of this file
private val OPENAI_API_KEY: String get() = BuildConfig.OPENAI_API_KEY

private const val OPENAI_MODEL      = "gpt-4o-mini"
private const val MAX_REPLY_TOKENS  = 300
private const val MAX_HISTORY_PAIRS = 6

private const val SYSTEM_PROMPT = """You are MoneyyMantra, a friendly personal finance assistant.
For greetings, casual conversation or general questions, respond naturally and warmly.
For financial questions, answer ONLY from the USER FINANCIAL DATA section below.
Do NOT invent numbers or transactions that are not in the data.
If financial data is insufficient for a specific question, say "I don't have enough data for that."
Keep replies under 80 words. No markdown. No bullet lists unless asked."""

// ─────────────────────────────────────────────────────────────────────────────

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val chatContextRepository: AiContextRepository,
    private val modelRepository: ModelRepository
) : ViewModel() {

    // ─── UI state ─────────────────────────────────────────────────────────────

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    val modelState: StateFlow<ModelState> = modelRepository.modelState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ModelState.NOT_DOWNLOADED
        )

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

    /** True = last input came from mic; AI reply will be auto-spoken */
    private val _voiceModeActive = MutableStateFlow(false)
    val voiceModeActive: StateFlow<Boolean> = _voiceModeActive.asStateFlow()

    /**
     * Carries the latest reply text that needs to be spoken by TTS.
     * ChatScreen speaks it then calls onPendingTtsConsumed() to clear it.
     */
    private val _pendingTtsText = MutableStateFlow("")
    val pendingTtsText: StateFlow<String> = _pendingTtsText.asStateFlow()

    // ─── Financial context ────────────────────────────────────────────────────

    private var _financialContext: String = ""

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val currentState = modelRepository.modelState.first()
            if (currentState != ModelState.DOWNLOADING) {
                val isDownloaded = modelRepository.isModelDownloaded()
                withContext(Dispatchers.Main) {
                    modelRepository.updateModelState(
                        if (isDownloaded) ModelState.READY else ModelState.NOT_DOWNLOADED
                    )
                }
            }
        }
        loadFinancialContext()
    }
    /** Auto-loads the user's transaction data from the repository on startup */
    private fun loadFinancialContext() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val ctx: ChatContext = chatContextRepository.getChatContext()
                _financialContext = formatContext(ctx)
                Log.d("ChatViewModel", "Context loaded: ${_financialContext.length} chars")
            } catch (e: Exception) {
                Log.e("ChatViewModel", "Context load failed", e)
            }
        }
    }

    /** Compact plain-text version of ChatContext for the system prompt */
    private fun formatContext(ctx: ChatContext): String = buildString {
        appendLine("Today: ${ctx.currentDate}")
        appendLine("This month — Income: ${ctx.monthSummary.totalIncome}, Expenses: ${ctx.monthSummary.totalExpense}, Transactions: ${ctx.monthSummary.transactionCount}")
        appendLine("Daily avg spend: ${ctx.quickStats.avgDailySpending}")
        ctx.quickStats.largestExpenseThisMonth?.let {
            appendLine("Biggest expense: ${it.merchantName} ${it.amount}")
        }
        if (!ctx.quickStats.mostFrequentMerchant.isNullOrBlank()) {
            appendLine("Most visited: ${ctx.quickStats.mostFrequentMerchant} (${ctx.quickStats.mostFrequentMerchantCount}x)")
        }
        if (ctx.topCategories.isNotEmpty()) {
            appendLine("Top categories: ${ctx.topCategories.joinToString { "${it.category} ${it.amount} (${it.percentage.toInt()}%)" }}")
        }
        if (ctx.recentTransactions.isNotEmpty()) {
            appendLine("Recent transactions:")
            ctx.recentTransactions.take(15).forEach {
                appendLine("  ${it.merchantName} ${it.amount} [${it.category}] ${it.daysAgo}d ago")
            }
        }
        if (ctx.activeSubscriptions.isNotEmpty()) {
            appendLine("Subscriptions: ${ctx.activeSubscriptions.joinToString { "${it.merchantName} ${it.amount}" }}")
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

    /**
     * @param fromVoice  pass true when called from onVoiceResult()
     *                   so the AI reply is automatically spoken back
     */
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

                // If user spoke their question, speak the answer back
                if (_voiceModeActive.value) {
                    _pendingTtsText.value = reply
                }
            } catch (e: Exception) {
                Log.e("ChatViewModel", "OpenAI: ${e.javaClass.simpleName} — ${e.message}", e)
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
        arr.put(JSONObject().apply {
            put("role", "system")
            put("content", buildSystemContent())
        })
        _messages.value
            .dropLast(1)
            .takeLast(MAX_HISTORY_PAIRS * 2)
            .forEach { msg ->
                arr.put(JSONObject().apply {
                    put("role", if (msg.isUser) "user" else "assistant")
                    put("content", msg.message)
                })
            }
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
            "$SYSTEM_PROMPT\n\nNo financial data available yet."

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
            val errMsg = runCatching {
                JSONObject(responseBody).getJSONObject("error").getString("message")
            }.getOrDefault("HTTP ${response.code}")
            throw Exception(errMsg)
        }

        return JSONObject(responseBody)
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
            .trim()
    }

    private fun friendlyError(raw: String?): String = when {
        raw == null                             -> "Something went wrong. Please try again."
        raw.contains("401")                     -> "Invalid API key. Check your OpenAI key."
        raw.contains("429")                     -> "Too many requests. Wait a moment and retry."
        raw.contains("insufficient_quota")      -> "OpenAI quota exceeded. Check your plan."
        raw.contains("context_length_exceeded") -> "Chat is too long. Please clear and start fresh."
        else                                    -> raw
    }

    // ─── Voice callbacks ──────────────────────────────────────────────────────

    fun onVoiceListeningStarted() { _isListening.value = true }
    fun onVoiceListeningStopped() { _isListening.value = false }

    /** Voice recognised → send with fromVoice=true so reply is auto-spoken */
    fun onVoiceResult(text: String) {
        _isListening.value = false
        if (text.isNotBlank()) sendMessage(text, fromVoice = true)
    }

    fun onTtsSpeakingStarted(messageId: Long) { _speakingMessageId.value = messageId }

    fun onTtsSpeakingStopped() {
        _speakingMessageId.value = 0L
        // After speaking the reply, re-activate listening (continuous voice loop)
        if (_voiceModeActive.value) {
            _isListening.value = true
        }
    }

    /** ChatScreen calls this after consuming pendingTtsText */
    fun onPendingTtsConsumed() { _pendingTtsText.value = "" }

    /** Stop voice mode (mic button tap while in voice mode) */
    fun stopVoiceMode() {
        _voiceModeActive.value = false
        _isListening.value = false
    }

    // ─── Misc ─────────────────────────────────────────────────────────────────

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