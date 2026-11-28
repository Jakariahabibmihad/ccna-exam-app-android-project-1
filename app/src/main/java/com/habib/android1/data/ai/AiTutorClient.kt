package com.habib.android1.data.ai

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class Message(val role: String, val content: String)

@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<Message>,
    val stream: Boolean = true
)

@Serializable
data class ChatResponseChunk(val choices: List<Choice>?)

@Serializable
data class Choice(val delta: Delta?)

@Serializable
data class Delta(val content: String?)

@Singleton
class AiTutorClient @Inject constructor() {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    fun streamChat(
        baseUrl: String,
        model: String,
        apiKey: String,
        history: List<Message>
    ): Flow<String> = flow {
        val trimmedModel = model.trim()
        val finalModel = if (trimmedModel.startsWith("qwen3") && !trimmedModel.endsWith("/no_think")) {
            "$trimmedModel/no_think"
        } else {
            trimmedModel
        }

        val systemPrompt = Message(
            role = "system",
            content = "You are a patient, expert CCNA 200-301 v2.0 instructor. Provide clear explanations, Cisco IOS code snippets with comments, and emphasize troubleshooting and root-cause diagnostic methods. Keep answers structured and professional."
        )

        val recentMessages = history.takeLast(12)
        val messages = listOf(systemPrompt) + recentMessages

        val chatReq = ChatRequest(model = finalModel, messages = messages, stream = true)
        val bodyString = json.encodeToString(ChatRequest.serializer(), chatReq)

        val url = if (baseUrl.endsWith("/")) "${baseUrl}chat/completions" else "$baseUrl/chat/completions"

        val requestBuilder = Request.Builder()
            .url(url)
            .post(bodyString.toRequestBody("application/json; charset=utf-8".toMediaType()))

        if (apiKey.isNotBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $apiKey")
        }

        try {
            val response = client.newCall(requestBuilder.build()).execute()
            if (!response.isSuccessful) {
                val errorMsg = when (response.code) {
                    401 -> "Error 401: Unauthorized. Please check your API key."
                    404 -> "Error 404: Endpoint not found. Check your Base URL."
                    429 -> "Error 429: Rate limit exceeded. Try again later."
                    else -> "Server error code: ${response.code}"
                }
                emit(errorMsg)
                return@flow
            }

            val body = response.body
            if (body == null) {
                emit("Error: Empty response body from AI server.")
                return@flow
            }

            val reader = BufferedReader(InputStreamReader(body.byteStream()))
            var inThinkTag = false
            var buffer = ""

            var line = reader.readLine()
            while (line != null) {
                if (line.startsWith("data: ")) {
                    val data = line.removePrefix("data: ").trim()
                    if (data == "[DONE]") break
                    try {
                        val chunk = json.decodeFromString(ChatResponseChunk.serializer(), data)
                        val deltaContent = chunk.choices?.firstOrNull()?.delta?.content ?: ""
                        if (deltaContent.isNotEmpty()) {
                            buffer += deltaContent
                            while (true) {
                                if (!inThinkTag) {
                                    val startIdx = buffer.indexOf("<think>")
                                    if (startIdx != -1) {
                                        emit(buffer.substring(0, startIdx))
                                        buffer = buffer.substring(startIdx + 7)
                                        inThinkTag = true
                                    } else {
                                        if (buffer.length > 10) {
                                            val emitLen = buffer.length - 7
                                            emit(buffer.substring(0, emitLen))
                                            buffer = buffer.substring(emitLen)
                                        }
                                        break
                                    }
                                } else {
                                    val endIdx = buffer.indexOf("</think>")
                                    if (endIdx != -1) {
                                        buffer = buffer.substring(endIdx + 8)
                                        inThinkTag = false
                                    } else {
                                        buffer = ""
                                        break
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                    }
                }
                line = reader.readLine()
            }
            if (buffer.isNotEmpty() && !inThinkTag) {
                emit(buffer)
            }
        } catch (e: java.net.SocketTimeoutException) {
            emit("Error: Connection timeout. The AI server took too long to respond.")
        } catch (e: java.io.IOException) {
            emit("Error: Unable to reach AI server (${e.localizedMessage}). Please check your Base URL and network connection.")
        } catch (e: Exception) {
            emit("Error: ${e.localizedMessage ?: "Unknown error occurred."}")
        }
    }
}
