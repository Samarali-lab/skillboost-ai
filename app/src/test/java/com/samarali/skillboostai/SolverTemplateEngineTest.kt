package com.samarali.skillboostai

import com.samarali.skillboostai.domain.templates.SolverTemplateEngine
import org.junit.Assert.assertTrue
import org.junit.Test

class SolverTemplateEngineTest {

    private val engine = SolverTemplateEngine()

    @Test
    fun `math problem output contains step-by-step guide`() {
        val input = SolverTemplateEngine.SolverInput(
            problemType = SolverTemplateEngine.ProblemType.MATH_WORD_PROBLEM,
            question = "A train travels 60 mph for 2 hours. How far does it go?",
        )
        val result = engine.generate(input)
        assertTrue("Output should contain Step 1", result.contains("Step 1"))
        assertTrue("Output should contain the question", result.contains("train"))
    }

    @Test
    fun `short answer output contains answering guide`() {
        val input = SolverTemplateEngine.SolverInput(
            problemType = SolverTemplateEngine.ProblemType.SHORT_ANSWER,
            question = "What is photosynthesis?",
        )
        val result = engine.generate(input)
        assertTrue("Output should contain answering guide", result.contains("key concept"))
        assertTrue("Output should contain the question", result.contains("photosynthesis"))
    }

    @Test
    fun `essay outline contains introduction section`() {
        val input = SolverTemplateEngine.SolverInput(
            problemType = SolverTemplateEngine.ProblemType.ESSAY_OUTLINE,
            question = "Discuss the impact of social media on society.",
        )
        val result = engine.generate(input)
        assertTrue("Output should contain Introduction", result.contains("Introduction"))
        assertTrue("Output should contain Conclusion", result.contains("Conclusion"))
        assertTrue("Output should contain Thesis", result.contains("Thesis"))
    }

    @Test
    fun `essay outline contains body paragraphs`() {
        val input = SolverTemplateEngine.SolverInput(
            problemType = SolverTemplateEngine.ProblemType.ESSAY_OUTLINE,
            question = "Describe the water cycle.",
        )
        val result = engine.generate(input)
        assertTrue("Output should contain body paragraphs", result.contains("Body Paragraph"))
    }

    @Test
    fun `generate handles empty question`() {
        val input = SolverTemplateEngine.SolverInput(
            problemType = SolverTemplateEngine.ProblemType.MATH_WORD_PROBLEM,
            question = "",
        )
        val result = engine.generate(input)
        assertTrue("Output should be non-blank for empty question", result.isNotBlank())
    }
}
