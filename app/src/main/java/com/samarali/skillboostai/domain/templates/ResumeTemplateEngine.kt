package com.samarali.skillboostai.domain.templates

/**
 * Template-based resume generator.
 * Produces a well-formatted Markdown resume from profile fields.
 * Fully offline – no network or model required.
 */
class ResumeTemplateEngine {

    data class ResumeInput(
        val name: String,
        val role: String,
        val summary: String,
        val skills: String,
        val experience: String,
        val projects: String,
    )

    fun generate(input: ResumeInput): String {
        val sb = StringBuilder()

        sb.appendLine("# ${input.name.trim().ifBlank { "Your Name" }}")
        sb.appendLine("**${input.role.trim().ifBlank { "Professional Title" }}**")
        sb.appendLine()

        if (input.summary.isNotBlank()) {
            sb.appendLine("## Summary")
            sb.appendLine(input.summary.trim())
            sb.appendLine()
        }

        if (input.skills.isNotBlank()) {
            sb.appendLine("## Skills")
            input.skills.split(",", "\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { sb.appendLine("- $it") }
            sb.appendLine()
        }

        if (input.experience.isNotBlank()) {
            sb.appendLine("## Experience")
            sb.appendLine(input.experience.trim())
            sb.appendLine()
        }

        if (input.projects.isNotBlank()) {
            sb.appendLine("## Projects")
            sb.appendLine(input.projects.trim())
            sb.appendLine()
        }

        return sb.toString().trimEnd()
    }

    /** Returns plain-text version (strips Markdown markers). */
    fun generatePlainText(input: ResumeInput): String =
        generate(input)
            .replace(Regex("^#+\\s*", RegexOption.MULTILINE), "")
            .replace(Regex("\\*{1,2}(.*?)\\*{1,2}"), "$1")
            .replace(Regex("^-\\s+", RegexOption.MULTILINE), "• ")
            .trim()
}
