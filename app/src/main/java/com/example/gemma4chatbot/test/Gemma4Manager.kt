package com.example.gemma4chatbot.test

import android.content.Context
import android.util.Log
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class Gemma4Manager(val context: Context) {
    private var engine: Engine? = null
    private var conversation: Conversation? = null
    private val modelFile = File(context.filesDir, "gemma-4-E2B-it.litertlm")

    suspend fun initialize() {
        if (conversation != null) return

        // Copy model from assets to internal storage if not already there
        if (!modelFile.exists()) {
            withContext(Dispatchers.IO) {
                context.assets.open("gemma-4-E2B-it.litertlm").use { input ->
                    modelFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
        }

        if (engine == null) {
            val availableCores = Runtime.getRuntime().availableProcessors()
            val threadsToUse = (availableCores - 1).coerceAtLeast(1)
            Log.d("Gemma4Backend", "Using $threadsToUse CPU threads out of $availableCores cores")

            // Removed NPU — no dispatch library on this device
            val backendsToTry = listOf(
                Backend.GPU(),
                Backend.CPU(numOfThreads = threadsToUse)
            )

            var lastError: Exception? = null
            for (backend in backendsToTry) {
                try {
                    val config = EngineConfig(
                        modelPath = modelFile.absolutePath,
                        backend = backend,
                        cacheDir = context.cacheDir.absolutePath
                    )
                    val newEngine = Engine(config)
                    newEngine.initialize()
                    engine = newEngine
                    Log.d("Gemma4Backend", "Success with: $backend")
                    break
                } catch (e: Exception) {
                    Log.e("Gemma4Backend", "Failed with $backend: ${e.message}")
                    lastError = e
                }
            }

            if (engine == null) {
                throw lastError ?: Exception("All backends failed")
            }
        }

        if (conversation == null) {
            conversation = engine!!.createConversation()
        }
    }

    fun reply(prompt: String): String {
        val currentConversation = conversation ?: error("Not initialized")
        return currentConversation.sendMessage(prompt).toString()
    }

    fun close() {
        conversation?.close()
        conversation = null
        engine?.close()
        engine = null
    }
}