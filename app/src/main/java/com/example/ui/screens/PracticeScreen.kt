package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DetectiveScenario
import com.example.data.model.PracticeRepository
import com.example.data.model.QuizQuestion
import com.example.ui.theme.CheckpointBlue
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberTeal
import com.example.ui.theme.IncorrectRed
import com.example.ui.viewmodel.AcademyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    viewModel: AcademyViewModel,
    modifier: Modifier = Modifier
) {
    val quizActive by viewModel.quizActive.collectAsState()

    if (quizActive) {
        ActiveQuizView(viewModel)
    } else {
        PracticeDashboardView(viewModel, modifier)
    }
}

@Composable
fun PracticeDashboardView(
    viewModel: AcademyViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Quiz, 1 = Prompt Lab, 2 = AI Detective
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Upper Title block
        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp)) {
            Text(
                "Daily Practice Center",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                "Test cognitive limits, design prompts, and inspect ethical bias cases.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        // Standard Tab Selection Bar
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Daily Quiz", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(20.dp)) },
                modifier = Modifier.testTag("tab_quiz")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Prompt Lab", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(20.dp)) },
                modifier = Modifier.testTag("tab_sandbox")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Detective", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(20.dp)) },
                modifier = Modifier.testTag("tab_detective")
            )
        }

        // Active playground render surface with horizontal paddings
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "PracticeTabsAnimation"
            ) { active ->
                when (active) {
                    0 -> RenderQuizIntroTab(viewModel)
                    1 -> RenderPromptSandboxTab(viewModel)
                    2 -> RenderDetectiveTab(viewModel)
                }
            }
        }
    }
}

