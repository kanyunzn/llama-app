package com.kanyun.llama.network

import com.google.gson.annotations.SerializedName
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

data class ChatMessage(
    val role: String,
    val content: String
)

data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    @SerializedName("max_tokens") val maxTokens: Int = 2048,
    val stream: Boolean = false
)

data class ChatChoice(
    val index: Int,
    val message: ChatMessage,
    @SerializedName("finish_reason") val finishReason: String? = null
)

data class ChatUsage(
    @SerializedName("completion_tokens") val completionTokens: Int = 0,
    @SerializedName("prompt_tokens") val promptTokens: Int = 0,
    @SerializedName("total_tokens") val totalTokens: Int = 0
)

data class ChatTimings(
    @SerializedName("predicted_per_second") val tokensPerSec: Double = 0.0,
    @SerializedName("prompt_per_second") val promptTokensPerSec: Double = 0.0,
    @SerializedName("predicted_ms") val predictedMs: Double = 0.0,
    @SerializedName("prompt_ms") val promptMs: Double = 0.0
)

data class ChatResponse(
    val id: String? = null,
    val model: String? = null,
    val choices: List<ChatChoice>? = null,
    val usage: ChatUsage? = null,
    val timings: ChatTimings? = null,
    val error: LlamaError? = null
)

data class LlamaError(
    val message: String,
    val type: String = ""
)

data class ModelInfo(
    val id: String,
    @SerializedName("object") val obj: String = ""
)

data class ModelsResponse(
    val data: List<ModelInfo>? = null
)

class LlamaApiClient(private val baseUrl: String) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val JSON = "application/json; charset=utf-8".toMediaType()
    private val gson = com.google.gson.Gson()

    interface ConnectionCallback {
        fun onSuccess()
        fun onError(message: String)
    }

    fun testConnection(callback: ConnectionCallback) {
        val request = Request.Builder()
            .url("$baseUrl/v1/models")
            .header("Content-Type", "application/json")
            .get()
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                callback.onError("连接失败: ${e.message}")
            }
            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                if (response.isSuccessful) {
                    callback.onSuccess()
                } else {
                    callback.onError("服务器返回 ${response.code}")
                }
            }
        })
    }

    fun chat(
        model: String,
        messages: List<ChatMessage>,
        maxTokens: Int = 2048,
        callback: (Result<ChatResponse>) -> Unit
    ) {
        val body = ChatRequest(
            model = model,
            messages = messages,
            maxTokens = maxTokens,
            stream = false
        )

        val request = Request.Builder()
            .url("$baseUrl/v1/chat/completions")
            .header("Content-Type", "application/json")
            .post(gson.toJson(body).toRequestBody(JSON))
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                callback(Result.failure(e))
            }
            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                try {
                    val text = response.body?.string() ?: ""
                    if (response.isSuccessful) {
                        val chatResponse = gson.fromJson(text, ChatResponse::class.java)
                        callback(Result.success(chatResponse))
                    } else {
                        val error = try {
                            gson.fromJson(text, ChatResponse::class.java)
                        } catch (e: Exception) {
                            ChatResponse(error = LlamaError(message = "HTTP ${response.code}"))
                        }
                        callback(Result.failure(IOException(error.error?.message ?: "请求失败")))
                    }
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            }
        })
    }

    fun getModels(callback: (Result<List<ModelInfo>>) -> Unit) {
        val request = Request.Builder()
            .url("$baseUrl/v1/models")
            .header("Content-Type", "application/json")
            .get()
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                callback(Result.failure(e))
            }
            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                try {
                    val text = response.body?.string() ?: ""
                    val modelsResponse = gson.fromJson(text, ModelsResponse::class.java)
                    callback(Result.success(modelsResponse.data ?: emptyList()))
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            }
        })
    }
}
