package com.samarali.skillboostai.domain.templates

/**
 * Template-based freelance proposal generator.
 * Generates professional proposal text from structured inputs.
 * Fully offline – no network or model required.
 */
class ProposalTemplateEngine {

    enum class Tone { PROFESSIONAL, FRIENDLY, FORMAL }

    data class ProposalInput(
        val clientName: String,
        val projectSummary: String,
        val deliverables: String,
        val timeline: String,
        val budget: String,
        val tone: Tone = Tone.PROFESSIONAL,
    )

    fun generate(input: ProposalInput): String {
        val greeting = when (input.tone) {
            Tone.FRIENDLY -> "Hi ${input.clientName.trim().ifBlank { "there" }},"
            Tone.FORMAL -> "Dear ${input.clientName.trim().ifBlank { "Sir/Madam" }},"
            Tone.PROFESSIONAL -> "Hello ${input.clientName.trim().ifBlank { "there" }},"
        }

        val closing = when (input.tone) {
            Tone.FRIENDLY -> "Looking forward to working with you!\n\nBest,\n[Your Name]"
            Tone.FORMAL -> "I look forward to your favourable response.\n\nYours sincerely,\n[Your Name]"
            Tone.PROFESSIONAL -> "I look forward to the opportunity to collaborate.\n\nBest regards,\n[Your Name]"
        }

        val sb = StringBuilder()
        sb.appendLine(greeting)
        sb.appendLine()
        sb.appendLine("Thank you for the opportunity to submit this proposal for your project.")
        sb.appendLine()

        if (input.projectSummary.isNotBlank()) {
            sb.appendLine("**Project Overview**")
            sb.appendLine(input.projectSummary.trim())
            sb.appendLine()
        }

        if (input.deliverables.isNotBlank()) {
            sb.appendLine("**Deliverables**")
            input.deliverables.split(",", "\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { sb.appendLine("- $it") }
            sb.appendLine()
        }

        if (input.timeline.isNotBlank()) {
            sb.appendLine("**Timeline**")
            sb.appendLine(input.timeline.trim())
            sb.appendLine()
        }

        if (input.budget.isNotBlank()) {
            sb.appendLine("**Investment**")
            sb.appendLine("Estimated budget: ${input.budget.trim()}")
            sb.appendLine()
        }

        sb.appendLine(closing)
        return sb.toString().trimEnd()
    }
}
