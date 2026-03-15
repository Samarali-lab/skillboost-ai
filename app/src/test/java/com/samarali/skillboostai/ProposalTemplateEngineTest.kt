package com.samarali.skillboostai

import com.samarali.skillboostai.domain.templates.ProposalTemplateEngine
import org.junit.Assert.assertTrue
import org.junit.Test

class ProposalTemplateEngineTest {

    private val engine = ProposalTemplateEngine()

    @Test
    fun `generate includes client name`() {
        val input = ProposalTemplateEngine.ProposalInput(
            clientName = "Acme Corp",
            projectSummary = "Build a website",
            deliverables = "Homepage, Contact page",
            timeline = "4 weeks",
            budget = "\$2000",
            tone = ProposalTemplateEngine.Tone.PROFESSIONAL,
        )
        val result = engine.generate(input)
        assertTrue("Output should contain client name", result.contains("Acme Corp"))
    }

    @Test
    fun `generate includes deliverables`() {
        val input = ProposalTemplateEngine.ProposalInput(
            clientName = "Client",
            projectSummary = "Mobile app",
            deliverables = "Android app, iOS app, API",
            timeline = "3 months",
            budget = "\$10000",
        )
        val result = engine.generate(input)
        assertTrue("Output should contain deliverables", result.contains("Android app"))
    }

    @Test
    fun `friendly tone uses Hi greeting`() {
        val input = ProposalTemplateEngine.ProposalInput(
            clientName = "Sarah",
            projectSummary = "Logo design",
            deliverables = "Logo files",
            timeline = "1 week",
            budget = "\$500",
            tone = ProposalTemplateEngine.Tone.FRIENDLY,
        )
        val result = engine.generate(input)
        assertTrue("Friendly tone should start with Hi", result.startsWith("Hi Sarah"))
    }

    @Test
    fun `formal tone uses Dear greeting`() {
        val input = ProposalTemplateEngine.ProposalInput(
            clientName = "Mr. Smith",
            projectSummary = "Consulting",
            deliverables = "Report",
            timeline = "2 weeks",
            budget = "\$3000",
            tone = ProposalTemplateEngine.Tone.FORMAL,
        )
        val result = engine.generate(input)
        assertTrue("Formal tone should start with Dear", result.startsWith("Dear Mr. Smith"))
    }

    @Test
    fun `generate includes budget`() {
        val input = ProposalTemplateEngine.ProposalInput(
            clientName = "Test",
            projectSummary = "Test project",
            deliverables = "Deliverable",
            timeline = "1 month",
            budget = "\$5500",
        )
        val result = engine.generate(input)
        assertTrue("Output should contain budget", result.contains("\$5500"))
    }
}
