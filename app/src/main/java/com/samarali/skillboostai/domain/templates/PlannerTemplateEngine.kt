package com.samarali.skillboostai.domain.templates

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Template-based study planner.
 * Produces a weekly schedule and checklist from structured inputs.
 * Fully offline – no network or model required.
 */
class PlannerTemplateEngine {

    enum class Difficulty { EASY, MEDIUM, HARD }

    data class PlannerInput(
        val subjects: String,
        val hoursPerWeek: String,
        val targetDate: String,
        val difficulty: Difficulty = Difficulty.MEDIUM,
    )

    fun generate(input: PlannerInput): String {
        val subjectList = input.subjects.split(",", "\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val hours = input.hoursPerWeek.toDoubleOrNull() ?: 10.0
        val diffMultiplier = when (input.difficulty) {
            Difficulty.EASY -> 0.8
            Difficulty.MEDIUM -> 1.0
            Difficulty.HARD -> 1.3
        }
        val effectiveHours = (hours * diffMultiplier).toInt().coerceAtLeast(1)

        val weeksRemaining = calculateWeeksRemaining(input.targetDate)

        val sb = StringBuilder()
        sb.appendLine("# Study Plan")
        sb.appendLine()

        sb.appendLine("**Target date:** ${input.targetDate.ifBlank { "TBD" }}")
        sb.appendLine("**Study hours/week:** $effectiveHours hours")
        if (weeksRemaining > 0) {
            sb.appendLine("**Weeks remaining:** $weeksRemaining")
            sb.appendLine("**Total planned hours:** ${effectiveHours * weeksRemaining}")
        }
        sb.appendLine("**Difficulty:** ${input.difficulty.name.lowercase().replaceFirstChar { it.uppercase() }}")
        sb.appendLine()

        if (subjectList.isEmpty()) {
            sb.appendLine("Please add at least one subject to generate a plan.")
            return sb.toString()
        }

        val hoursPerSubject = (effectiveHours.toDouble() / subjectList.size).toInt().coerceAtLeast(1)

        sb.appendLine("## Weekly Schedule")
        sb.appendLine()

        val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val subjectCycle = subjectList.toMutableList()
        days.forEachIndexed { idx, day ->
            val subject = subjectCycle[idx % subjectCycle.size]
            val dayHours = if (idx < 5) (effectiveHours / 5.coerceAtMost(subjectList.size)).coerceAtLeast(1) else 0
            if (dayHours > 0) {
                sb.appendLine("**$day** — $subject ($dayHours h)")
            } else {
                sb.appendLine("**$day** — Rest / Review")
            }
        }
        sb.appendLine()

        sb.appendLine("## Per-Subject Checklist")
        sb.appendLine()
        subjectList.forEach { subject ->
            sb.appendLine("### $subject (~$hoursPerSubject h/week)")
            sb.appendLine("- [ ] Review lecture notes")
            sb.appendLine("- [ ] Complete assigned readings")
            sb.appendLine("- [ ] Practice problems / exercises")
            sb.appendLine("- [ ] Self-quiz / flashcards")
            if (input.difficulty == Difficulty.HARD) {
                sb.appendLine("- [ ] Seek extra resources or tutoring")
            }
            sb.appendLine()
        }

        sb.appendLine("## Tips")
        sb.appendLine("- Use the Pomodoro technique: 25 min study, 5 min break.")
        sb.appendLine("- Review material within 24 hours of first learning for retention.")
        sb.appendLine("- Prioritise difficult subjects earlier in the day.")

        return sb.toString().trimEnd()
    }

    private fun calculateWeeksRemaining(targetDate: String): Int {
        return try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val target = LocalDate.parse(targetDate.trim(), formatter)
            val today = LocalDate.now()
            ChronoUnit.WEEKS.between(today, target).toInt().coerceAtLeast(0)
        } catch (_: Exception) {
            8 // default 8 weeks if date can't be parsed
        }
    }
}
