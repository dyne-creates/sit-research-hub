
package compose.project.sit_research_hub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import compose.project.sit_research_hub.domain.model.*
import compose.project.sit_research_hub.domain.repository.StudyRepository
import compose.project.sit_research_hub.domain.usecase.ValidateStudyUseCase
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.LocalDateTime
import androidx.compose.material3.SelectableDates

private data class QuestionDraft(
    val prompt: String = "",
    val type: QuestionType = QuestionType.SHORT_ANSWER,
    val options: List<String> = listOf(""),
    // String allows the field to be cleared while editing.
    val ratingMax: String = "5"
)

private data class InterviewDraft(
    val date: String = "",
    val time: String = "",
    val location: String = "",
    val notes: String = ""
)

private val programOptions = listOf(
    "BSIT",
    "BSCS",
    "BSCPE",
    "ACT-MM"
)

private val yearOptions = listOf(1, 2, 3, 4)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddResearchScreen(
    ownerId: String,
    ownerName: String,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    val repository = koinInject<StudyRepository>()
    val validate = koinInject<ValidateStudyUseCase>()
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    // An empty set means All is selected.
    var selectedPrograms by remember { mutableStateOf(setOf<String>()) }
    var selectedYears by remember { mutableStateOf(setOf<Int>()) }

    var questionDrafts by remember {
        mutableStateOf(listOf(QuestionDraft()))
    }

    var interviewDrafts by remember {
        mutableStateOf(listOf(InterviewDraft()))
    }

    var type by remember {
        mutableStateOf(StudyType.QUALITATIVE)
    }

    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var datePickerIndex by remember { mutableStateOf<Int?>(null) }
    var timePickerIndex by remember { mutableStateOf<Int?>(null) }

    val actMmOnly = selectedPrograms == setOf("ACT-MM")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // HEADER
        Column {
            TextButton(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("← Back")
            }

            Text(
                text = "Create Research",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Set up your study and invite students to participate.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // SECTION 1: BASIC INFORMATION
        FormSection(
            title = "Basic information",
            description = "Start with the details of your research."
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Research title") },
                placeholder = { Text("Enter your research title") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Description") },
                placeholder = {
                    Text("Describe what your research is about...")
                },
                minLines = 3,
                shape = RoundedCornerShape(12.dp)
            )
        }

        // SECTION 2: RESPONDENT ELIGIBILITY
        FormSection(
            title = "Respondent eligibility",
            description = "Specify which students are eligible to participate."
        ) {

            Text(
                text = "Eligible programs",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Select one or more programs.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            EligibilityCheckbox(
                label = "All programs",
                checked = selectedPrograms.isEmpty(),
                onCheckedChange = {
                    selectedPrograms = emptySet()
                }
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            programOptions.forEach { program ->
                EligibilityCheckbox(
                    label = program,
                    checked = program in selectedPrograms,
                    onCheckedChange = { checked ->
                        val updatedPrograms = when {
                            selectedPrograms.isEmpty() && checked -> {
                                setOf(program)
                            }

                            checked -> {
                                selectedPrograms + program
                            }

                            else -> {
                                selectedPrograms - program
                            }
                        }

                        selectedPrograms = updatedPrograms

                        // ACT-MM only offers year levels 1 and 2.
                        if (updatedPrograms == setOf("ACT-MM")) {
                            selectedYears = selectedYears.intersect(
                                setOf(1, 2)
                            )
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Eligible year levels",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = if (actMmOnly) {
                    "ACT-MM is selected as the only program. Only years 1 and 2 are available."
                } else {
                    "Select one or more year levels."
                },
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            EligibilityCheckbox(
                label = "All year levels",
                checked = selectedYears.isEmpty(),
                onCheckedChange = {
                    selectedYears = emptySet()
                }
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            yearOptions.forEach { year ->
                val enabled = !(actMmOnly && year in listOf(3, 4))

                EligibilityCheckbox(
                    label = "Year $year",
                    checked = year in selectedYears,
                    enabled = enabled,
                    onCheckedChange = { checked ->
                        selectedYears = when {
                            selectedYears.isEmpty() && checked -> {
                                setOf(year)
                            }

                            checked -> {
                                selectedYears + year
                            }

                            else -> {
                                selectedYears - year
                            }
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            // STUDY TYPE
            Text(
                text = "Study type",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudyType.entries.forEach { value ->
                    StudyTypeChip(
                        text = value.label,
                        selected = type == value,
                        onClick = { type = value }
                    )
                }
            }
        }

        // SECTION 3: INTERVIEW SCHEDULE
        if (type == StudyType.QUALITATIVE) {
            FormSection(
                title = "Interview schedule",
                description = "Set the available dates and times for respondent interviews."
            ) {
                interviewDrafts.forEachIndexed { index, draft ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.45f
                            )
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(13.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "INTERVIEW SLOT ${index + 1}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                if (interviewDrafts.size > 1) {
                                    TextButton(
                                        onClick = {
                                            interviewDrafts = interviewDrafts
                                                .toMutableList()
                                                .also { it.removeAt(index) }
                                        }
                                    ) {
                                        Text("Remove")
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = draft.date
                                    .takeIf { it.isNotBlank() }
                                    ?.let { date ->
                                        val parsed = LocalDate.parse(date)
                                        "${parsed.monthNumber.toString().padStart(2, '0')}-" +
                                                "${parsed.dayOfMonth.toString().padStart(2, '0')}-" +
                                                parsed.year
                                    } ?: "",
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Interview date") },
                                placeholder = { Text("MM-DD-YYYY") },
                                trailingIcon = {
                                    TextButton(
                                        onClick = { datePickerIndex = index }
                                    ) {
                                        Text("Choose")
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp)
                            )

                            OutlinedTextField(
                                value = draft.time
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
                                        onClick = { timePickerIndex = index }
                                    ) {
                                        Text("Choose")
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp)
                            )

                            OutlinedTextField(
                                value = draft.location,
                                onValueChange = { value ->
                                    interviewDrafts = interviewDrafts
                                        .toMutableList()
                                        .also {
                                            it[index] = draft.copy(location = value)
                                        }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Location / meeting link") },
                                placeholder = {
                                    Text("Room, office, or online meeting link")
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp)
                            )

                            OutlinedTextField(
                                value = draft.notes,
                                onValueChange = { value ->
                                    interviewDrafts = interviewDrafts
                                        .toMutableList()
                                        .also {
                                            it[index] = draft.copy(notes = value)
                                        }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Notes (optional)") },
                                placeholder = {
                                    Text("Additional instructions for respondents")
                                },
                                minLines = 2,
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                }

                // DATE PICKER
                datePickerIndex?.let { index ->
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
                            datePickerIndex = null
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    val selectedMillis =
                                        datePickerState.selectedDateMillis

                                    if (selectedMillis != null) {
                                        val selectedDate = Instant
                                            .fromEpochMilliseconds(selectedMillis)
                                            .toLocalDateTime(TimeZone.UTC)
                                            .date

                                        if (selectedDate >= today) {
                                            interviewDrafts = interviewDrafts
                                                .toMutableList()
                                                .also {
                                                    it[index] = it[index].copy(
                                                        date = selectedDate.toString()
                                                    )
                                                }
                                        }
                                    }

                                    datePickerIndex = null
                                }
                            ) {
                                Text("Confirm")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { datePickerIndex = null }
                            ) {
                                Text("Cancel")
                            }
                        }
                    ) {
                        DatePicker(state = datePickerState)
                    }
                }

                // TIME PICKER
                timePickerIndex?.let { index ->
                    val currentTime = interviewDrafts.getOrNull(index)?.time
                        ?.split(":")

                    val initialHour =
                        currentTime?.getOrNull(0)?.toIntOrNull() ?: 9
                    val initialMinute =
                        currentTime?.getOrNull(1)?.toIntOrNull() ?: 0

                    val timePickerState = rememberTimePickerState(
                        initialHour = initialHour,
                        initialMinute = initialMinute,
                        is24Hour = false
                    )

                    AlertDialog(
                        onDismissRequest = {
                            timePickerIndex = null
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
                                    interviewDrafts = interviewDrafts
                                        .toMutableList()
                                        .also {
                                            it[index] = it[index].copy(
                                                time = "${timePickerState.hour.toString().padStart(2, '0')}:" +
                                                        timePickerState.minute.toString().padStart(2, '0')
                                            )
                                        }

                                    timePickerIndex = null
                                }
                            ) {
                                Text("Confirm")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { timePickerIndex = null }
                            ) {
                                Text("Cancel")
                            }
                        }
                    )
                }

                OutlinedButton(
                    onClick = {
                        interviewDrafts = interviewDrafts + InterviewDraft()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+ Add another interview slot")
                }
            }
        }

        // SECTION 4: RESEARCH QUESTIONS
        if (type == StudyType.QUANTITATIVE) {
            FormSection(
                title = "Research questions",
                description = "Add the questions respondents will answer."
            ) {
                questionDrafts.forEachIndexed { index, draft ->
                    QuestionDraftCard(
                        index = index,
                        draft = draft,
                        onDraftChange = { updated ->
                            questionDrafts = questionDrafts.toMutableList().also {
                                it[index] = updated
                            }
                        }
                    )
                }

                OutlinedButton(
                    onClick = {
                        questionDrafts = questionDrafts + QuestionDraft()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+  Add another question")
                }
            }
        }

        // ERROR MESSAGE
        error?.let {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = it,
                    modifier = Modifier.padding(14.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 12.sp
                )
            }
        }

        // PUBLISH BUTTON
        Button(
            enabled = !saving,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            onClick = {

                // Validate rating-scale maximums before creating questions.
                val missingRatingMaximum = questionDrafts.withIndex().firstOrNull {
                    it.value.type == QuestionType.RATING_SCALE &&
                            it.value.ratingMax.isBlank()
                }

                if (missingRatingMaximum != null) {
                    error = "Question ${missingRatingMaximum.index + 1}: rating scale maximum is required."
                    return@Button
                }

                val invalidRatingMaximum = questionDrafts.withIndex().firstOrNull {
                    val value = it.value.ratingMax.toIntOrNull()

                    it.value.type == QuestionType.RATING_SCALE &&
                            (value == null || value !in 3..10)
                }

                if (invalidRatingMaximum != null) {
                    error = "Question ${invalidRatingMaximum.index + 1}: enter a rating scale maximum from 3 to 10."
                    return@Button
                }

                val questions = if (type == StudyType.QUALITATIVE) {
                    emptyList()
                } else {
                    questionDrafts.mapIndexed { index, draft ->
                        Question(
                            id = "q${index + 1}",
                            text = draft.prompt.trim(),
                            type = draft.type,
                            options = if (draft.type.hasOptions) {
                                draft.options
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() }
                            } else {
                                emptyList()
                            },
                            ratingMax = draft.ratingMax.toIntOrNull() ?: 0
                        )
                    }
                }

                // Convert UI selections into the existing eligibility model.
                // An empty program list means all programs.
                // An empty year list means all year levels.
                // ACT-MM only has years 1 and 2.

                val programsToSave = selectedPrograms
                    .sortedBy { programOptions.indexOf(it) }

                val yearsToSave = when {
                    actMmOnly && selectedYears.isEmpty() -> {
                        listOf(1, 2)
                    }

                    else -> {
                        selectedYears.sorted()
                    }
                }

                val study = Study(
                    id = "",
                    ownerId = ownerId,
                    ownerName = ownerName,
                    title = title.trim(),
                    description = description.trim(),
                    type = type,
                    eligibility = Eligibility(
                        programs = programsToSave,
                        yearLevels = yearsToSave
                    ),
                    isAnonymous = false,
                    oneResponsePerRespondent = true,
                    status = StudyStatus.PUBLISHED,
                    questions = questions
                )

                val validation = validate(
                    study,
                    forPublish = true
                )

                if (validation.isNotEmpty()) {
                    error = validation.first()
                    return@Button
                }

                if (type == StudyType.QUALITATIVE) {

                    // Check for missing required fields.
                    val incompleteSlot = interviewDrafts.any {
                        it.date.isBlank() ||
                                it.time.isBlank() ||
                                it.location.isBlank()
                    }

                    if (incompleteSlot) {
                        error = "Please complete the date, time, and location for every interview slot before publishing."
                        return@Button
                    }

                    // Check that all dates and times are valid.
                    val invalidSlot = interviewDrafts.any { draft ->
                        try {
                            LocalDate.parse(draft.date.trim())
                            LocalTime.parse(draft.time.trim())
                            false
                        } catch (_: IllegalArgumentException) {
                            true
                        }
                    }

                    if (invalidSlot) {
                        error = "One or more interview schedules have an invalid date or time. Please check your entries."
                        return@Button
                    }

                    // Check for duplicate schedules.
                    val duplicateSlot = interviewDrafts
                        .groupingBy {
                            Triple(
                                it.date.trim(),
                                it.time.trim(),
                                it.location.trim().lowercase()
                            )
                        }
                        .eachCount()
                        .any { it.value > 1 }

                    if (duplicateSlot) {
                        error = "Duplicate interview schedules found. Please change the date, time, or location."
                        return@Button
                    }
                }

                scope.launch {
                    saving = true
                    error = null

                    val result = if (type == StudyType.QUALITATIVE) {

                        // Convert the selected dates and times into the
                        // format expected by the existing database.
                        val schedules = try {
                            interviewDrafts.map { draft ->

                                val startsAt = LocalDateTime(
                                    LocalDate.parse(draft.date.trim()),
                                    LocalTime.parse(draft.time.trim())
                                ).toString()

                                NewInterviewSchedule(
                                    startsAt = startsAt,
                                    location = draft.location.trim(),
                                    notes = draft.notes.trim()
                                )
                            }
                        } catch (_: IllegalArgumentException) {
                            error = "Please check your interview dates and times."
                            saving = false
                            return@launch
                        }

                        repository.publishQualitativeStudy(
                            study = study,
                            slots = schedules
                        )

                    } else {
                        repository.saveStudy(study)
                    }

                    when (result) {
                        is AppResult.Success -> {
                            if (type == StudyType.QUALITATIVE) {
                                onNotify(
                                    "Research and all interview schedules published successfully!"
                                )
                            } else {
                                onNotify("Research successfully published!")
                            }

                            onBack()
                        }

                        is AppResult.Failure -> {
                            val message = result.error.message
                                ?: "Unable to publish research. Please check your details and try again."

                            error = message
                            onNotify(message)
                        }
                    }

                    saving = false
                }
            }
        ) {
            Text(
                text = if (saving) "Publishing..." else "Publish research",
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun EligibilityCheckbox(
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange
        )

        Text(
            text = label,
            fontSize = 13.sp,
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            }
        )
    }
}

@Composable
private fun FormSection(
    title: String,
    description: String,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            content()
        }
    }
}

@Composable
private fun QuestionDraftCard(
    index: Int,
    draft: QuestionDraft,
    onDraftChange: (QuestionDraft) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                alpha = 0.45f
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Text(
                text = "QUESTION ${index + 1}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.7.sp
            )

            OutlinedTextField(
                value = draft.prompt,
                onValueChange = {
                    onDraftChange(draft.copy(prompt = it))
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Question prompt") },
                placeholder = {
                    Text("Enter your question...")
                },
                minLines = 2,
                shape = RoundedCornerShape(10.dp)
            )

            Text(
                text = "Answer format",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                QuestionType.entries.forEach { value ->
                    val interactionSource = remember {
                        MutableInteractionSource()
                    }
                    val isHovered by interactionSource.collectIsHoveredAsState()
                    val selected = draft.type == value

                    FilterChip(
                        selected = selected,
                        onClick = {
                            onDraftChange(draft.copy(type = value))
                        },
                        interactionSource = interactionSource,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = if (isHovered) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        label = {
                            Text(
                                text = value.label,
                                fontSize = 10.sp
                            )
                        }
                    )
                }
            }

            if (draft.type.hasOptions) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Answer options",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    draft.options.forEachIndexed { optionIndex, option ->
                        OutlinedTextField(
                            value = option,
                            onValueChange = { updatedOption ->
                                val updatedOptions = draft.options.toMutableList()
                                updatedOptions[optionIndex] = updatedOption

                                onDraftChange(
                                    draft.copy(options = updatedOptions)
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Option ${optionIndex + 1}") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onDraftChange(
                                draft.copy(options = draft.options + "")
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("+  Add another option")
                    }
                }
            }

            if (draft.type == QuestionType.RATING_SCALE) {
                OutlinedTextField(
                    value = draft.ratingMax,
                    onValueChange = { updatedValue ->
                        onDraftChange(
                            draft.copy(
                                ratingMax = updatedValue.filter { it.isDigit() }
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Rating scale maximum *") },
                    placeholder = {
                        Text("Enter a value from 3 to 10")
                    },
                    supportingText = {
                        Text("Required. Enter a maximum value from 3 to 10.")
                    },
                    isError = draft.ratingMax.isNotBlank() &&
                            (draft.ratingMax.toIntOrNull()?.let { it !in 3..10 } ?: true),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }
    }
}

@Composable
private fun StudyTypeChip(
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
