package com.samarali.skillboostai.domain.templates

/**
 * Rule-based voice note summariser.
 * Extracts key sentences from a transcript using simple heuristics.
 * Fully offline – no network or model required.
 */
class VoiceSummaryEngine {

    data class SummaryInput(
        val transcript: String,
        val maxSentences: Int = 5,
    )

    fun summarise(input: SummaryInput): String {
        val text = input.transcript.trim()
        if (text.isBlank()) return "Nothing to summarise – transcript is empty."

        val sentences = splitSentences(text)
        if (sentences.size <= input.maxSentences) {
            return buildSummary(sentences, text)
        }

        // Score each sentence by importance indicators
        val scored = sentences.mapIndexed { index, sentence ->
            val score = scoreSentence(sentence, index, sentences.size)
            Pair(index, score)
        }

        val topIndices = scored.sortedByDescending { it.second }
            .take(input.maxSentences)
            .map { it.first }
            .sorted() // restore original order

        val selected = topIndices.map { sentences[it] }
        return buildSummary(selected, text)
    }

    private fun splitSentences(text: String): List<String> =
        text.split(Regex("(?<=[.!?])\\s+"))
            .map { it.trim() }
            .filter { it.length > 10 }

    private fun scoreSentence(sentence: String, index: Int, total: Int): Double {
        var score = 0.0
        val lower = sentence.lowercase()

        // Position bias: first and last sentences are often important
        if (index == 0) score += 2.0
        if (index == total - 1) score += 1.0

        // Key indicator words
        val importantWords = listOf(
            "important", "key", "main", "critical", "essential",
            "first", "second", "third", "finally", "conclude",
            "therefore", "because", "result", "summary", "note",
            "action", "deadline", "must", "need", "should",
        )
        importantWords.forEach { word ->
            if (lower.contains(word)) score += 1.0
        }

        // Longer sentences tend to contain more information
        score += sentence.length.toDouble() / 100.0

        // Sentences with numbers are often factual / important
        if (sentence.any { it.isDigit() }) score += 0.5

        return score
    }

    private fun buildSummary(sentences: List<String>, originalText: String): String {
        val wordCount = originalText.split(Regex("\\s+")).size
        val sb = StringBuilder()
        sb.appendLine("## Summary")
        sb.appendLine()
        sentences.forEach { sentence ->
            sb.appendLine("• $sentence")
        }
        sb.appendLine()
        sb.appendLine("---")
        sb.appendLine("*Original note: ~$wordCount words*")
        return sb.toString().trimEnd()
    }
}
