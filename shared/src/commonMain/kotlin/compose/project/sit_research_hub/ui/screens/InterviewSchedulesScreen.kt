
package compose.project.sit_research_hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.project.sit_research_hub.domain.model.AppResult
import compose.project.sit_research_hub.domain.model.InterviewSlot
import compose.project.sit_research_hub.domain.model.Study
import compose.project.sit_research_hub.domain.repository.InterviewRepository
import compose.project.sit_research_hub.domain.repository.StudyRepository
import org.koin.compose.koinInject
import androidx.compose.ui.Alignment

@Composable
fun InterviewSchedulesScreen(userId: String, onBack: () -> Unit) {
    val repository = koinInject<InterviewRepository>()
    val studyRepository = koinInject<StudyRepository>()

    var slots by remember { mutableStateOf<List<InterviewSlot>>(emptyList()) }
    var studyTitles by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var message by remember { mutableStateOf("Loading schedules…") }

    LaunchedEffect(userId) {
        when (val result = repository.bookedSlots(userId)) {
            is AppResult.Success -> {
                slots = result.data

                if (slots.isEmpty()) {
                    message = "No interview schedules yet."
                } else {
                    message = "${slots.size} booked interview(s)"

                    val titles = mutableMapOf<String, String>()

                    slots.map { it.studyId }.distinct().forEach { studyId ->
                        when (val studyResult = studyRepository.getStudy(studyId)) {
                            is AppResult.Success -> {
                                titles[studyId] = studyResult.data.title
                            }
                            is AppResult.Failure -> {
                                titles[studyId] = "Research title unavailable"
                            }
                        }
                    }

                    studyTitles = titles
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
                contentPadding = PaddingValues(
                    horizontal = 0.dp,
                    vertical = 4.dp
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
            items(slots, key = { it.id }) { slot ->
                ElevatedCard(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = studyTitles[slot.studyId]
                                ?: "Loading research title…",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        HorizontalDivider()

                        Text(
                            slot.startsAt.replace('T', ' '),
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(slot.location)

                        if (slot.notes.isNotBlank()) {
                            Text(
                                slot.notes,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