// ------------------------------------------------------------------------------------------
// TAB 1: DAILY QUIZ INTRO SCREEN
// ------------------------------------------------------------------------------------------
@Composable
fun RenderQuizIntroTab(viewModel: AcademyViewModel) {
    val quizRecords by viewModel.quizRecords.collectAsState()
    val totalQuizzes = quizRecords.size
    val lastScore = quizRecords.firstOrNull()?.score

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .size(120.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Daily Literacy Challenge",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "A fresh 5-question logic pool drawn daily to test model theory, semantic syntax, and prompt engineering rules.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Quick scoreboard Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Quizzes Completed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Text(
                        "$totalQuizzes Completed",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Divider(
                    modifier = Modifier
                        .height(36.dp)
                        .width(1.dp)
                )

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "Past Quiz Score",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Text(
                        if (lastScore != null) "$lastScore / 5 Correct" else "N/A",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (lastScore != null && lastScore >= 4) CorrectGreen else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { viewModel.startDailyQuiz() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("start_quiz_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Begin Daily Quiz Challenge", fontWeight = FontWeight.Bold)
        }
    }
}

// ------------------------------------------------------------------------------------------
// ACTIVE QUIZ INTERFACE VIEW
// ------------------------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveQuizView(viewModel: AcademyViewModel) {
    val questions by viewModel.quizQuestions.collectAsState()
    val currentIndex by viewModel.quizCurrentQuestionIndex.collectAsState()
    val selectedOptionIndex by viewModel.quizSelectedOptionIndex.collectAsState()
    val answerSubmitted by viewModel.quizAnswerSubmitted.collectAsState()
    val correctCount by viewModel.quizCorrectCount.collectAsState()
    val quizFinished by viewModel.quizIsFinished.collectAsState()

    val total = questions.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Literacy Quiz", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.finishQuiz() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Exit Quiz")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (questions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Scaffold
            }

            if (quizFinished) {
                // Final Score Dashboard Render
                QuizFinishedLayout(viewModel, correctCount, total)
                return@Scaffold
            }

            val question = questions[currentIndex]

            // Question Page Metrics progress bar
            val progress = (currentIndex + 1).toFloat() / total
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Question ${currentIndex + 1} of $total",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    question.text,
                    style = MaterialTheme.typography.titleMedium.copy(lineHeight = 22.sp),
                    color = MaterialTheme.colorScheme.onBackground
                )

                // List options
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    question.options.forEachIndexed { optIndex, option ->
                        val isSelected = selectedOptionIndex == optIndex
                        val borderCol = when {
                            answerSubmitted && optIndex == question.correctIndex -> CorrectGreen
                            answerSubmitted && isSelected && selectedOptionIndex != question.correctIndex -> IncorrectRed
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                        }

                        val bgCol = when {
                            answerSubmitted && optIndex == question.correctIndex -> CorrectGreen.copy(alpha = 0.1f)
                            answerSubmitted && isSelected && selectedOptionIndex != question.correctIndex -> IncorrectRed.copy(alpha = 0.1f)
                            isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            else -> MaterialTheme.colorScheme.surface
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(bgCol)
                                .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                                .clickable(!answerSubmitted) { viewModel.selectQuizOption(optIndex) }
                                .padding(16.dp)
                                .testTag("quiz_option_$optIndex"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { if (!answerSubmitted) viewModel.selectQuizOption(optIndex) },
                                enabled = !answerSubmitted
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                option,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )

                            if (answerSubmitted) {
                                if (optIndex == question.correctIndex) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = CorrectGreen)
                                } else if (isSelected && selectedOptionIndex != question.correctIndex) {
                                    Icon(Icons.Default.Cancel, contentDescription = "Incorrect", tint = IncorrectRed)
                                }
                            }
                        }
                    }
                }

                // Answer explanation panel
                AnimatedVisibility(
                    visible = answerSubmitted,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    val wasCorrect = selectedOptionIndex == question.correctIndex

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (wasCorrect) CorrectGreen.copy(alpha = 0.08f) else CheckpointBlue.copy(alpha = 0.08f)
                        ),
                        border = BoxBorder(
                            color = if (wasCorrect) CorrectGreen.copy(alpha = 0.2f) else CheckpointBlue.copy(alpha = 0.2f),
                            width = 1.dp
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (wasCorrect) Icons.Default.Verified else Icons.Default.Info,
                                    contentDescription = null,
                                    tint = if (wasCorrect) CorrectGreen else CheckpointBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (wasCorrect) "Correct Response! +20 XP" else "Guide Explanations",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (wasCorrect) CorrectGreen else CheckpointBlue
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                question.explanation,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Primary Bottom Actions
                if (!answerSubmitted) {
                    Button(
                        onClick = { viewModel.submitQuizAnswer() },
                        enabled = selectedOptionIndex != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_quiz_answer_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Verify Selection", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { viewModel.nextQuizQuestion() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quiz_next_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            if (currentIndex == total - 1) "Finish Quiz" else "Next Question",
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
fun QuizFinishedLayout(
    viewModel: AcademyViewModel,
    correctCount: Int,
    total: Int
) {
    val totalXpGained = correctCount * 20

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(130.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            CyberGold.copy(alpha = 0.3f),
                            Color.Transparent
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = CyberGold,
                modifier = Modifier.size(72.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Daily Quiz Finished!",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            "You got $correctCount of $total questions correct in today's training.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Large award plate
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
            border = BoxBorder(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Study Score Gained",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "+$totalXpGained XP",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = CyberGold, modifier = Modifier.size(16.dp))
                    Text(
                        "Study Streak Kept Active!",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = { viewModel.finishQuiz() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("finish_quiz_exit_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Back to Daily Center", fontWeight = FontWeight.Bold)
        }
    }
}

// ------------------------------------------------------------------------------------------
// TAB 2: PROMPT ENGINEERING SANDBOX (PROMPT LAB)
// ------------------------------------------------------------------------------------------
@Composable
fun RenderPromptSandboxTab(viewModel: AcademyViewModel) {
    val selectedRole by viewModel.selectedRole.collectAsState()
    val selectedContext by viewModel.selectedContext.collectAsState()
    val selectedConstraint by viewModel.selectedConstraint.collectAsState()
    val userInput by viewModel.userInputText.collectAsState()
    val sandboxScore by viewModel.sandboxScore.collectAsState()
    val resultPrompt by viewModel.sandboxResultPrompt.collectAsState()
    val resultOutput by viewModel.sandboxResultOutput.collectAsState()
    val checked by viewModel.sandboxResultChecked.collectAsState()

    var activeOptionMenu by remember { mutableStateOf<String?>(null) } // "role", "context", "constraint" or null

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Text(
                "Structured Prompt Builder",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Construct expert inputs using the 5 tenets of Prompt Engineering. Witness how structural constraint rules reshape latent output statistics.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        // Live Health Meter
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BoxBorder(
                color = when {
                    sandboxScore >= 75 -> CorrectGreen.copy(alpha = 0.5f)
                    sandboxScore >= 50 -> CheckpointBlue.copy(alpha = 0.5f)
                    else -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                },
                width = 1.dp
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Prompt Strength Health Index",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        "$sandboxScore%",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (sandboxScore >= 75) CorrectGreen else MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Progress Bar representation of health score
                LinearProgressIndicator(
                    progress = { sandboxScore.toFloat() / 100 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (sandboxScore >= 75) CorrectGreen else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Diagnostics Coaching rows
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ScoreAuditRow(
                        rule = "Tenet (Role specified): Expert Persona filter applied",
                        active = selectedRole.key != "none",
                        points = 25
                    )
                    ScoreAuditRow(
                        rule = "Tenet (Context provided): Background bounds set",
                        active = selectedContext.key != "none",
                        points = 25
                    )
                    ScoreAuditRow(
                        rule = "Tenet (Formatting Constraints): Strict output rules applied",
                        active = selectedConstraint.key != "none",
                        points = 25
                    )
                    ScoreAuditRow(
                        rule = "Tenet (Custom Task Details): High description detail ratio",
                        active = userInput.isNotBlank(),
                        points = 25
                    )
                }
            }
        }

        // Drop-down selectors for roles, contexts, constraints
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Role Spinner Selector
            SelectorBlock(
                title = "1. Active Persona (Role)",
                activeLabel = selectedRole.label,
                onClick = { activeOptionMenu = if (activeOptionMenu == "role") null else "role" },
                testTag = "selector_role"
            )
            AnimatedVisibility(visible = activeOptionMenu == "role") {
                Card(
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        PracticeRepository.sandboxRoles.forEach { role ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setSandboxRole(role)
                                        activeOptionMenu = null
                                    }
                                    .padding(14.dp)
                                    .testTag("option_role_${role.key}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedRole.key == role.key, onClick = null)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(role.label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    if (role.textSnippet.isNotEmpty()) {
                                        Text(role.textSnippet, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Context Spinner Selector
            SelectorBlock(
                title = "2. Active Background (Context)",
                activeLabel = selectedContext.label,
                onClick = { activeOptionMenu = if (activeOptionMenu == "context") null else "context" },
                testTag = "selector_context"
            )
            AnimatedVisibility(visible = activeOptionMenu == "context") {
                Card(
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        PracticeRepository.sandboxContexts.forEach { context ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setSandboxContext(context)
                                        activeOptionMenu = null
                                    }
                                    .padding(14.dp)
                                    .testTag("option_context_${context.key}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedContext.key == context.key, onClick = null)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(context.label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    if (context.textSnippet.isNotEmpty()) {
                                        Text(context.textSnippet, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Constraint Spinner Selector
            SelectorBlock(
                title = "3. Strict Output Constraints",
                activeLabel = selectedConstraint.label,
                onClick = { activeOptionMenu = if (activeOptionMenu == "constraint") null else "constraint" },
                testTag = "selector_constraint"
            )
            AnimatedVisibility(visible = activeOptionMenu == "constraint") {
                Card(
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        PracticeRepository.sandboxConstraints.forEach { constraint ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setSandboxConstraint(constraint)
                                        activeOptionMenu = null
                                    }
                                    .padding(14.dp)
                                    .testTag("option_constraint_${constraint.key}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedConstraint.key == constraint.key, onClick = null)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(constraint.label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    if (constraint.textSnippet.isNotEmpty()) {
                                        Text(constraint.textSnippet, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // User Direct Task Instructions edit text field
        OutlinedTextField(
            value = userInput,
            onValueChange = { viewModel.setUserInputText(it) },
            label = { Text("4. Custom Task Instruction Directives") },
            placeholder = { Text("e.g. Explain how Room coordinates operations on background threads...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .testTag("sandbox_text_input"),
            shape = RoundedCornerShape(14.dp)
        )

        Button(
            onClick = { viewModel.runSandboxCompilation() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("compile_sandbox_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.PlayCircleFilled, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Compile & Execute Neural Prompt", fontWeight = FontWeight.Bold)
        }

        // Output Result Section
        AnimatedVisibility(
            visible = checked,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Divider()

                Text("Assembled Input Prompt (Slipped to LLM Attention):", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

                // The Prompt assembled
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        resultPrompt,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
                    )
                }

                Text("Simulated Response Output (Latent Generation Feedback):", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

                // Simulated Output block
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        resultOutput,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Earned XP Alert
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CorrectGreen.copy(alpha = 0.08f)),
                    border = BoxBorder(CorrectGreen.copy(alpha = 0.2f), 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CorrectGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Experimentation Successful! +40 XP Study Points Awarded.",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CorrectGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScoreAuditRow(rule: String, active: Boolean, points: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (active) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (active) CorrectGreen else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                modifier = Modifier.size(14.dp)
            )
            Text(
                rule,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            "+$points%",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (active) CorrectGreen else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
        )
    }
}

@Composable
fun SelectorBlock(
    title: String,
    activeLabel: String,
    onClick: () -> Unit,
    testTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                .clickable { onClick() }
                .padding(16.dp)
                .testTag(testTag),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(activeLabel, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onBackground)
            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
        }
    }
}


// ------------------------------------------------------------------------------------------
// TAB 3: ETHICS DETECTIVE SCENARIOS GAME
// ------------------------------------------------------------------------------------------
@Composable
fun RenderDetectiveTab(viewModel: AcademyViewModel) {
    val currentIdx by viewModel.currentDetectiveIndex.collectAsState()
    val selectedChoiceIdx by viewModel.selectedDetectiveChoiceIndex.collectAsState()
    val checked by viewModel.detectiveChecked.collectAsState()
    val isCorrect by viewModel.detectiveCorrect.collectAsState()
    val completedIds by viewModel.detectiveCompletedIds.collectAsState()

    val scenarios = PracticeRepository.realDetectiveScenarios
    if (scenarios.isEmpty()) return
    val scenario = scenarios[currentIdx]

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Text(
                "Ethics & Bias Detective",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Read real-world neural deployment case files. Investigate the training data bias patterns, and recommend proper aligned fixes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        // Active Case File Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CyberGold.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            scenario.category,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = CyberGold),
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        "Case ${currentIdx + 1} of ${scenarios.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    scenario.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    scenario.description,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // The Vetted Evidence highlight box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f))
                        .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Vetted Investigation Evidence:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.secondary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(scenario.evidence, style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                    }
                }
            }
        }

        Text("Analyze Evidence: Recommend Resolution", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

        // Options choices
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            scenario.choices.forEachIndexed { choiceIdx, text ->
                val isSelected = selectedChoiceIdx == choiceIdx
                val borderCol = when {
                    checked && choiceIdx == scenario.correctChoiceIndex -> CorrectGreen
                    checked && isSelected && choiceIdx != scenario.correctChoiceIndex -> IncorrectRed
                    isSelected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                }

                val bgCol = when {
                    checked && choiceIdx == scenario.correctChoiceIndex -> CorrectGreen.copy(alpha = 0.1f)
                    checked && isSelected && choiceIdx != scenario.correctChoiceIndex -> IncorrectRed.copy(alpha = 0.1f)
                    isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    else -> MaterialTheme.colorScheme.surface
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgCol)
                        .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                        .clickable(!checked) { viewModel.selectDetectiveChoice(choiceIdx) }
                        .padding(14.dp)
                        .testTag("detective_choice_$choiceIdx"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { if (!checked) viewModel.selectDetectiveChoice(choiceIdx) },
                        enabled = !checked
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                }
            }
        }

        // Diagnostic complete feedback view
        AnimatedVisibility(
            visible = checked,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            val correct = isCorrect == true

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (correct) CorrectGreen.copy(alpha = 0.08f) else CheckpointBlue.copy(alpha = 0.08f)),
                border = BoxBorder(if (correct) CorrectGreen.copy(alpha = 0.2f) else CheckpointBlue.copy(alpha = 0.2f), 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (correct) Icons.Default.CheckCircle else Icons.Default.Info,
                            contentDescription = null,
                            tint = if (correct) CorrectGreen else CheckpointBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (correct) "Alignment Approved! +50 XP" else "Investigation Coaching",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (correct) CorrectGreen else CheckpointBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        scenario.feedback,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Action triggers
        if (!checked) {
            Button(
                onClick = { viewModel.submitDetectiveAnswer() },
                enabled = selectedChoiceIdx != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_detective_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Lock Ethical Diagnosis", fontWeight = FontWeight.Bold)
            }
        } else {
            Button(
                onClick = { viewModel.nextDetectiveCase() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("detective_next_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    if (currentIdx == scenarios.size - 1) "Restart Scenario Cycle" else "Load Next Case File",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.Default.ArrowForward, contentDescription = null)
            }
        }
    }
}
