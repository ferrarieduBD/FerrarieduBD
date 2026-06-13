package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.database.AppDatabase
import com.example.data.database.LessonProgressEntity
import com.example.data.database.QuizRecordEntity
import com.example.data.database.UserStatsEntity
import com.example.data.model.*
import com.example.data.repository.AcademyRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class Screen {
    Home,
    Lessons,
    Practice,
    Stats
}

class AcademyViewModel(private val repository: AcademyRepository) : ViewModel() {

    // General Navigation State
    private val _currentScreen = MutableStateFlow(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val screenBackstack = mutableListOf(Screen.Home)

    // User Data Flows
    val userStats: StateFlow<UserStatsEntity> = repository.userStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserStatsEntity())

    val lessonProgress: StateFlow<List<LessonProgressEntity>> = repository.lessonProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizRecords: StateFlow<List<QuizRecordEntity>> = repository.quizRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Lesson State
    private val _selectedLesson = MutableStateFlow<Lesson?>(null)
    val selectedLesson: StateFlow<Lesson?> = _selectedLesson.asStateFlow()

    private val _lessonPageIndex = MutableStateFlow(0)
    val lessonPageIndex: StateFlow<Int> = _lessonPageIndex.asStateFlow()

    private val _selectedAnswerIndex = MutableStateFlow<Int?>(null)
    val selectedAnswerIndex: StateFlow<Int?> = _selectedAnswerIndex.asStateFlow()

    private val _checkpointChecked = MutableStateFlow(false)
    val checkpointChecked: StateFlow<Boolean> = _checkpointChecked.asStateFlow()

    private val _checkpointIsCorrect = MutableStateFlow(false)
    val checkpointIsCorrect: StateFlow<Boolean> = _checkpointIsCorrect.asStateFlow()

    // Daily quiz active practice state
    private val _quizActive = MutableStateFlow(false)
    val quizActive: StateFlow<Boolean> = _quizActive.asStateFlow()

    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<QuizQuestion>> = _quizQuestions.asStateFlow()

    private val _quizCurrentQuestionIndex = MutableStateFlow(0)
    val quizCurrentQuestionIndex: StateFlow<Int> = _quizCurrentQuestionIndex.asStateFlow()

    private val _quizSelectedOptionIndex = MutableStateFlow<Int?>(null)
    val quizSelectedOptionIndex: StateFlow<Int?> = _quizSelectedOptionIndex.asStateFlow()

    private val _quizAnswerSubmitted = MutableStateFlow(false)
    val quizAnswerSubmitted: StateFlow<Boolean> = _quizAnswerSubmitted.asStateFlow()

    private val _quizCorrectCount = MutableStateFlow(0)
    val quizCorrectCount: StateFlow<Int> = _quizCorrectCount.asStateFlow()

    private val _quizIsFinished = MutableStateFlow(false)
    val quizIsFinished: StateFlow<Boolean> = _quizIsFinished.asStateFlow()

    // Sandbox Prompt State
    private val _selectedRole = MutableStateFlow(PracticeRepository.sandboxRoles[0])
    val selectedRole: StateFlow<SandboxOption> = _selectedRole.asStateFlow()

    private val _selectedContext = MutableStateFlow(PracticeRepository.sandboxContexts[0])
    val selectedContext: StateFlow<SandboxOption> = _selectedContext.asStateFlow()

    private val _selectedConstraint = MutableStateFlow(PracticeRepository.sandboxConstraints[0])
    val selectedConstraint: StateFlow<SandboxOption> = _selectedConstraint.asStateFlow()

    private val _userInputText = MutableStateFlow("")
    val userInputText: StateFlow<String> = _userInputText.asStateFlow()

    private val _sandboxScore = MutableStateFlow(0)
    val sandboxScore: StateFlow<Int> = _sandboxScore.asStateFlow()

    private val _sandboxResultPrompt = MutableStateFlow("")
    val sandboxResultPrompt: StateFlow<String> = _sandboxResultPrompt.asStateFlow()

    private val _sandboxResultOutput = MutableStateFlow("")
    val sandboxResultOutput: StateFlow<String> = _sandboxResultOutput.asStateFlow()

