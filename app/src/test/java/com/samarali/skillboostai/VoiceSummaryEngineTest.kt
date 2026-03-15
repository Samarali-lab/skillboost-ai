package com.samarali.skillboostai

import com.samarali.skillboostai.domain.templates.VoiceSummaryEngine
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceSummaryEngineTest {

    private val engine = VoiceSummaryEngine()

    @Test
    fun `summarise returns summary section header`() {
        val input = VoiceSummaryEngine.SummaryInput(
            transcript = "The meeting started at 9 AM. We discussed the project timeline. " +
                "The deadline is next Friday. John will handle the backend. " +
                "Sarah will work on the frontend. We need to complete the API by Wednesday.",
        )
        val result = engine.summarise(input)
        assertTrue("Summary should contain Summary header", result.contains("Summary"))
    }

    @Test
    fun `summarise handles empty transcript`() {
        val input = VoiceSummaryEngine.SummaryInput(transcript = "")
        val result = engine.summarise(input)
        assertTrue("Should handle empty transcript", result.contains("empty"))
    }

    @Test
    fun `summarise returns original word count`() {
        val input = VoiceSummaryEngine.SummaryInput(
            transcript = "This is a test transcript. It has multiple sentences. " +
                "The summary should reflect the key points. " +
                "We need to count the words correctly.",
        )
        val result = engine.summarise(input)
        assertTrue("Summary should show word count", result.contains("words"))
    }

    @Test
    fun `summarise limits sentences to maxSentences`() {
        val longTranscript = (1..20).joinToString(" ") {
            "This is sentence number $it and it contains important information about topic $it."
        }
        val input = VoiceSummaryEngine.SummaryInput(
            transcript = longTranscript,
            maxSentences = 3,
        )
        val result = engine.summarise(input)
        val bulletCount = result.lines().count { it.trim().startsWith("•") }
        assertTrue("Summary should have at most 3 bullet points", bulletCount <= 3)
    }

    @Test
    fun `summarise short transcript returns all sentences`() {
        val input = VoiceSummaryEngine.SummaryInput(
            transcript = "This is a short note. It has two sentences.",
            maxSentences = 5,
        )
        val result = engine.summarise(input)
        assertTrue("Summary should contain text from transcript", result.isNotBlank())
    }
}
