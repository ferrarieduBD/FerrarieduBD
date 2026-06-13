package com.example.data.model

data class QuizQuestion(
    val id: Int,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class DetectiveScenario(
    val id: String,
    val title: String,
    val category: String, // "Bias", "Hallucination", "IP/Privacy"
    val description: String,
    val evidence: String,
    val choices: List<String>,
    val correctChoiceIndex: Int,
    val feedback: String
)

data class SandboxOption(
    val key: String,
    val label: String,
    val textSnippet: String
)

object PracticeRepository {
    val dailyQuizPool = listOf(
        QuizQuestion(
            id = 1,
            text = "An AI model trained exclusively on financial journals from 1950-1970 struggles to provide fair assessments for modern digital startups. Why?",
            options = listOf(
                "The server electricity was weaker in the 20th century.",
                "The training dataset contains systemic historical bias that does not reflect modern business standards.",
                "The model successfully predicted that digital startups are physically impossible.",
                "Older English dictionaries prevent deep neural networks from understanding computers."
            ),
            correctIndex = 1,
            explanation = "Correct! An AI model is only as representative as the training data it absorbs. Sourcing exclusively from historical records injects outdated societal practices and market assumptions into its modern mathematical predictions."
        ),
        QuizQuestion(
            id = 2,
            text = "Which of the following is the most effective approach to mitigate AI hallucinations in high-stakes environments?",
            options = listOf(
                "Asking the model to promise that it is telling the absolute truth.",
                "Using Retrieval-Augmented Generation (RAG) to force the model to ground its answers in verified reference files.",
                "Shutting off mobile displays to avoid rendering inaccurate character text.",
                "Changing the active font to a bolder system standard."
            ),
            correctIndex = 1,
            explanation = "Excellent choice. Retrieval-Augmented Generation (RAG) grounds the model's responses in specific, vetted reference documents, minimizing its propensity to speculate confidently when it lacks verified data."
        ),
        QuizQuestion(
            id = 3,
            text = "In the phrase 'The bank of the river is slippery,' how does a modern LLM understand that 'bank' does not mean a financial branch?",
            options = listOf(
                "It accesses local GPS coordinates of the phone's current active cell tower.",
                "Its attention vectors map links between 'bank' and surrounding semantic tokens like 'river' and 'slippery.'",
                "It looks up the word 'bank' on Wikipedia every single time it processes a prompt.",
                "The model halts execution to ask the developer for real-time clarification."
            ),
            correctIndex = 1,
            explanation = "Correct! The Self-Attention mechanism in the Transformer architecture checks all words in a prompt together, mapping thematic links between 'bank' and terms like 'river' and 'slippery' to select the correct meaning contextually."
        ),
        QuizQuestion(
            id = 4,
            text = "What is the difference between 'Zero-Shot' and 'Few-Shot' prompting?",
            options = listOf(
                "Zero-Shot allows zero characters in a prompt, while Few-Shot requires 1,000 words.",
                "Zero-Shot asks the AI to solve a task immediately, whereas Few-Shot provides a few successfully solved example pairs.",
                "Few-Shot is strictly a hardware metric, while Zero-Shot is a database design.",
                "Few-Shot gives the model bad examples to confuse it, while Zero-Shot is completely random."
            ),
            correctIndex = 1,
            explanation = "Perfect! Zero-shot asks the model to generate a response based only on general instructions. Few-shot feeds 1-3 concrete examples of input-output layouts, directly guiding the LLM's stylistic accuracy."
        ),
        QuizQuestion(
            id = 5,
            text = "Which element of a professional prompt is designed to instruct the AI model on how to present its final outputs (e.g. bullet points, JSON, markdown tables)?",
            options = listOf(
                "Role Persona block",
                "Context Background info",
                "Constraints & Formatting instructions",
                "System Temperature scale"
            ),
            correctIndex = 2,
            explanation = "Spot on! Formatting Constraints tell the model exactly how to structure its final text block (e.g., table formats or raw JSON structures), making automatic software parsers highly reliable."
        )
    )

    val realDetectiveScenarios = listOf(
        DetectiveScenario(
            id = "case_hiring_bias",
            title = "The Recruitment Filter Alpha",
            category = "Bias Detection",
            description = "An enterprise HR team adopts a semantic matching bot to score incoming engineer resumes. Within weeks, they notice resumes referencing 'chess club captain' or 'lacrosse leader' get high priority, while resumes highlighting 'caregiver assistance' or community volunteering are heavily filtered.",
            evidence = "Investigation shows the training sample set consisted of current executives' histories, who historically came from wealthy neighborhoods with high occurrences of expensive sports clubs. The AI found these high-correlation words and assumed they were indicators of engineering talent.",
            choices = listOf(
                "Continue using it because the AI is 'objecetively mathematical' and therefore perfect.",
                "Audit the training weights, strip socioeconomic signaling nouns, and inject balanced historical data with active output checking.",
                "Delete all volunteering achievements from student applications globally."
            ),
            correctChoiceIndex = 1,
            feedback = "Spot on, Detective! This is historical class bias mapped dynamically. Stripping correlates and adjusting datasets establishes factual parity for student credentials regardless of personal economic background."
        ),
        DetectiveScenario(
            id = "case_medical_hallucination",
            title = "The Medical Diagnosis Autocomplete",
            category = "Hallucination Hunt",
            description = "A community health clinic uses an offline LLM assistant to draft patient discharge summary briefs. A patient noticed that their summary notes state they have been prescribed 'Ventrilon-B', a non-existent medication, alongside a detailed, realistic drug schedule.",
            evidence = "The patient had a symptom of chest tightness. The LLM autocomplete, trying to construct a highly plausible discharge letter, combined the terms 'Ventilation' and 'Bronchitis' into a professional-sounding drug name 'Ventrilon-B' because it fit the probabilistic text pattern of respiratory summaries.",
            choices = listOf(
                "Assume the AI discovered a secret drug and try order it from local pharmacies.",
                "Mandate absolute clinician-in-the-loop review for every generated letter, and replace raw LLM text with templates for drug names.",
                "Sue the medical paper manufacturers for not printing biological info about Ventrilon-B."
            ),
            correctChoiceIndex = 1,
            feedback = "Excellent investigation, Detective! An LLM operates on syntax coherence, not biology catalogs. Vetting prescriptions with lookup standards is a mandatory clinical safety boundary."
        ),
        DetectiveScenario(
            id = "case_school_plagiarism",
            title = "The Automated Grading Appeal",
            category = "AI Ethics",
            description = "An online high school uses commercial 'AI detector' software to grade student history essays. A student is suspended because the software returned a '98% Probable AI Generated' rating on their personal personal journal essay.",
            evidence = "The student is a non-native English speaker who writes straightforward, grammatically perfect but structurally simple sentences. AI detector algorithms flag simple, highly predictable text structures because they mirror low-entropy model outputs, penalizing students with clear, simple writing styles.",
            choices = listOf(
                "Trust the detector completely and expel the student to maintain integrity.",
                "Acknowledge that AI detectors have a high false-positive rate and resolve the grade using historical school work and verbal interviews.",
                "Force the student to write purely in complex Shakespearean poetry to bypass the detector."
            ),
            correctChoiceIndex = 1,
            feedback = "Brilliant conclusion! AI Detector scripts look for 'entropy' and 'perplexity'. Human writers who write with clean, standard structures are frequently misclassified, making rigid reliance on these tools highly unethical."
        )
    )

    // Sandbox Options
    val sandboxRoles = listOf(
        SandboxOption("none", "[No Persona Specified]", ""),
        SandboxOption("expert_tutor", "Elite AI Tutor", "Act as a patient, brilliant computer science instructor. Break down all explanations with visual analogies and 48dp layouts."),
        SandboxOption("code_compiler", "Strict Kotlin Compiler", "Act as a terminal Kotlin compiler. Only return execute output logs. If code holds bugs, return syntax compile outputs. No chat."),
        SandboxOption("marketing_expert", "Slogan Copywriter", "Act as a viral technology copywriter. Write highly enthusiastic, snappy, benefit-driven lines featuring exactly one punchy word.")
    )

    val sandboxContexts = listOf(
        SandboxOption("none", "[No Background Context]", ""),
        SandboxOption("android_app", "Building Android UI", "Context: Investigating Material 3 components and window insets inside Jetpack Compose layout trees with Kotlin Coroutines."),
        SandboxOption("kids_lesson", "Teaching 8-year-olds", "Context: The target audience consists of elementary school kids who thrive on gaming mechanics, colorful badges, and friendly cartoon pets."),
        SandboxOption("legal_risk", "High-Stakes Liability Check", "Context: The target deployment is a medical database with zero tolerance for hallucinations, where safety guidelines are paramount.")
    )

    val sandboxConstraints = listOf(
        SandboxOption("none", "[No Constraints]", ""),
        SandboxOption("no_jargon", "No Tech Jargon", "Constraint: Never use complex words. Explain deep concepts in basic terms a 10-year-old can naturally digest."),
        SandboxOption("binary_only", "Binary Output", "Constraint: You must only answer in 'YES' or 'NO'. Under no circumstances execute any other word or conversation."),
        SandboxOption("bullet_points", "Bulleted Structure", "Constraint: Structure your output purely as bulleted lists. Maximum 3 bullet points in total.")
    )
}
