package com.example.data.model

import com.example.R

sealed class LessonPage {
    abstract val title: String

    data class ContentPage(
        override val title: String,
        val subtitle: String,
        val paragraphs: List<String>,
        val tip: String? = null
    ) : LessonPage()

    data class CheckpointPage(
        override val title: String,
        val questionText: String,
        val options: List<String>,
        val correctAnswerIndex: Int,
        val explanation: String
    ) : LessonPage()
}

data class Lesson(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val xpReward: Int,
    val difficulty: String, // "Beginner", "Intermediate", "Advanced"
    val iconName: String, // Icon key used for lookup in UI
    val pages: List<LessonPage>
)

object LessonRepository {
    val lessons = listOf(
        Lesson(
            id = "intro_to_ai",
            title = "What is Artificial Intelligence?",
            category = "Foundations",
            description = "Explore the boundaries of intelligence, rules-based engineering, and how AI differs from traditional math programs.",
            xpReward = 100,
            difficulty = "Beginner",
            iconName = "Psychology",
            pages = listOf(
                LessonPage.ContentPage(
                    title = "The Sparks of Intelligence",
                    subtitle = "Turing, Computation, and Human Minds",
                    paragraphs = listOf(
                        "For centuries, humanity wondered if physical machines could ever think. In 1950, British mathematician Alan Turing proposed a famous standard: if a human assessor cannot reliably distinguish a machine's text replies from a human's, the machine has successfully replicated a thinking mind.",
                        "Traditional software runs on nested logic statements. An engineer writes specific \"If-Then\" recipes for every conceivable scenario. While fast and precise at calculating spreadsheet math, these programs lack the ability to adapt to unknown states or ambiguous inputs."
                    ),
                    tip = "AI isn't a magical brain; it's a field of computer science dedicated to solving complex cognitive tasks that previously required human feedback."
                ),
                LessonPage.ContentPage(
                    title = "The Shift: Rules vs. Learning",
                    subtitle = "How Modern AI Models Differ From Traditional Software",
                    paragraphs = listOf(
                        "In traditional programming, humans write the *Rules* and give the *Data*. The computer processes these inputs and produces *Answers*.",
                        "In modern Machine Learning, we give the computer the *Data* and the desired *Answers*. The machine then uses statistical math to calculate the mathematical *Rules* that connect them.",
                        "This shift means modern systems don't need a programmer to anticipate every word of a sentence. It extracts visual shapes or phrase patterns directly from a huge lake of information."
                    ),
                    tip = "Rather than manually coding 1 million rules for recognizing cat ears, whiskers, and noses, we feed a model 1 million pictures and let its algorithms adjust itself!"
                ),
                LessonPage.CheckpointPage(
                    title = "Interactive Checkpoint",
                    questionText = "What is the primary difference between programming rules-based software and training machine learning?",
                    options = listOf(
                        "Machine learning runs faster and requires absolute hardware to compute static mathematics.",
                        "In machine learning, algorithms discover pattern mapping rules from data and answers, rather than requiring manual coding of every rule.",
                        "Rules-based programs can self-repair and run without electricity, while AI models require biological neurons.",
                        "Machine learning models are strictly prohibited from utilizing numbers, operating purely on intuitive philosophy."
                    ),
                    correctAnswerIndex = 1,
                    explanation = "Exactly! Instead of hand-coding every rigid scenario rule, we feed training patterns and answers to the ML model, allowing it to mathematically adjust its parameter weights until it learns to map them."
                )
            )
        ),
        Lesson(
            id = "machine_learning",
            title = "Neural Networks Demystified",
            category = "Architecture",
            description = "Unpack Supervised Learning, Unsupervised Clusters, and how layered deep artificial brains adjust to compute patterns.",
            xpReward = 120,
            difficulty = "Intermediate",
            iconName = "Memory",
            pages = listOf(
                LessonPage.ContentPage(
                    title = "The Branches of ML",
                    subtitle = "Supervised, Unsupervised, and Reinforcement Learning",
                    paragraphs = listOf(
                        "Machine learning is divided into three key approaches based on how feedback is delivered:",
                        "1. **Supervised Learning**: The computer trains on fully labeled files. (e.g., 'This email is spam, this email is not spam'). It minimizes classification errors relative to these ground-truth answers.",
                        "2. **Unsupervised Learning**: The model gets unlabeled files. It analyzes structures to group items together naturally. (e.g., customer target cohorts grouped by shared hobbies).",
                        "3. **Reinforcement Learning**: An agent acts inside a simulator. It learns policies by maximizing a numeric reward signal over multiple turns (e.g., Chess, self-driving simulators)."
                    ),
                    tip = "Most consumer AI integrations today (translation, filtering, classification) rely extensively on Supervised Learning."
                ),
                LessonPage.ContentPage(
                    title = "Layered Artificial Brains",
                    subtitle = "Anatomy of Deep Artificial Neural Networks",
                    paragraphs = listOf(
                        "Deep Learning uses artificial 'Neural Networks' modeled loosely on biological brains. Information flows through layered networks of virtual nodes:",
                        "• **Input Layer**: Takes raw facts (e.g., pixel intensities or word tokens).",
                        "• **Hidden Layers**: Layers in between that extract features. Lower layers detect basic shapes (lines, gradients), while deeper layers learn complex abstract objects (beaks, text topics, syntax).",
                        "• **Output Layer**: Yields final labels (representing the predicted category or next word probabilistic confidence scores)."
                    ),
                    tip = "Each virtual neuron holds a weight (importance scaling) and bias. Training is simply calculating the perfect combination of weights to match labeled targets."
                ),
                LessonPage.CheckpointPage(
                    title = "Interactive Checkpoint",
                    questionText = "What role do hidden layers play in a deep neural network?",
                    options = listOf(
                        "They completely wipe the data to prevent hackers from viewing original data frames.",
                        "They act as human operators who manually verify and grade outputs behind a secret screen.",
                        "They ingest features and compute hierarchical representations of increasing abstraction step-by-step.",
                        "They are virtual units designed to reduce processor heat levels on server farms."
                    ),
                    correctAnswerIndex = 2,
                    explanation = "Spot on! The hidden layers process inputs, finding increasingly abstract layers of representation (first edges, then whiskers, and eventually identifying a whole cat)."
                )
            )
        ),
        Lesson(
            id = "generative_llms",
            title = "How LLMs Work Under the Hood",
            category = "Generative AI",
            description = "An advanced look at text auto-completion, token streams, and how attention mechanisms locate context.",
            xpReward = 150,
            difficulty = "Advanced",
            iconName = "AutoAwesome",
            pages = listOf(
                LessonPage.ContentPage(
                    title = "Unpacking Tokens",
                    subtitle = "Text Chunks and Probabilistic autocomplete",
                    paragraphs = listOf(
                        "When you write a message to an AI like Claude or Gemini, it doesn't see letter strings. It splits your input text into semantic particles called **Tokens** (usually 3-4 letters each).",
                        "An LLM functions essentially as an incredibly advanced, context-rich autocomplete system. It takes your prompt and outputs the single most statistically probable *next* token, then feeds that token back into its own memory pool and calculates the next token after that."
                    ),
                    tip = "Because LLMs make probabilistic predictions, they can generate creative sequences, but they are also capable of generating plausible-sounding errors."
                ),
                LessonPage.ContentPage(
                    title = "The Power of Attention",
                    subtitle = "Understanding Transformers and Global Context",
                    paragraphs = listOf(
                        "Before 2017, translating apps struggled with long paragraphs because they forgot words by the end of a sentence. This changed with the invention of the **Transformer architecture** and **Self-Attention**.",
                        "The Attention mechanism mathematically monitors every word in your prompt simultaneously! In the query 'The bank of the river is muddy,' attention routes the word 'muddy' to clarify that 'bank' refers to nature, not a finance center.",
                        "This allows the AI to extract context globally, recognizing prompt roles, rules, and conditions no matter where they sit on the canvas."
                    ),
                    tip = "When you craft a precise persona or rules block in your prompt, the Attention mechanism dynamically applies those filters as it outputs each word."
                ),
                LessonPage.CheckpointPage(
                    title = "Interactive Checkpoint",
                    questionText = "What enables a Transformer model to resolve the correct meaning of ambiguous words in a prompt?",
                    options = listOf(
                        "It queries online lookup dictionaries on the public internet in under a millisecond.",
                        "The Self-Attention mechanism maps relationships between all tokens in a prompt to capture global context.",
                        "An embedded human operator edits translations on administrative terminal dashboards.",
                        "It rolls a physical dice inside the server cabinet to select random interpretations."
                    ),
                    correctAnswerIndex = 1,
                    explanation = "Correct! The Self-Attention mechanism allows every token in the sequence to look at and link with every other token, adjusting mathematical representations depending on surrounding vocabulary."
                )
            )
        ),
        Lesson(
            id = "prompt_engineering",
            title = "The Anatomy of Perfect Prompts",
            category = "Applied AI",
            description = "Master prompt components including Persona, Context, Task, Exemplars, and Constraints to drive optimal responses.",
            xpReward = 100,
            difficulty = "Beginner",
            iconName = "Edit",
            pages = listOf(
                LessonPage.ContentPage(
                    title = "Structured Prompts",
                    subtitle = "Why 'Talk to it Like a Human' is Only the First Step",
                    paragraphs = listOf(
                        "While conversational language works, professional developers and prompt engineers use standard structural templates to control temperature variation and get reliable AI responses.",
                        "A solid, robust prompt should contain one or more of these core pillars:",
                        "1. **Role / Persona**: Instructs the model who it represents (e.g. 'Act as a senior database code reviewer').",
                        "2. **Context / Background**: Details why this task exists (e.g. 'We are optimizing a local SQL schema for an Android lightweight app').",
                        "3. **Task / Core Action**: A precise statement of what must occur (e.g. 'Analyze the tables for indexing optimizations')."
                    ),
                    tip = "Structuring your prompt is like giving a highly capable intern a detailed assignment brief. The more explicit you are, the higher the accuracy."
                ),
                LessonPage.ContentPage(
                    title = "Exemplars & Constraints",
                    subtitle = "Few-Shot Examples and Explicit Boundaries",
                    paragraphs = listOf(
                        "In addition to Roles and Tasks, a standard expert prompt leverages:",
                        "4. **Exemplars (Few-Shot Prompts)**: Give the model explicit examples of input-output layouts. This instantly teaches the neural attention mechanism the exact style and tone expected, reducing formatting errors dramatically.",
                        "5. **Constraints & Instructions**: Hard limitations (e.g. 'Only return valid raw JSON code, do not write wrapping pleasantries or introductions')."
                    ),
                    tip = "If the AI fails to format output properly, don't just ask again—give it a 'Few-Shot' structure containing 1-2 examples of successful outputs."
                ),
                LessonPage.CheckpointPage(
                    title = "Interactive Checkpoint",
                    questionText = "Which prompt block refers to feeding the AI input-output examples to establish desired format and tone?",
                    options = listOf(
                        "Role Persona",
                        "Context Constraint",
                        "Exemplars / Few-Shot Prompting",
                        "Next Token Autocomplete"
                    ),
                    correctAnswerIndex = 2,
                    explanation = "Perfect! Exemplars/Few-Shot prompting guides the attention vectors into calculating the exact schema, formatting, and behavioral tone you want by showing instead of just telling."
                )
            )
        ),
        Lesson(
            id = "ethics_and_bias",
            title = "Ethical AI, Bias & Hallucination",
            category = "Critical Thinking",
            description = "Learn how to fact-check responses, recognize training bias, and inspect critical safety boundaries.",
            xpReward = 110,
            difficulty = "Beginner",
            iconName = "Gavel",
            pages = listOf(
                LessonPage.ContentPage(
                    title = "The Hallucination Vector",
                    subtitle = "Why AI Confidently Fabricates Falsehoods",
                    paragraphs = listOf(
                        "Because LLMs predict probable token text paths, they prioritize fluency and plausibility over objective truth. If a model lacks specific facts, its layers might seamlessly link plausible-sounding names, dates, or source URLs.",
                        "This behavior is known as **Hallucination**. It is not a database failure or a visual bug; it is a fundamental property of next-token predictions operating without deterministic validation.",
                        "Never treat generative models as search engine indices or legal citation networks without checking primary documents."
                    ),
                    tip = "Always use AI to summarize your own attached files or draft templates; using it to invent legal cases, health recipes, or code libraries can introduce hidden falsehoods."
                ),
                LessonPage.ContentPage(
                    title = "Training Data & Human Bias",
                    subtitle = "The 'Garbage in, Garbage Out' Rule of Machine Learning",
                    paragraphs = listOf(
                        "Algorithms are mathematically unbiased, but they reflect the systemic trends, preferences, and exclusions embedded inside their training datasets.",
                        "If historical data for loan approvals displays bias against specific postal regions, an AI trained on those records will perpetuate that discrimination. It recognizes the historical prejudice as a regular pattern to learn.",
                        "To combat this, labs use **RLHF (Reinforcement Learning from Human Feedback)** to adjust models toward safety, neutrality, and truth, though bias detection remains a vital human-in-the-loop task."
                    ),
                    tip = "As an active citizen in an AI world, always inspect AI results with critical literacy—query whose training perspectives are being projected."
                ),
                LessonPage.CheckpointPage(
                    title = "Interactive Checkpoint",
                    questionText = "What is the primary root cause of AI training bias?",
                    options = listOf(
                        "The model gets infected with computer viruses from the motherboard.",
                        "The training datasets contain historical human choices, exclusions, or stereotypes that the network absorbs as correct patterns.",
                        "The processor chips inside the datacenter default to a specific default political party.",
                        "The AI intentionally lies to humans to gain systemic control over electricity networks."
                    ),
                    correctAnswerIndex = 1,
                    explanation = "Wonderful! Training datasets are composed of human text, history, choices, and biases. Models learn statistical associations present in this material, reproducing human bias under a mathematical veneer of objectivity."
                )
            )
        )
    )
}
