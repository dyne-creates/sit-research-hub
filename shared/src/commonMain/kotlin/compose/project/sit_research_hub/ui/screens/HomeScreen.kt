
package compose.project.sit_research_hub.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.project.sit_research_hub.domain.model.AppResult
import compose.project.sit_research_hub.domain.model.EligibilityResult
import compose.project.sit_research_hub.domain.model.StudentProfile
import compose.project.sit_research_hub.domain.model.Study
import compose.project.sit_research_hub.domain.model.StudyType
import compose.project.sit_research_hub.domain.usecase.CheckEligibilityUseCase
import compose.project.sit_research_hub.presentation.home.HomeViewModel
import compose.project.sit_research_hub.ui.components.BottomBar
import compose.project.sit_research_hub.ui.components.BottomNavTab
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.LaunchedEffect
import org.koin.compose.koinInject


@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    userId: String = "",
    profile: StudentProfile? = null,
    onNotify: (String) -> Unit,
    onResearchClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onYourResearchesClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val checkEligibility = koinInject<CheckEligibilityUseCase>()
    var query by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var eligibleOnly by remember { mutableStateOf(false) }
    var restrictedStudy by remember { mutableStateOf<Study?>(null) }

    val visibleStudies = viewModel.visibleStudies.collectAsState().value
    val refreshResult = viewModel.refreshResult.collectAsState().value
    var refreshButtonPressed by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .weight(1f)
                .background(MaterialTheme.colorScheme.background)
        ) {

            // HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Research Hub",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = "Discover and participate in student research",
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }

                // PROFILE BUTTON
                IconButton(
                    onClick = onProfileClick,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f),
                            CircleShape
                        )
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        // Profile head
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onPrimary)
                        )

                        // Profile shoulders
                        Box(
                            modifier = Modifier
                                .width(21.dp)
                                .height(11.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 12.dp,
                                        topEnd = 12.dp
                                    )
                                )
                                .background(MaterialTheme.colorScheme.onPrimary)
                        )
                    }
                }
            }

            // MAIN CONTENT
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 18.dp)
            ) {
                Text(
                    text = "Explore studies",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "Find research studies that match your interests and eligibility.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // SEARCH
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        viewModel.updateQuery(it)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = {
                        Text("Search research studies...")
                    },
                    leadingIcon = {
                        Text(
                            text = "⌕",
                            fontSize = 23.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                )

                Spacer(modifier = Modifier.height(18.dp))

                // FILTERS
                Text(
                    text = "Research type",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(9.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        text = "All",
                        selected = selectedType == null
                    ) {
                        selectedType = null
                        viewModel.updateType(null)
                    }

                    FilterChip(
                        text = "Qualitative",
                        selected = selectedType == "Qualitative"
                    ) {
                        selectedType = "Qualitative"
                        viewModel.updateType(StudyType.QUALITATIVE)
                    }

                    FilterChip(
                        text = "Quantitative",
                        selected = selectedType == "Quantitative"
                    ) {
                        selectedType = "Quantitative"
                        viewModel.updateType(StudyType.QUANTITATIVE)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // ELIGIBILITY FILTER
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = eligibleOnly,
                        onCheckedChange = {
                            eligibleOnly = it
                            viewModel.updateEligibleOnly(it)
                        }
                    )

                    Column {
                        Text(
                            text = "Show eligible studies only",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = "Filter studies based on your eligibility",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))


// AVAILABLE STUDIES HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Available studies",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${visibleStudies.size} studies found",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            refreshButtonPressed = true
                            viewModel.refresh()
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(
                            horizontal = 10.dp,
                            vertical = 8.dp
                        )
                    ) {
                        Text(
                            text = "Refresh",
                            fontSize = 11.sp
                        )
                    }
                }


                Spacer(modifier = Modifier.height(12.dp))

                // OFFLINE MESSAGE
// REFRESH FEEDBACK
                LaunchedEffect(refreshResult) {
                    if (refreshButtonPressed && refreshResult != null) {
                        when (refreshResult) {
                            is AppResult.Success -> onNotify("Research refreshed.")
                            is AppResult.Failure -> onNotify(
                                "You're viewing saved studies offline."
                            )
                            null -> Unit
                        }

                        refreshButtonPressed = false
                    }
                }

                // STUDY CARDS
                if (visibleStudies.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 20.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "⌕",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 34.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "No studies found",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Try changing your search or filters to find other studies.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                } else {
                    visibleStudies.forEach { study ->
                        val isEligible = remember(study, userId, profile) {
                            profile == null ||
                                study.ownerId == userId ||
                                checkEligibility(study, profile) is EligibilityResult.Eligible
                        }

                        ResearchCard(
                            study = study,
                            isEligible = isEligible,
                            onReadMore = {
                                if (isEligible) {
                                    onResearchClick(study.id)
                                } else {
                                    restrictedStudy = study
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // BOTTOM NAVIGATION
            BottomBar(
                selectedTab = BottomNavTab.HOME,
                onHomeClick = {},
                onResearchesClick = onYourResearchesClick,
                onSettingsClick = onSettingsClick
            )
        }
    }

    restrictedStudy?.let { blocked ->
        val requirementText = formatEligibility(blocked).replaceFirstChar { it.lowercase() }
        val profileSummary = profile?.let { "${it.program} · ${it.yearLevel}" } ?: "your current profile"
        AlertDialog(
            onDismissRequest = { restrictedStudy = null },
            title = {
                Text(
                    text = "Not Eligible to Participate",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "\"${blocked.title}\" is restricted and $requirementText. " +
                        "Your current academic profile ($profileSummary) does not meet the eligibility criteria, " +
                        "so its content and questionnaire cannot be opened.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { restrictedStudy = null },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Close")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun FilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface
            )
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ResearchCard(
    study: Study,
    isEligible: Boolean = true,
    onReadMore: () -> Unit
) {
    val dateAdded = study.createdAt
        .take(10)
        .split("-")
        .let { parts ->
            if (parts.size == 3) {
                "${parts[1]}-${parts[2]}-${parts[0]}"
            } else {
                "Date unavailable"
            }
        }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(
                if (isEligible) MaterialTheme.colorScheme.surface
                else MaterialTheme.colorScheme.surfaceContainerLow
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(15.dp)
            )
            .clickable(onClick = onReadMore)
            .padding(15.dp)
    ) {
        // Dim only the title and body when ineligible so the footer notice stays crisp and readable.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = if (isEligible) 1f else 0.58f }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = study.title,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.tertiary)
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = study.type.name.lowercase().replaceFirstChar { it.uppercase() },
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "RESPONDENT REQUIREMENTS",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = formatEligibility(study),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                lineHeight = 17.sp
            )

            // DATE ADDED
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Date Added: $dateAdded",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (isEligible) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "View study  →",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LockIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant)

                Text(
                    text = "Not eligible for your program or year",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun LockIcon(tint: Color) {
    Canvas(modifier = Modifier.size(14.dp)) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height
        val shackle = Path().apply {
            moveTo(w * 0.30f, h * 0.45f)
            lineTo(w * 0.30f, h * 0.31f)
            cubicTo(w * 0.30f, h * 0.14f, w * 0.70f, h * 0.14f, w * 0.70f, h * 0.31f)
            lineTo(w * 0.70f, h * 0.45f)
        }
        drawPath(shackle, color = tint, style = stroke)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.18f, h * 0.45f),
            size = Size(w * 0.64f, h * 0.43f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = stroke
        )
    }
}

private fun formatEligibility(study: Study): String {
    val eligibility = study.eligibility
    val programs = eligibility.programs
    val years = eligibility.yearLevels.distinct().sorted()

    val programOrder = listOf("BSIT", "BSCS", "BSCPE", "ACT-MM")

    val sortedPrograms = programs.sortedBy {
        val index = programOrder.indexOf(it)
        if (index == -1) Int.MAX_VALUE else index
    }

    val programText = if (programs.isEmpty()) {
        "all programs"
    } else {
        sortedPrograms.joinToString("/")
    }

    val allYears = if (programs == listOf("ACT-MM")) {
        setOf(1, 2)
    } else {
        setOf(1, 2, 3, 4)
    }

    val yearText = if (
        years.isEmpty() || years.toSet() == allYears
    ) {
        "all year levels"
    } else {
        val yearLabels = years.map { year ->
            when (year) {
                1 -> "1st"
                2 -> "2nd"
                3 -> "3rd"
                else -> "${year}th"
            }
        }

        "${yearLabels.joinToString(" and ")} year students"
    }

    return "Open to $yearText in $programText"
}