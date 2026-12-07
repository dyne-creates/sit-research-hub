
package compose.project.sit_research_hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.project.sit_research_hub.domain.model.*
import compose.project.sit_research_hub.domain.repository.StudyRepository
import compose.project.sit_research_hub.domain.repository.InterviewRepository
import compose.project.sit_research_hub.domain.usecase.SubmitResponseUseCase
import compose.project.sit_research_hub.domain.usecase.CreateInterviewSlotUseCase
import compose.project.sit_research_hub.domain.usecase.ChooseInterviewSlotUseCase
import compose.project.sit_research_hub.ui.theme.ResearchBlue
import compose.project.sit_research_hub.ui.theme.ResearchPaleBlue
import org.koin.compose.koinInject
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import compose.project.sit_research_hub.domain.usecase.CheckEligibilityUseCase
import compose.project.sit_research_hub.domain.repository.SubmissionRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyDetailScreen(
    researchId: String,
    userId: String,
    profile: StudentProfile,
    onBackClick: () -> Unit,
    onNotify: (String) -> Unit
) {
    val studies = koinInject<StudyRepository>()
    val submit = koinInject<SubmitResponseUseCase>()
    val interviews = koinInject<InterviewRepository>()
    val createSlot = koinInject<CreateInterviewSlotUseCase>()
    val chooseSlot = koinInject<ChooseInterviewSlotUseCase>()

    val scope = rememberCoroutineScope()

    var study by remember(researchId) { mutableStateOf<Study?>(null) }
    var loadError by remember(researchId) { mutableStateOf<String?>(null) }
    var sending by remember { mutableStateOf(false) }

    var slots by remember(researchId) {
        mutableStateOf<List<InterviewSlot>>(emptyList())
    }

    var showResponseSuccess by remember(researchId) {
        mutableStateOf(false)
    }

    var showInterviewSuccess by remember(researchId) {
        mutableStateOf(false)
    }

    var interviewDate by remember { mutableStateOf("") }
    var interviewTime by remember { mutableStateOf("") }
    var interviewLocation by remember { mutableStateOf("") }
    var interviewNotes by remember { mutableStateOf("") }

    var showInterviewDatePicker by remember { mutableStateOf(false) }
    var showInterviewTimePicker by remember { mutableStateOf(false) }
    val checkEligibility = koinInject<CheckEligibilityUseCase>()
    val submissions = koinInject<SubmissionRepository>()

    val answers = remember(researchId) {
        mutableStateMapOf<String, List<String>>()
    }
    var accessStatus by remember(researchId) {
        mutableStateOf<StudyAccess?>(null)
    }

    LaunchedEffect(researchId) {
        when (val result = studies.getEligibleStudy(researchId, userId, profile)) {
            is AppResult.Success -> {
                study = result.data
                val hasParticipated = submissions.hasParticipated(researchId)

                accessStatus = checkEligibility.access(
                    result.data,
                    userId,
                    profile,
                    hasParticipated
                )

                val canLoadSlots = result.data.ownerId == userId ||
                    accessStatus !is StudyAccess.NotEligible
                if (result.data.type == StudyType.QUALITATIVE && canLoadSlots) {
                    when (val slotResult = interviews.slots(researchId)) {
                        is AppResult.Success -> slots = slotResult.data

                        is AppResult.Failure -> {
                            onNotify(slotResult.error.message ?: "Unable to load interview slots.")
                        }
                    }
                }
            }

            is AppResult.Failure -> {
                loadError = result.error.message
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // TOP BAR
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBackClick,
                    modifier = Modifier.height(36.dp),
                    contentPadding = PaddingValues(
                        horizontal = 8.dp,
                        vertical = 4.dp
                    )
                ) {
                    Text(
                        text = "←  Back",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        val item = study

        if (item == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (loadError == null) {
                    CircularProgressIndicator()

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "Loading study...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        "Unable to load study",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        loadError.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        } else {
            val isOwner = item.ownerId == userId
            val syncEligibility = remember(item, profile) { checkEligibility(item, profile) }
            val notEligibleReason = (accessStatus as? StudyAccess.NotEligible)?.reason
                ?: (syncEligibility as? EligibilityResult.NotEligible)?.reason
            val blockedByEligibility = !isOwner && notEligibleReason != null

            if (blockedByEligibility) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = "Not Eligible",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }

                            Text(
                                text = "Access Restricted",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = "You are not eligible to view or respond to \"${item.title}\". ${notEligibleReason.orEmpty()}",
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Button(
                                onClick = onBackClick,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Back to Studies")
                            }
                        }
                    }
                }
            } else {

            // SCROLLABLE CONTENT
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                // RESPONDENT ACCESS NOTICE
                when (val access = accessStatus) {
                    StudyAccess.AlreadyAnswered -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = ResearchPaleBlue,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "You have already answered this study.",
                                modifier = Modifier.padding(16.dp),
                                color = ResearchBlue,
                                fontSize = 14.sp
                            )
                        }
                    }

                    is StudyAccess.NotEligible -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = ResearchPaleBlue,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "You are not eligible to respond to this study.",
                                    color = ResearchBlue,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    text = access.reason,
                                    color = ResearchBlue,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    else -> Unit
                }

                // STUDY INFORMATION
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = item.type.label,
                            modifier = Modifier.padding(
                                horizontal = 11.dp,
                                vertical = 6.dp
                            ),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = "Research by ${item.ownerName}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 26.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // ELIGIBILITY REQUIREMENTS
                if (item.eligibility.description.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Respondent requirements",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                item.eligibility.description,
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // RESPONDENT PRIVACY NOTICE
                if (
                    item.type == StudyType.QUALITATIVE ||
                    item.type == StudyType.QUANTITATIVE
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "ℹ",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            Text(
                                text = if (item.type == StudyType.QUALITATIVE) {
                                    "For qualitative studies, your name and email address " +
                                            "will be recorded to facilitate communication and interview scheduling. " +
                                            "Your responses will remain confidential."
                                } else {
                                    "Your responses are fully anonymous. Your identity " +
                                            "will not be shared with the researcher."
                                },
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // QUANTITATIVE QUESTIONS
                if (item.type == StudyType.QUANTITATIVE) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Research questions",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Read each question carefully and provide your response.",
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        item.questions.forEachIndexed { index, question ->
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(18.dp)
                                ) {
                                    Text(
                                        "QUESTION ${index + 1}",
                                        fontSize = 13.sp,
                                        letterSpacing = 0.8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Text(
                                        text = question.text +
                                                if (question.isRequired) " *" else "",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontSize = 19.sp,
                                        lineHeight = 28.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    when (question.type) {

                                        // MULTIPLE CHOICE
                                        QuestionType.MULTIPLE_CHOICE -> {
                                            question.options.forEach { option ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            answers[question.id] = listOf(option)
                                                        }
                                                        .padding(vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    RadioButton(
                                                        selected = answers[question.id]
                                                            ?.contains(option) == true,
                                                        onClick = {
                                                            answers[question.id] = listOf(option)
                                                        }
                                                    )

                                                    Text(
                                                        text = option,
                                                        modifier = Modifier.padding(start = 10.dp),
                                                        fontSize = 17.sp,
                                                        lineHeight = 24.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }

                                        // CHECKBOX
                                        QuestionType.CHECKBOX -> {
                                            question.options.forEach { option ->
                                                val selected =
                                                    option in answers[question.id].orEmpty()

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            answers[question.id] =
                                                                if (selected) {
                                                                    answers[question.id]
                                                                        .orEmpty() - option
                                                                } else {
                                                                    answers[question.id]
                                                                        .orEmpty() + option
                                                                }
                                                        }
                                                        .padding(vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Checkbox(
                                                        checked = selected,
                                                        onCheckedChange = { checked ->
                                                            answers[question.id] =
                                                                if (checked) {
                                                                    answers[question.id]
                                                                        .orEmpty() + option
                                                                } else {
                                                                    answers[question.id]
                                                                        .orEmpty() - option
                                                                }
                                                        }
                                                    )

                                                    Text(
                                                        text = option,
                                                        modifier = Modifier.padding(start = 10.dp),
                                                        fontSize = 17.sp,
                                                        lineHeight = 24.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }

                                        // RATING SCALE
                                        QuestionType.RATING_SCALE -> {
                                            Text(
                                                "Select a rating",
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                (1..question.ratingMax).forEach { value ->
                                                    val interactionSource = remember {
                                                        MutableInteractionSource()
                                                    }

                                                    val isHovered by interactionSource
                                                        .collectIsHoveredAsState()

                                                    val selected = answers[question.id]
                                                        ?.firstOrNull() == value.toString()

                                                    FilterChip(
                                                        selected = selected,
                                                        onClick = {
                                                            answers[question.id] =
                                                                listOf(value.toString())
                                                        },
                                                        interactionSource = interactionSource,
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            containerColor = if (isHovered) {
                                                                ResearchPaleBlue
                                                            } else {
                                                                MaterialTheme.colorScheme.surface
                                                            },
                                                            labelColor = ResearchBlue,
                                                            selectedContainerColor = ResearchBlue,
                                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                                        ),
                                                        label = {
                                                            Text(
                                                                value.toString(),
                                                                fontSize = 17.sp
                                                            )
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        // SHORT ANSWER
                                        QuestionType.SHORT_ANSWER -> {
                                            OutlinedTextField(
                                                value = answers[question.id]
                                                    ?.firstOrNull().orEmpty(),
                                                onValueChange = {
                                                    answers[question.id] = listOf(it)
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                textStyle = LocalTextStyle.current.copy(
                                                    fontSize = 17.sp
                                                ),
                                                placeholder = {
                                                    Text(
                                                        "Enter your answer...",
                                                        fontSize = 17.sp
                                                    )
                                                },
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                        }

                                        // PARAGRAPH
                                        QuestionType.PARAGRAPH -> {
                                            OutlinedTextField(
                                                value = answers[question.id]
                                                    ?.firstOrNull().orEmpty(),
                                                onValueChange = {
                                                    answers[question.id] = listOf(it)
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                minLines = 4,
                                                textStyle = LocalTextStyle.current.copy(
                                                    fontSize = 17.sp,
                                                    lineHeight = 26.sp
                                                ),
                                                placeholder = {
                                                    Text(
                                                        "Write your response here...",
                                                        fontSize = 17.sp
                                                    )
                                                },
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // QUALITATIVE INTERVIEW SCHEDULE
                if (item.type == StudyType.QUALITATIVE) {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "Interview schedule",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    "Available interview times and meeting details.",
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // RESEARCHER: ADD INTERVIEW SLOT
                            if (isOwner) {
                                Text(
                                    "Add an interview slot",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )

                                // INTERVIEW DATE PICKER FIELD
                                OutlinedTextField(
                                    value = interviewDate
                                        .takeIf { it.isNotBlank() }
                                        ?.let { date ->
                                            val parsed =
                                                kotlinx.datetime.LocalDate.parse(date)

                                            "${(parsed.month.ordinal + 1).toString().padStart(2, '0')}-" +
                                                    "${parsed.day.toString().padStart(2, '0')}-" +
                                                    parsed.year
                                        } ?: "",
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Interview date") },
                                    placeholder = { Text("MM-DD-YYYY") },
                                    trailingIcon = {
                                        TextButton(
                                            onClick = {
                                                showInterviewDatePicker = true
                                            }
                                        ) {
                                            Text("Choose")
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp)
                                )

                                // INTERVIEW TIME PICKER FIELD
                                OutlinedTextField(
                                    value = interviewTime
                                        .takeIf { it.isNotBlank() }
                                        ?.let { time ->
                                            val parts = time.split(":")
                                            val hour = parts[0].toInt()
                                            val minute = parts[1]
                                            val period = if (hour >= 12) "PM" else "AM"

                                            val hour12 = when (hour % 12) {
                                                0 -> 12
                                                else -> hour % 12
                                            }

                                            "${hour12.toString().padStart(2, '0')}:$minute $period"
                                        } ?: "",
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Interview time") },
                                    placeholder = { Text("hh:mm AM/PM") },
                                    trailingIcon = {
                                        TextButton(
                                            onClick = {
                                                showInterviewTimePicker = true
                                            }
                                        ) {
                                            Text("Choose")
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp)
                                )

                                // LOCATION
                                OutlinedTextField(
                                    value = interviewLocation,
                                    onValueChange = {
                                        interviewLocation = it
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = {
                                        Text("Location or meeting link")
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp)
                                )

                                // NOTES (OPTIONAL)
                                OutlinedTextField(
                                    value = interviewNotes,
                                    onValueChange = {
                                        interviewNotes = it
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = {
                                        Text("Notes (optional)")
                                    },
                                    placeholder = {
                                        Text("Additional instructions for respondents")
                                    },
                                    minLines = 2,
                                    shape = RoundedCornerShape(10.dp)
                                )

                                // ADD INTERVIEW SLOT BUTTON
                                Button(
                                    onClick = {
                                        if (
                                            interviewDate.isBlank() ||
                                            interviewTime.isBlank() ||
                                            interviewLocation.isBlank()
                                        ) {
                                            onNotify("Please choose a date and time and enter a location.")
                                        } else {
                                            scope.launch {

                                                val parsedDate =
                                                    kotlinx.datetime.LocalDate.parse(interviewDate)

                                                val formattedDate =
                                                    "${(parsedDate.month.ordinal + 1).toString().padStart(2, '0')}-" +
                                                            "${parsedDate.day.toString().padStart(2, '0')}-" +
                                                            parsedDate.year

                                                val timeParts = interviewTime.split(":")
                                                val hour24 = timeParts[0].toInt()
                                                val minute = timeParts[1]

                                                val period = if (hour24 >= 12) "PM" else "AM"

                                                val hour12 = when (hour24 % 12) {
                                                    0 -> 12
                                                    else -> hour24 % 12
                                                }

                                                val formattedTime =
                                                    "${hour12.toString().padStart(2, '0')}:$minute $period"

                                                when (
                                                    val result = createSlot(
                                                        item,
                                                        formattedDate,
                                                        formattedTime,
                                                        interviewLocation,
                                                        interviewNotes
                                                    )
                                                ) {
                                                    is AppResult.Success -> {
                                                        slots = slots + result.data
                                                        onNotify("Interview slot added.")

                                                        interviewDate = ""
                                                        interviewTime = ""
                                                        interviewLocation = ""
                                                        interviewNotes = ""
                                                    }

                                                    is AppResult.Failure -> {
                                                        onNotify(
                                                            result.error.message ?: "Something went wrong."
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Add interview slot")
                                }

                                // DATE PICKER DIALOG
                                if (showInterviewDatePicker) {
                                    val today = kotlin.time.Clock.System.now()
                                        .toLocalDateTime(TimeZone.currentSystemDefault())
                                        .date

                                    val datePickerState = rememberDatePickerState(
                                        selectableDates = object : SelectableDates {
                                            override fun isSelectableDate(
                                                utcTimeMillis: Long
                                            ): Boolean {
                                                val date = kotlin.time.Instant
                                                    .fromEpochMilliseconds(utcTimeMillis)
                                                    .toLocalDateTime(TimeZone.UTC)
                                                    .date

                                                return date >= today
                                            }
                                        }
                                    )

                                    DatePickerDialog(
                                        onDismissRequest = {
                                            showInterviewDatePicker = false
                                        },
                                        confirmButton = {
                                            TextButton(
                                                onClick = {
                                                    val selectedMillis =
                                                        datePickerState.selectedDateMillis

                                                    if (selectedMillis != null) {
                                                        val selectedDate = Instant
                                                            .fromEpochMilliseconds(
                                                                selectedMillis
                                                            )
                                                            .toLocalDateTime(TimeZone.UTC)
                                                            .date

                                                        if (selectedDate >= today) {
                                                            interviewDate =
                                                                selectedDate.toString()
                                                        }
                                                    }

                                                    showInterviewDatePicker = false
                                                }
                                            ) {
                                                Text("Confirm")
                                            }
                                        },
                                        dismissButton = {
                                            TextButton(
                                                onClick = {
                                                    showInterviewDatePicker = false
                                                }
                                            ) {
                                                Text("Cancel")
                                            }
                                        }
                                    ) {
                                        DatePicker(state = datePickerState)
                                    }
                                }

                                // TIME PICKER DIALOG
                                if (showInterviewTimePicker) {
                                    val currentTime = interviewTime.split(":")

                                    val timePickerState = rememberTimePickerState(
                                        initialHour = currentTime
                                            .getOrNull(0)?.toIntOrNull() ?: 9,
                                        initialMinute = currentTime
                                            .getOrNull(1)?.take(2)?.toIntOrNull() ?: 0,
                                        is24Hour = false
                                    )

                                    AlertDialog(
                                        onDismissRequest = {
                                            showInterviewTimePicker = false
                                        },
                                        title = {
                                            Text("Select interview time")
                                        },
                                        text = {
                                            TimePicker(state = timePickerState)
                                        },
                                        confirmButton = {
                                            TextButton(
                                                onClick = {
                                                    interviewTime =
                                                        "${timePickerState.hour.toString().padStart(2, '0')}:" +
                                                                timePickerState.minute.toString().padStart(2, '0')

                                                    showInterviewTimePicker = false
                                                }
                                            ) {
                                                Text("Confirm")
                                            }
                                        },
                                        dismissButton = {
                                            TextButton(
                                                onClick = {
                                                    showInterviewTimePicker = false
                                                }
                                            ) {
                                                Text("Cancel")
                                            }
                                        }
                                    )
                                }
                            }

                            HorizontalDivider()

                            Text(
                                "Available times",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )

                            if (slots.isEmpty()) {
                                Text(
                                    "No interview times are available yet.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // INTERVIEW SLOT LIST
                            slots.forEach { slot ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.tertiary,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = formatInterviewSchedule(slot.startsAt),
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onTertiary
                                            )

                                            Text(
                                                text = slot.location,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onTertiary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            if (slot.notes.isNotBlank()) {
                                                Text(
                                                    text = "Notes: ${slot.notes.trim()}",
                                                    fontSize = 11.sp,
                                                    lineHeight = 16.sp,
                                                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.82f)
                                                )
                                            }
                                        }

                                        // RESEARCHER: REMOVE SLOT
                                        if (isOwner) {
                                            Column(
                                                horizontalAlignment = Alignment.End
                                            ) {
                                                Text(
                                                    slot.bookedByName?.let {
                                                        "Booked: ${formatParticipantName(it, slot.bookedByEmail)}"
                                                    } ?: "Available",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onTertiary
                                                )

                                                TextButton(
                                                    onClick = {
                                                        scope.launch {
                                                            when (
                                                                val result =
                                                                    interviews.delete(slot.id)
                                                            ) {
                                                                is AppResult.Success -> {
                                                                    slots = slots.filterNot {
                                                                        it.id == slot.id
                                                                    }

                                                                    onNotify("Interview slot removed.")
                                                                }

                                                                is AppResult.Failure -> {
                                                                    onNotify(result.error.message ?: "Something went wrong.")
                                                                }
                                                            }
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        "Remove",
                                                        color = MaterialTheme.colorScheme.onTertiary
                                                    )
                                                }
                                            }
                                        }

                                        // RESPONDENT: BOOK SLOT
                                        else if (slot.isAvailable) {
                                            TextButton(
                                                onClick = {
                                                    scope.launch {
                                                        when (
                                                            val result = chooseSlot(
                                                                item,
                                                                userId,
                                                                profile,
                                                                slot,
                                                                slots
                                                            )
                                                        ) {
                                                            is AppResult.Success -> {
                                                                when (
                                                                    val latest =
                                                                        interviews.slots(researchId)
                                                                ) {
                                                                    is AppResult.Success -> {
                                                                        slots = latest.data
                                                                    }

                                                                    is AppResult.Failure -> {
                                                                        onNotify(latest.error.message ?: "Unable to refresh interview slots.")
                                                                    }
                                                                }

                                                                showInterviewSuccess = true
                                                            }

                                                            is AppResult.Failure -> {
                                                                onNotify(result.error.message ?: "Something went wrong.")
                                                            }
                                                        }
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    "Choose",
                                                    color = MaterialTheme.colorScheme.onTertiary
                                                )
                                            }
                                        } else {
                                            Text(
                                                "Booked",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onTertiary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

            // QUANTITATIVE SUBMIT BUTTON
            if (item.type == StudyType.QUANTITATIVE) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 5.dp
                ) {
                    Button(
                        enabled = !sending &&
                                !isOwner &&
                                item.status == StudyStatus.PUBLISHED,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        onClick = {
                            scope.launch {
                                sending = true

                                when (
                                    val result = submit(
                                        item,
                                        userId,
                                        profile,
                                        answers.toMap()
                                    )
                                ) {
                                    is AppResult.Success -> {
                                        showResponseSuccess = true
                                    }

                                    is AppResult.Failure -> {
                                        when (result.error) {
                                            is NotEligibleException,
                                            is DuplicateSubmissionException -> Unit

                                            else -> onNotify(
                                                result.error.message ?: "Unable to submit your response."
                                            )
                                        }
                                    }
                                }

                                sending = false
                            }
                        }
                    ) {
                        Text(
                            text = when {
                                sending -> "Submitting..."
                                isOwner -> "You own this study"
                                item.status != StudyStatus.PUBLISHED ->
                                    "Responses unavailable"
                                else -> "Submit response"
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // RESPONSE SUCCESS POPUP
            if (showResponseSuccess) {
                AlertDialog(
                    onDismissRequest = {
                        showResponseSuccess = false
                    },
                    title = {
                        Text("Response recorded")
                    },
                    text = {
                        Text(
                            "Your response has been recorded. " +
                                    "Thank you for your participation."
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showResponseSuccess = false
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = ResearchBlue
                            )
                        ) {
                            Text("Okay")
                        }
                    },
                    containerColor = ResearchPaleBlue,
                    titleContentColor = ResearchBlue,
                    textContentColor = ResearchBlue
                )
            }

            // INTERVIEW BOOKING SUCCESS POPUP
            if (showInterviewSuccess) {
                AlertDialog(
                    onDismissRequest = {
                        showInterviewSuccess = false
                    },
                    title = {
                        Text("Interview schedule reserved")
                    },
                    text = {
                        Text(
                            "Your interview schedule has been reserved. " +
                                    "The researcher may contact you through email " +
                                    "for further communication."
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showInterviewSuccess = false
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = ResearchBlue
                            )
                        ) {
                            Text("Okay")
                        }
                    },
                    containerColor = ResearchPaleBlue,
                    titleContentColor = ResearchBlue,
                    textContentColor = ResearchBlue
                )
            }
        }
            }
        }
    }
}
