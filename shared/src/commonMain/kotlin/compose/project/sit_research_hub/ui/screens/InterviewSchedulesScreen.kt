
package compose.project.sit_research_hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.project.sit_research_hub.domain.model.AppResult
import compose.project.sit_research_hub.domain.model.InterviewSlot
import compose.project.sit_research_hub.domain.model.Study
import compose.project.sit_research_hub.domain.repository.InterviewRepository
import compose.project.sit_research_hub.domain.repository.StudyRepository
import org.koin.compose.koinInject

@Composable
fun InterviewSchedulesScreen(userId: String, onBack: () -> Unit) {
    val repository = koinInject<InterviewRepository>()
    val studyRepository = koinInject<StudyRepository>()

    var slots by remember { mutableStateOf<List<InterviewSlot>>(emptyList()) }
    var studiesById by remember { mutableStateOf<Map<String, Study>>(emptyMap()) }
    var loadedStudyIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var message by remember { mutableStateOf("Loading schedules…") }

    LaunchedEffect(userId) {
        when (val result = repository.bookedSlots(userId)) {
            is AppResult.Success -> {
                slots = result.data

                if (slots.isEmpty()) {
                    message = "No interview schedules yet."
                } else {
                    message = formatCount(slots.size, "booked interview", "booked interviews")

                    val loaded = mutableMapOf<String, Study>()
                    val attempted = mutableSetOf<String>()

                    slots.map { it.studyId }.distinct().forEach { studyId ->
                        attempted += studyId
                        when (val studyResult = studyRepository.getStudy(studyId)) {
                            is AppResult.Success -> loaded[studyId] = studyResult.data
                            is AppResult.Failure -> Unit
                        }
                    }

                    studiesById = loaded
                    loadedStudyIds = attempted
                }
            }

            is AppResult.Failure -> {
                message = result.error.message
                    ?: "Could not load interview schedules."
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // HEADER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            TextButton(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(
                    horizontal = 10.dp,
                    vertical = 6.dp
                )
            ) {
                Text(
                    "← Back",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Interview Schedules",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        // EXPLANATORY MESSAGE
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(4.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "i",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Text(
                text = "This is where you can view your interview schedules for qualitative researches you have participated in. If you are a researcher conducting a qualitative study, your participants' interview schedules can be viewed directly in the respective research under Your Researches.",
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }

        Text(
            message,
            Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )

        LazyColumn(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (slots.isEmpty() && message == "No interview schedules yet.") {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No booked interviews yet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Once you select an interview slot for a qualitative study, your schedule and researcher details will appear here.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            } else {
                items(slots, key = { it.id }) { slot ->
                    val study = studiesById[slot.studyId]
                    val isStudyResolved = slot.studyId in loadedStudyIds
                    val studyTitle = when {
                        study != null -> study.title
                        isStudyResolved -> "Research title unavailable"
                        else -> "Loading research title…"
                    }
                    val researcherName = when {
                        study != null -> formatParticipantName(study.ownerName, null)
                        isStudyResolved -> "Researcher unavailable"
                        else -> "Loading researcher…"
                    }

                    BookedInterviewCard(
                        studyTitle = studyTitle,
                        researcherName = researcherName,
                        slot = slot
                    )
                }
            }
        }
    }
}

@Composable
private fun BookedInterviewCard(
    studyTitle: String,
    researcherName: String,
    slot: InterviewSlot
) {
    val bookedDateSource = slot.bookedAt ?: slot.createdAt
    val locationText = slot.location.trim().ifBlank { "Location not specified" }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // HEADER ROW: STUDY TYPE EYEBROW + STATUS BADGE
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "QUALITATIVE INTERVIEW",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "Scheduled",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // RESEARCH IDENTITY: TITLE + OWNER / RESEARCHER
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = studyTitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Researcher: $researcherName",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // INTERVIEW LOGISTICS: SCHEDULE, LOCATION, NOTES
            Column(
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalendarIcon(tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = formatInterviewSchedule(slot.startsAt),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LocationPinIcon(tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = locationText,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (slot.notes.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Notes from researcher",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = slot.notes.trim(),
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (!bookedDateSource.isNullOrBlank()) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClockIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = formatBookedOnDate(bookedDateSource),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