    private val _sandboxResultChecked = MutableStateFlow(false)
    val sandboxResultChecked: StateFlow<Boolean> = _sandboxResultChecked.asStateFlow()

    // Ethics / Bias Detective State
    private val _currentDetectiveIndex = MutableStateFlow(0)
    val currentDetectiveIndex: StateFlow<Int> = _currentDetectiveIndex.asStateFlow()

    private val _selectedDetectiveChoiceIndex = MutableStateFlow<Int?>(null)
    val selectedDetectiveChoiceIndex: StateFlow<Int?> = _selectedDetectiveChoiceIndex.asStateFlow()

    private val _detectiveChecked = MutableStateFlow(false)
    val detectiveChecked: StateFlow<Boolean> = _detectiveChecked.asStateFlow()

    private val _detectiveCorrect = MutableStateFlow<Boolean?>(null)
    val detectiveCorrect: StateFlow<Boolean?> = _detectiveCorrect.asStateFlow()

    private val _detectiveCompletedIds = MutableStateFlow<Set<String>>(emptySet())
    val detectiveCompletedIds: StateFlow<Set<String>> = _detectiveCompletedIds.asStateFlow()

    init {
        // Trigger initial active streak check based on DB
        viewModelScope.launch {
            repository.updateStreak()
        }
    }

    // Navigation trigger methods
    fun navigateTo(screen: Screen) {
        if (_currentScreen.value != screen) {
            screenBackstack.add(screen)
            _currentScreen.value = screen
        }
    }

    fun handleBackNavigation(): Boolean {
        // Back navigation inside active lesson
        if (_selectedLesson.value != null) {
            _selectedLesson.value = null
            return true
        }

        // Back navigation inside active quiz
        if (_quizActive.value) {
            _quizActive.value = false
            return true
        }

        if (screenBackstack.size > 1) {
            screenBackstack.removeAt(screenBackstack.size - 1)
            val previous = screenBackstack.lastOrNull() ?: Screen.Home
            _currentScreen.value = previous
            return true
        }
        return false // Let system handle default exit
    }

    // Active Lesson actions
    fun startLesson(lesson: Lesson) {
        _selectedLesson.value = lesson
        _lessonPageIndex.value = 0
        _selectedAnswerIndex.value = null
        _checkpointChecked.value = false
        _checkpointIsCorrect.value = false
    }

    fun nextLessonPage() {
        val lesson = _selectedLesson.value ?: return
        val currentIndex = _lessonPageIndex.value

        if (currentIndex < lesson.pages.size - 1) {
            _lessonPageIndex.value = currentIndex + 1
            _selectedAnswerIndex.value = null
            _checkpointChecked.value = false
            _checkpointIsCorrect.value = false
        } else {
            // Completed lesson! Let's save progress to Room
            viewModelScope.launch {
                repository.saveLessonProgress(
                    lessonId = lesson.id,
                    completed = true,
                    maxPages = lesson.pages.size
                )
                _selectedLesson.value = null // Go back to lessons roadmap after saving
            }
        }
    }

    fun selectCheckpointAnswer(optionIndex: Int) {
        if (!_checkpointChecked.value) {
            _selectedAnswerIndex.value = optionIndex
        }
    }

    fun verifyCheckpointAnswer() {
        val lesson = _selectedLesson.value ?: return
        val page = lesson.pages[_lessonPageIndex.value] as? LessonPage.CheckpointPage ?: return
        val selected = _selectedAnswerIndex.value ?: return

        _checkpointChecked.value = true
        val correct = selected == page.correctAnswerIndex
        _checkpointIsCorrect.value = correct

        if (correct) {
            viewModelScope.launch {
                repository.awardXp(20) // Give quick immediate reward points for checkpoints
            }
        }
    }

    // Daily quiz actions
    fun startDailyQuiz() {
        // Select quiz pool and reset
        val shuffledPool = PracticeRepository.dailyQuizPool.shuffled(Random(System.currentTimeMillis()))
        _quizQuestions.value = shuffledPool.take(5)
        _quizCurrentQuestionIndex.value = 0
        _quizSelectedOptionIndex.value = null
        _quizAnswerSubmitted.value = false
        _quizCorrectCount.value = 0
        _quizIsFinished.value = false
        _quizActive.value = true
    }

