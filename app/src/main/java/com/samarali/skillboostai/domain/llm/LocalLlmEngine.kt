package com.samarali.skillboostai.domain.llm

/**
 * Abstraction for an on-device LLM engine.
 * The stub implementation compiles and runs without any model file,
 * returning a helpful message until a model is configured.
 *
 * A real implementation would integrate an llama.cpp-compatible
 * native library (e.g. via JNI) using a GGUF model file.
 */
interface LocalLlmEngine {
    /** Returns true if the engine is ready to generate text. */
    val isReady: Boolean

    /**
     * Generate text from the given [prompt].
     * Implementations should be called from a background coroutine.
     */
    suspend fun generate(prompt: String): String
}
