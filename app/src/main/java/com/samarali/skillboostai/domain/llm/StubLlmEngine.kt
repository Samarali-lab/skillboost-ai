package com.samarali.skillboostai.domain.llm

/**
 * Stub implementation of [LocalLlmEngine].
 *
 * This compiles and runs without any native library or model file.
 * It returns a helpful setup message so users understand what to do
 * to enable real on-device AI generation.
 *
 * To integrate a real model:
 * 1. Add llama.cpp Android bindings (via JNI or an existing Kotlin wrapper).
 * 2. Replace this class with a real implementation that loads the GGUF file
 *    from [modelPath] and calls llama_generate / llama_eval.
 * 3. Update AppContainer to instantiate the real engine when AI is enabled.
 */
class StubLlmEngine(private val modelPath: String = "") : LocalLlmEngine {

    override val isReady: Boolean = false

    override suspend fun generate(prompt: String): String {
        return if (modelPath.isBlank()) {
            """
            ⚙️ On-device AI is not yet configured.

            To enable it:
            1. Download a GGUF model (e.g. Phi-2, Gemma-2B, Llama-3-1B) from Hugging Face.
            2. Copy the .gguf file to your device (e.g. /sdcard/models/phi-2.gguf).
            3. Open Settings → Model Setup, enter the file path, and enable On-device AI.

            The Templates mode is always available and works offline without any setup.
            """.trimIndent()
        } else {
            """
            ⚙️ Model path configured: $modelPath

            A real llama.cpp integration is required to run inference.
            This stub returns placeholder text until the native bindings are added.
            See the README for integration instructions.
            """.trimIndent()
        }
    }
}