    fun selectQuizOption(index: Int) {
        if (!_quizAnswerSubmitted.value) {
            _quizSelectedOptionIndex.value = index
        }
    }

    fun submitQuizAnswer() {
        val currentPool = _quizQuestions.value
        val currentIndex = _quizCurrentQuestionIndex.value
        if (currentPool.isEmpty() || currentIndex >= currentPool.size) return

        val question = currentPool[currentIndex]
        val selected = _quizSelectedOptionIndex.value ?: return

        _quizAnswerSubmitted.value = true
        if (selected == question.correctIndex) {
            _quizCorrectCount.value = _quizCorrectCount.value + 1
        }
    }

    fun nextQuizQuestion() {
        val currentIndex = _quizCurrentQuestionIndex.value
        val size = _quizQuestions.value.size

        if (currentIndex < size - 1) {
            _quizCurrentQuestionIndex.value = currentIndex + 1
            _quizSelectedOptionIndex.value = null
            _quizAnswerSubmitted.value = false
        } else {
            // End of quiz quiz score persistence
            _quizIsFinished.value = true
            viewModelScope.launch {
                repository.recordQuizScore(
                    score = _quizCorrectCount.value,
                    total = size
                )
            }
        }
    }

    fun finishQuiz() {
        _quizActive.value = false
        _quizIsFinished.value = false
    }

    // Prompt Playground Sandbox actions
    fun setSandboxRole(option: SandboxOption) {
        _selectedRole.value = option
        _sandboxResultChecked.value = false
        recalculatePromptHealth()
    }

    fun setSandboxContext(option: SandboxOption) {
        _selectedContext.value = option
        _sandboxResultChecked.value = false
        recalculatePromptHealth()
    }

    fun setSandboxConstraint(option: SandboxOption) {
        _selectedConstraint.value = option
        _sandboxResultChecked.value = false
        recalculatePromptHealth()
    }

    fun setUserInputText(text: String) {
        _userInputText.value = text
        _sandboxResultChecked.value = false
        recalculatePromptHealth()
    }

    private fun recalculatePromptHealth() {
        var score = 0
        if (_selectedRole.value.key != "none") score += 25
        if (_selectedContext.value.key != "none") score += 25
        if (_selectedConstraint.value.key != "none") score += 25

        val wordCount = _userInputText.value.split("\\s+".toRegex()).filter { it.isNotBlank() }.size
        if (wordCount > 0) {
            // up to 25 pts for custom textual description depth
            val lengthAddition = (wordCount * 3).coerceAtMost(25)
            score += lengthAddition
        }
        _sandboxScore.value = score
    }

