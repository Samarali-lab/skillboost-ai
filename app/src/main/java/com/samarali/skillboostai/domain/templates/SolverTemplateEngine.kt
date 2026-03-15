package com.samarali.skillboostai.domain.templates

/**
 * Template-based homework solver.
 * Provides guided steps for common problem types.
 * Fully offline – no network or model required.
 */
class SolverTemplateEngine {

    enum class ProblemType {
        MATH_WORD_PROBLEM,
        SHORT_ANSWER,
        ESSAY_OUTLINE,
    }

    data class SolverInput(
        val problemType: ProblemType,
        val question: String,
    )

    fun generate(input: SolverInput): String {
        val question = input.question.trim().ifBlank { "(no question provided)" }
        return when (input.problemType) {
            ProblemType.MATH_WORD_PROBLEM -> solveMath(question)
            ProblemType.SHORT_ANSWER -> solveShortAnswer(question)
            ProblemType.ESSAY_OUTLINE -> solveEssayOutline(question)
        }
    }

    private fun solveMath(question: String): String = buildString {
        appendLine("## Math Problem: Guided Solution")
        appendLine()
        appendLine("**Problem:**")
        appendLine(question)
        appendLine()
        appendLine("### Step-by-step approach")
        appendLine()
        appendLine("**Step 1 – Understand the problem**")
        appendLine("- Read carefully and identify what is being asked.")
        appendLine("- List the known values and unknowns.")
        appendLine()
        appendLine("**Step 2 – Choose a strategy**")
        appendLine("- Identify the relevant formula or operation.")
        appendLine("- Draw a diagram if the problem involves geometry or rates.")
        appendLine()
        appendLine("**Step 3 – Set up the equation**")
        appendLine("- Write the equation using your known values.")
        appendLine("- Substitute numbers carefully.")
        appendLine()
        appendLine("**Step 4 – Solve**")
        appendLine("- Carry out the arithmetic step by step.")
        appendLine("- Show each intermediate result.")
        appendLine()
        appendLine("**Step 5 – Check your answer**")
        appendLine("- Plug the answer back into the original equation.")
        appendLine("- Verify units and reasonableness.")
        appendLine()
        appendLine("---")
        appendLine("*Tip: Enable On-device AI mode for an automated numeric solution.*")
    }.trimEnd()

    private fun solveShortAnswer(question: String): String = buildString {
        appendLine("## Short Answer Framework")
        appendLine()
        appendLine("**Question:**")
        appendLine(question)
        appendLine()
        appendLine("### Answering guide")
        appendLine()
        appendLine("**1. Identify the key concept**")
        appendLine("   - What topic / chapter does this question belong to?")
        appendLine("   - What is the core term or idea?")
        appendLine()
        appendLine("**2. Draft a direct opening sentence**")
        appendLine("   - Restate the question briefly, then give the direct answer.")
        appendLine("   - Example: \"[Topic] is defined as…\" or \"The main reason is…\"")
        appendLine()
        appendLine("**3. Add supporting detail (1-2 sentences)**")
        appendLine("   - Provide evidence, an example, or an explanation.")
        appendLine()
        appendLine("**4. Conclude (optional)**")
        appendLine("   - Tie back to the question if the answer is longer than 2 sentences.")
        appendLine()
        appendLine("---")
        appendLine("*Tip: Enable On-device AI mode for a subject-specific answer.*")
    }.trimEnd()

    private fun solveEssayOutline(question: String): String = buildString {
        appendLine("## Essay Outline")
        appendLine()
        appendLine("**Prompt / Topic:**")
        appendLine(question)
        appendLine()
        appendLine("---")
        appendLine()
        appendLine("### I. Introduction")
        appendLine("- **Hook:** An interesting fact, question, or quote related to the topic.")
        appendLine("- **Background:** 1-2 sentences of context.")
        appendLine("- **Thesis statement:** Your central argument or position.")
        appendLine()
        appendLine("### II. Body Paragraph 1 – Main Argument")
        appendLine("- **Topic sentence:** State the first supporting point.")
        appendLine("- **Evidence / Example:** Data, quote, or case study.")
        appendLine("- **Analysis:** Explain how evidence supports your thesis.")
        appendLine("- **Transition:** Bridge to the next paragraph.")
        appendLine()
        appendLine("### III. Body Paragraph 2 – Supporting Evidence")
        appendLine("- **Topic sentence:** State the second supporting point.")
        appendLine("- **Evidence / Example**")
        appendLine("- **Analysis**")
        appendLine("- **Transition**")
        appendLine()
        appendLine("### IV. Body Paragraph 3 – Counter-argument & Rebuttal")
        appendLine("- **Topic sentence:** Acknowledge an opposing view.")
        appendLine("- **Counter-argument**")
        appendLine("- **Rebuttal:** Explain why your argument is stronger.")
        appendLine()
        appendLine("### V. Conclusion")
        appendLine("- **Restate thesis** in new words.")
        appendLine("- **Summarise** the main points.")
        appendLine("- **Closing thought:** Call to action, broader implication, or reflection.")
        appendLine()
        appendLine("---")
        appendLine("*Tip: Enable On-device AI mode for a fully written essay draft.*")
    }.trimEnd()
}
