package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LessonPage
import com.example.ui.theme.CheckpointBlue
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.IncorrectRed
import com.example.ui.viewmodel.AcademyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveLessonScreen(
    viewModel: AcademyViewModel,
    modifier: Modifier = Modifier
) {
    val lesson by viewModel.selectedLesson.collectAsState()
    val pageIndex by viewModel.lessonPageIndex.collectAsState()

    val currentLesson = lesson ?: return
    val pages = currentLesson.pages
    if (pageIndex >= pages.size) return
    val currentPage = pages[pageIndex]

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        currentLesson.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.handleBackNavigation() },
                        modifier = Modifier.testTag("close_lesson_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Exit Tutorial")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            LessonBottomNavigationRow(
                viewModel = viewModel,
                totalPages = pages.size,
                currentIndex = pageIndex,
                currentPage = currentPage
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Page completion linear progress indicator
            val progress = (pageIndex + 1).toFloat() / pages.size
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    "Page ${pageIndex + 1} of ${pages.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }

            // Animated content transition for smooth page switching
            AnimatedContent(
                targetState = currentPage,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "LessonPageAnimation",
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) { page ->
                when (page) {
                    is LessonPage.ContentPage -> RenderContentPage(page)
                    is LessonPage.CheckpointPage -> RenderCheckpointPage(viewModel, page)
                }
            }
        }
    }
}

@Composable
fun RenderContentPage(page: LessonPage.ContentPage) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                page.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            if (page.subtitle.isNotEmpty()) {
                Text(
                    page.subtitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        page.paragraphs.forEach { para ->
            Text(
                para,
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = 22.sp,
                    fontSize = 15.sp
                ),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
            )
        }

        page.tip?.let { tip ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)
                ),
                border = BoxBorder(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                    width = 1.dp
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Lightbulb,
                        contentDescription = "Pro Tip",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            "Spark Idea",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            tip,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RenderCheckpointPage(
    viewModel: AcademyViewModel,
    page: LessonPage.CheckpointPage
) {
    val scrollState = rememberScrollState()
    val selectedIndex by viewModel.selectedAnswerIndex.collectAsState()
    val checked by viewModel.checkpointChecked.collectAsState()
    val isCorrect by viewModel.checkpointIsCorrect.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                page.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = CheckpointBlue
            )
            Text(
                "Verify your comprehension before moving forward.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        Text(
            page.questionText,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
            color = MaterialTheme.colorScheme.onBackground
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            page.options.forEachIndexed { index, option ->
                val isSelected = selectedIndex == index
                val borderCol = when {
                    checked && index == page.correctAnswerIndex -> CorrectGreen
                    checked && isSelected && !isCorrect -> IncorrectRed
                    isSelected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                }

                val bgCol = when {
                    checked && index == page.correctAnswerIndex -> CorrectGreen.copy(alpha = 0.12f)
                    checked && isSelected && !isCorrect -> IncorrectRed.copy(alpha = 0.12f)
                    isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    else -> MaterialTheme.colorScheme.surface
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgCol)
                        .border(1.dp, borderCol, RoundedCornerShape(12.dp))
                        .clickable(!checked) { viewModel.selectCheckpointAnswer(index) }
                        .padding(16.dp)
                        .testTag("checkpoint_option_$index"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { if (!checked) viewModel.selectCheckpointAnswer(index) },
                        enabled = !checked
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        option,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )

                    if (checked) {
                        if (index == page.correctAnswerIndex) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = CorrectGreen)
                        } else if (isSelected && !isCorrect) {
                            Icon(Icons.Default.Cancel, contentDescription = "Incorrect", tint = IncorrectRed)
                        }
                    }
                }
            }
        }

        // Animated explanation block appearing only after checking answers
        AnimatedVisibility(
            visible = checked,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCorrect) CorrectGreen.copy(alpha = 0.08f) else CheckpointBlue.copy(alpha = 0.08f)
                ),
                border = BoxBorder(
                    color = if (isCorrect) CorrectGreen.copy(alpha = 0.2f) else CheckpointBlue.copy(alpha = 0.2f),
                    width = 1.dp
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Default.Verified else Icons.Default.Info,
                            contentDescription = null,
                            tint = if (isCorrect) CorrectGreen else CheckpointBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (isCorrect) "Excellent Work! +20 XP" else "Explanatory Guide",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isCorrect) CorrectGreen else CheckpointBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        page.explanation,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
fun LessonBottomNavigationRow(
    viewModel: AcademyViewModel,
    totalPages: Int,
    currentIndex: Int,
    currentPage: LessonPage
) {
    val selectedIndex by viewModel.selectedAnswerIndex.collectAsState()
    val checked by viewModel.checkpointChecked.collectAsState()

    Surface(
        tonalElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (currentPage) {
                is LessonPage.ContentPage -> {
                    Button(
                        onClick = { viewModel.nextLessonPage() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("next_page_button")
                    ) {
                        Text(if (currentIndex == totalPages - 1) "Complete Lesson" else "Continue Lesson")
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                }
                is LessonPage.CheckpointPage -> {
                    if (!checked) {
                        Button(
                            onClick = { viewModel.verifyCheckpointAnswer() },
                            enabled = selectedIndex != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("check_answer_button")
                        ) {
                            Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verify Selection")
                        }
                    } else {
                        Button(
                            onClick = { viewModel.nextLessonPage() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("checkpoint_continue_button")
                        ) {
                            Text(if (currentIndex == totalPages - 1) "Complete Lesson" else "Continue Lesson")
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.ChevronRight, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}

// Custom Border Helper Composable to bypass standard Compose border drawing anomalies on older APIs
@Composable
fun BoxBorder(color: Color, width: androidx.compose.ui.unit.Dp) =
    androidx.compose.foundation.BorderStroke(width, color)