    fun runSandboxCompilation() {
        val role = _selectedRole.value
        val context = _selectedContext.value
        val constraint = _selectedConstraint.value
        val userText = _userInputText.value

        // Assemble full prompt
        val fullPrompt = buildString {
            if (role.key != "none") append("${role.textSnippet}\n\n")
            if (context.key != "none") append("${context.textSnippet}\n\n")
            if (constraint.key != "none") append("${constraint.textSnippet}\n\n")
            if (userText.isNotBlank()) append("User Task Directives:\n\"$userText\"")
        }

        _sandboxResultPrompt.value = fullPrompt

        // Simulate static response tailored exactly to standard combinations
        val rawOutput = buildString {
            when (role.key) {
                "expert_tutor" -> {
                    append("👋 Scholar! Let's examine this prompt request via a visual metaphor.\n\n")
                    append("Think of an LLM neural array like a garden maze: your inputs are pathways we prune to lead directly into clear outcomes. ")
                    if (userText.isNotBlank()) {
                        append("Your specific directive regarding '$userText' asks us to evaluate parameters carefully. ")
                    }
                    append("\n\nHere is a 3-step analogy to master this:\n")
                    append("1. **Data Nodes**: Words represent seeds sown.\n")
                    append("2. **Attention Trimming**: Pruning irrelevant pathways using role limits.\n")
                    append("3. **Squeezed Output**: Pulling the sweet blossom of focused solutions.")
                }
                "code_compiler" -> {
                    append(">>> [KOTLIN RUNTIME DEBUG] Starting compilations...\n")
                    append(">>> STATUS: SECURE (200 OK)\n")
                    append(">>> [LOADED MEMORY CONTEXT]: ${context.label}\n")
                    append(">>> [CONSTRAINT STATE]: ${constraint.label}\n\n")
                    append("fun main() {\n")
                    append("    val promptMetrics = mapOf(\n")
                    append("        \"prompt_strength_percent\" to ${_sandboxScore.value},\n")
                    append("        \"directive_length\" to ${userText.length}\n")
                    append("    )\n")
                    append("    println(\"Prompt successfully processed into latent embeddings.\")\n")
                    append("}")
                }
                "marketing_expert" -> {
                    append("🔥 BOOM! Looking to scale your target metric? 🚀\n\n")
                    append("Get ready for the absolute game-changer. Let's make this go viral! ")
                    if (userText.isNotBlank()) {
                        append("We took your core concept '$userText' and polished it into a glowing digital asset. ")
                    }
                    append("\n\n✨ Slogan: \"EMPOWER.\" Spacious. Mindful. Unstoppable.")
                }
                else -> {
                    append("Hello! Here is the simulated AI response based on your prompt inputs.\n\n")
                    append("Your prompt has a composite rating score of ${_sandboxScore.value}% in our strength index. ")
                    if (userText.isNotBlank()) {
                        append("You instructed me: \"$userText\". ")
                    }
                    append("Try selecting more constraints and structured persona roles in the sandbox tabs above to guide my stylistic format, next-token prediction rules, and focus margins!")
                }
            }
        }

        // Apply formatting constraints
        if (constraint.key == "binary_only") {
            _sandboxResultOutput.value = "YES."
        } else if (constraint.key == "no_jargon") {
            _sandboxResultOutput.value = "🐾 [SIMPLIFIED - Jargon-free Active] 🐾\n\n" +
                    rawOutput.replace("latent embeddings", "computer files")
                        .replace("neural array", "brain connections")
                        .replace("Transformer architecture", "word router")
                        .replace("probability distribution", "guessing game")
        } else if (constraint.key == "bullet_points") {
            _sandboxResultOutput.value = "📋 [BULLET CONSTRAINT APPLIED] 📋\n\n" +
                    "• Bullet 1: Prompt health checked at ${_sandboxScore.value}%.\n" +
                    "• Bullet 2: Role mapped to ${role.label}.\n" +
                    "• Bullet 3: Directives focused on the ${if (userText.isNotBlank()) "user input fields" else "schema presets"}."
        } else {
            _sandboxResultOutput.value = rawOutput
        }

        _sandboxResultChecked.value = true

        // Award some XP once for successful Sandbox experimentation
        viewModelScope.launch {
            repository.awardSandboxXp()
        }
    }

    // Detective actions
    fun selectDetectiveChoice(index: Int) {
        if (!_detectiveChecked.value) {
            _selectedDetectiveChoiceIndex.value = index
        }
    }

    fun submitDetectiveAnswer() {
        val scenario = PracticeRepository.realDetectiveScenarios[_currentDetectiveIndex.value]
        val selected = _selectedDetectiveChoiceIndex.value ?: return

        _detectiveChecked.value = true
        val correct = selected == scenario.correctChoiceIndex
        _detectiveCorrect.value = correct

        if (correct) {
            val newCompleted = _detectiveCompletedIds.value + scenario.id
            _detectiveCompletedIds.value = newCompleted
            viewModelScope.launch {
                repository.awardXp(50) // Give 50 points for solving cases!
            }
        }
    }

    fun nextDetectiveCase() {
        val currentIndex = _currentDetectiveIndex.value
        val size = PracticeRepository.realDetectiveScenarios.size

        if (currentIndex < size - 1) {
            _currentDetectiveIndex.value = currentIndex + 1
            _selectedDetectiveChoiceIndex.value = null
            _detectiveChecked.value = false
            _detectiveCorrect.value = null
        } else {
            // loop back or wrap up
            _currentDetectiveIndex.value = 0
            _selectedDetectiveChoiceIndex.value = null
            _detectiveChecked.value = false
            _detectiveCorrect.value = null
        }
    }


    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val context = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val database = AppDatabase.getDatabase(context)
                val repository = AcademyRepository(database.academyDao())
                AcademyViewModel(repository)
            }
        }
    }
}
