package com.samarali.skillboostai

import com.samarali.skillboostai.domain.templates.PlannerTemplateEngine
import org.junit.Assert.assertTrue
import org.junit.Test

class PlannerTemplateEngineTest {

    private val engine = PlannerTemplateEngine()

    @Test
    fun `generate includes subject in output`() {
        val input = PlannerTemplateEngine.PlannerInput(
            subjects = "Mathematics, Physics",
            hoursPerWeek = "10",
            targetDate = "2026-06-01",
            difficulty = PlannerTemplateEngine.Difficulty.MEDIUM,
        )
        val result = engine.generate(input)
        assertTrue("Output should contain Mathematics", result.contains("Mathematics"))
    }

    @Test
    fun `generate includes weekly schedule section`() {
        val input = PlannerTemplateEngine.PlannerInput(
            subjects = "Biology",
            hoursPerWeek = "5",
            targetDate = "2026-06-01",
        )
        val result = engine.generate(input)
        assertTrue("Output should contain Weekly Schedule", result.contains("Weekly Schedule"))
    }

    @Test
    fun `generate includes checklist section`() {
        val input = PlannerTemplateEngine.PlannerInput(
            subjects = "Chemistry",
            hoursPerWeek = "8",
            targetDate = "2026-06-01",
        )
        val result = engine.generate(input)
        assertTrue("Output should contain checklist", result.contains("- [ ]"))
    }

    @Test
    fun `generate handles empty subjects`() {
        val input = PlannerTemplateEngine.PlannerInput(
            subjects = "",
            hoursPerWeek = "10",
            targetDate = "",
        )
        val result = engine.generate(input)
        assertTrue("Output should be non-blank even with no subjects", result.isNotBlank())
    }

    @Test
    fun `hard difficulty adds extra tips`() {
        val input = PlannerTemplateEngine.PlannerInput(
            subjects = "Advanced Calculus",
            hoursPerWeek = "15",
            targetDate = "2026-06-01",
            difficulty = PlannerTemplateEngine.Difficulty.HARD,
        )
        val result = engine.generate(input)
        assertTrue("Hard difficulty should suggest extra resources", result.contains("extra resources"))
    }
}
