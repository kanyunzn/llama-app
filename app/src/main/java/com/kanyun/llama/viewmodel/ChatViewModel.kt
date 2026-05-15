package com.kanyun.llama.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kanyun.llama.data.AppSettings
import com.kanyun.llama.network.ChatMessage
import com.kanyun.llama.network.LlamaApiClient
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed class Conversation {
    abstract val id: String
    abstract val title: String
    abstract val messages: List<ChatMessage>
    abstract val model: String
}

data class ConversationState(
    val id: String,
    val title: String = "新对话",
    val messages: List<ChatMessage> = listOf(ChatMessage("system", "")),
    val model: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val streamingContent: String = ""
)

class ChatViewModel : ViewModel() {
    private var settings: AppSettings? = null
    private var apiClient: LlamaApiClient? = null
    
    val conversations = mutableStateListOf<ConversationState>()
    val currentConversationId = mutableStateOf<String?>(null)
    val models = mutableStateOf<List<String>>(emptyList())
    val selectedModel = mutableStateOf("")
    val showSidebar = mutableStateOf(false)

    fun init(settings: AppSettings) {
        this.settings = settings
        viewModelScope.launch {
            val url = settings.serverUrl.first()
            if (url.isNotEmpty()) {
                apiClient = LlamaApiClient(url)
                loadModels()
                newConversation()
            }
        }
    }

    private fun loadModels() {
        apiClient?.getModels { result ->
            result.onSuccess { modelList ->
                models.value = modelList.map { it.id }
                if (modelList.isNotEmpty() && selectedModel.value.isEmpty()) {
                    selectedModel.value = modelList.first().id
                    viewModelScope.launch {
                        settings?.saveLastModel(modelList.first().id)
                    }
                }
            }
        }
    }

    fun newConversation() {
        val conv = ConversationState(
            id = java.util.UUID.randomUUID().toString(),
            title = "新对话"
        )
        conversations.add(0, conv)
        currentConversationId.value = conv.id
    }

    fun selectConversation(id: String) {
        currentConversationId.value = id
    }

    private fun getCurrentConversation(): ConversationState? {
        return conversations.find { it.id == currentConversationId.value }
    }

    fun sendMessage(content: String) {
        val conv = getCurrentConversation() ?: return
        val idx = conversations.indexOf(conv)
        if (idx == -1) return

        if (content.isBlank()) return

        val userMsg = ChatMessage("user", content.trim())
        val updatedMessages = conv.messages + userMsg

        // Update conversation title from first user message
        val title = if (conv.messages.size <= 1 && updatedMessages.count { it.role == "user" } == 1) {
            content.take(30) + if (content.length > 30) "..." else ""
        } else conv.title

        conversations[idx] = conv.copy(
            messages = updatedMessages,
            isLoading = true,
            error = null,
            streamingContent = "",
            title = title
        )

        apiClient?.chat(
            model = selectedModel.value,
            messages = updatedMessages.filter { it.role != "system" },
            callback = { result ->
                val currentConv = getCurrentConversation()
                val currentIdx = conversations.indexOf(currentConv)
                if (currentIdx == -1) return@chat

                result.onSuccess { response ->
                    val assistantMsg = response.choices?.firstOrNull()?.message
                    if (assistantMsg != null) {
                        conversations[currentIdx] = conversations[currentIdx].copy(
                            messages = updatedMessages + assistantMsg,
                            isLoading = false,
                            streamingContent = ""
                        )
                    } else {
                        conversations[currentIdx] = conversations[currentIdx].copy(
                            isLoading = false,
                            streamingContent = ""
                        )
                    }
                }.onFailure { e ->
                    conversations[currentIdx] = conversations[currentIdx].copy(
                        isLoading = false,
                        error = e.message ?: "发送失败",
                        streamingContent = ""
                    )
                }
            }
        )
    }
}
