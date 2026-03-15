package com.samarali.skillboostai

import com.samarali.skillboostai.domain.templates.ResumeTemplateEngine
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumeTemplateEngineTest {

    private val engine = ResumeTemplateEngine()

    @Test
    fun `generate includes name in output`() {
        val input = ResumeTemplateEngine.ResumeInput(
            name = "Jane Doe",
            role = "Software Engineer",
            summary = "Passionate developer.",
            skills = "Kotlin, Android, Compose",
            experience = "3 years at Acme Corp",
            projects = "SkillBoost AI app",
        )
        val result = engine.generate(input)
        assertTrue("Output should contain the name", result.contains("Jane Doe"))
    }

    @Test
    fun `generate includes role in output`() {
        val input = ResumeTemplateEngine.ResumeInput(
            name = "John",
            role = "Backend Developer",
            summary = "",
            skills = "",
            experience = "",
            projects = "",
        )
        val result = engine.generate(input)
        assertTrue("Output should contain the role", result.contains("Backend Developer"))
    }

    @Test
    fun `generate lists skills with bullet points`() {
        val input = ResumeTemplateEngine.ResumeInput(
            name = "Alice",
            role = "Designer",
            summary = "",
            skills = "Figma, Adobe XD, Sketch",
            experience = "",
            projects = "",
        )
        val result = engine.generate(input)
        assertTrue("Output should contain skill list", result.contains("- Figma"))
        assertTrue("Output should contain all skills", result.contains("- Adobe XD"))
    }

    @Test
    fun `generatePlainText strips markdown`() {
        val input = ResumeTemplateEngine.ResumeInput(
            name = "Bob",
            role = "Manager",
            summary = "Leader",
            skills = "Leadership",
            experience = "",
            projects = "",
        )
        val result = engine.generatePlainText(input)
        assertTrue("Plain text should not contain ## headers", !result.contains("##"))
        assertTrue("Plain text should not contain ** bold markers", !result.contains("**"))
    }

    @Test
    fun `generate handles empty fields gracefully`() {
        val input = ResumeTemplateEngine.ResumeInput(
            name = "",
            role = "",
            summary = "",
            skills = "",
            experience = "",
            projects = "",
        )
        val result = engine.generate(input)
        assertTrue("Output should not be blank for empty input", result.isNotBlank())
    }
}
