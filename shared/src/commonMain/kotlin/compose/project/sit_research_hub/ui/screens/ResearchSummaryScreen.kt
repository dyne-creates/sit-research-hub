package compose.project.sit_research_hub.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compose.project.sit_research_hub.domain.model.*
import compose.project.sit_research_hub.domain.repository.InterviewRepository
import compose.project.sit_research_hub.domain.repository.StudyRepository
import compose.project.sit_research_hub.domain.repository.SubmissionRepository
import compose.project.sit_research_hub.domain.repository.TextSharer
import compose.project.sit_research_hub.domain.usecase.ComputeResultsUseCase
import compose.project.sit_research_hub.domain.usecase.oneDecimal
import compose.project.sit_research_hub.domain.usecase.summaryText
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.koinInject

@Composable
fun ResearchSummaryScreen(
    studyId: String,
    onBack: () -> Unit,
    onNotify: (String) -> Unit = {}
) {
    val studies = koinInject<StudyRepository>()
    val submissions = koinInject<SubmissionRepository>()
    val interviews = koinInject<InterviewRepository>()
    val compute = koinInject<ComputeResultsUseCase>()
    val textSharer = koinInject<TextSharer>()

    var study by remember(studyId) { mutableStateOf<Study?>(null) }
    var results by remember(studyId) {
        mutableStateOf<List<QuestionResult>>(emptyList())
    }
    var total by remember(studyId) { mutableIntStateOf(0) }
    var bookedSlots by remember(studyId) {
        mutableStateOf<List<InterviewSlot>>(emptyList())
    }
    var totalSchedules by remember(studyId) { mutableIntStateOf(0) }
    var message by remember(studyId) {
        mutableStateOf("Loading results...")
    }

    LaunchedEffect(studyId) {
        when (val studyResult = studies.getStudy(studyId)) {
            is AppResult.Failure -> {
                message = studyResult.error.message
                    ?: "Could not load this research."
            }

            is AppResult.Success -> {
                val loadedStudy = studyResult.data
                study = loadedStudy

                if (loadedStudy.type == StudyType.QUALITATIVE) {
                    // Qualitative studies use interview bookings, not questionnaire responses.
                    when (val slotResult = interviews.slots(studyId)) {
                        is AppResult.Failure -> {
                            message = slotResult.error.message
                                ?: "Could not load interview bookings."
                        }

                        is AppResult.Success -> {
                            totalSchedules = slotResult.data.size
                            bookedSlots = slotResult.data
                                .filter { !it.bookedBy.isNullOrBlank() }
                                .sortedBy { it.startsAt }

                            message = if (bookedSlots.isEmpty()) {
                                "No interview schedules have been booked yet."
                            } else {
                                formatCount(bookedSlots.size, "interview booking", "interview bookings")
                            }
                        }
                    }
                } else {
                    // Keep the existing quantitative response summary.
                    when (val responseResult = submissions.fetchResponses(studyId)) {
                        is AppResult.Failure -> {
                            message = responseResult.error.message
                                ?: "Could not load responses."
                        }

                        is AppResult.Success -> {
                            total = responseResult.data.size
                            results = compute(loadedStudy, responseResult.data)
                            message = if (responseResult.data.isEmpty()) {
                                "No responses yet."
                            } else {
                                formatCount(total, "response", "responses")
                            }
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // HEADER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            TextButton(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("← Back")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Research Summary",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = study?.title ?: "Research results",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
            )
        }

        // OVERVIEW
        study?.let { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (item.type == StudyType.QUALITATIVE) {
                    SummaryStatCard(
                        label = "Interview bookings",
                        value = bookedSlots.size.toString(),
                        modifier = Modifier.weight(1f)
                    )

                    SummaryStatCard(
                        label = "Total schedules",
                        value = totalSchedules.toString(),
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    SummaryStatCard(
                        label = "Total responses",
                        value = total.toString(),
                        modifier = Modifier.weight(1f)
                    )

                    SummaryStatCard(
                        label = "Questions",
                        value = results.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // STATUS MESSAGE AND COMPACT SHARE ACTION
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            study?.let { item ->
                if (item.type == StudyType.QUANTITATIVE) {
                    TextButton(
                        onClick = {
                            val text = summaryText(item, total, results)
                            message = runCatching {
                                textSharer.share(item.title, text)
                            }.getOrElse {
                                "Could not share this summary."
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = "↗ ${textSharer.actionLabel}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // TYPE-SPECIFIC CONTENT
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val currentStudy = study

            if (currentStudy != null) {
                if (currentStudy.type == StudyType.QUALITATIVE) {
                    if (bookedSlots.isEmpty()) {
                        EmptyInterviewBookingsCard()
                    } else {
                        Text(
                            text = "BOOKED INTERVIEW SCHEDULES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        bookedSlots.forEachIndexed { index, slot ->
                            InterviewBookingCard(
                                index = index,
                                slot = slot,
                                onNotify = onNotify
                            )
                        }
                    }
                } else {
                    if (total == 0 && results.isEmpty()) {
                        EmptyResultsCard()
                    } else {
                        results.forEachIndexed { index, result ->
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
                                    Text(
                                        text = "QUESTION ${index + 1}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Text(
                                        text = result.question.text,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )

                                    Text(
                                        text = formatCount(result.answered, "answer", "answers"),
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    if (result.question.type == QuestionType.CHECKBOX) {
                                        Text(
                                            text = "Multiple answers allowed. Percentages are out of respondents and may exceed 100% in total.",
                                            fontSize = 11.sp,
                                            lineHeight = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    // ANSWER DISTRIBUTION
                                    if (result.counts.isNotEmpty()) {
                                        var showZeroCounts by remember(result.question.id) {
                                            mutableStateOf(false)
                                        }
                                        val isChoiceQuestion = result.question.type.hasOptions
                                        val orderedCounts = if (isChoiceQuestion) {
                                            result.counts.sortedByDescending { it.count }
                                        } else {
                                            result.counts
                                        }
                                        val nonZeroCounts = orderedCounts.filter { it.count > 0 }
                                        val zeroCounts = orderedCounts.filter { it.count == 0 }
                                        val canCollapseZeros = isChoiceQuestion &&
                                            nonZeroCounts.isNotEmpty() &&
                                            zeroCounts.isNotEmpty()
                                        val displayedCounts = if (canCollapseZeros && !showZeroCounts) {
                                            nonZeroCounts
                                        } else {
                                            orderedCounts
                                        }

                                        displayedCounts.forEach { count ->
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = count.label,
                                                        modifier = Modifier.weight(1f),
                                                        fontSize = 12.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )

                                                    Text(
                                                        text = "${count.count} (${count.percent.toInt()}%)",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }

                                                LinearProgressIndicator(
                                                    progress = {
                                                        (count.percent / 100.0)
                                                            .coerceIn(0.0, 1.0)
                                                            .toFloat()
                                                    },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(7.dp),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                                                )
                                            }
                                        }

                                        if (canCollapseZeros) {
                                            TextButton(
                                                onClick = { showZeroCounts = !showZeroCounts },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                colors = ButtonDefaults.textButtonColors(
                                                    contentColor = MaterialTheme.colorScheme.primary
                                                )
                                            ) {
                                                Text(
                                                    text = if (showZeroCounts) {
                                                        "Hide ${formatCount(zeroCounts.size, "unused option", "unused options")}"
                                                    } else {
                                                        "Show ${zeroCounts.size} more ${if (zeroCounts.size == 1) "option" else "options"}"
                                                    },
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }

                                    // AVERAGE AND MEDIAN
                                    if (result.mean != null || result.median != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            result.mean?.let {
                                                MetricCard(
                                                    label = "Average",
                                                    value = it.oneDecimal(),
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }

                                            result.median?.let {
                                                MetricCard(
                                                    label = "Median",
                                                    value = it.oneDecimal(),
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }

                                    // WRITTEN ANSWERS
                                    if (result.textAnswers.isNotEmpty()) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant
                                        )

                                        Text(
                                            text = "Written responses",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        result.textAnswers.forEach { answer ->
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = answer.text,
                                                        fontSize = 12.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )

                                                    answer.respondent?.let {
                                                        Text(
                                                            text = "— $it",
                                                            fontSize = 10.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun InterviewBookingCard(
    index: Int,
    slot: InterviewSlot,
    onNotify: (String) -> Unit
) {
    val uriHandler = LocalUriHandler.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    val rawEmail = slot.bookedByEmail?.trim()?.takeIf { it.isNotBlank() }
        ?: slot.bookedByName?.trim()?.takeIf { it.contains("@") }
    val displayName = formatParticipantName(slot.bookedByName, rawEmail)
    val affiliation = formatAffiliation(slot.bookedByProgram, slot.bookedByYearLevel)
    val formattedSchedule = formatInterviewSchedule(slot.startsAt)
    val formattedBookedOn = formatBookedOnDate(slot.bookedAt ?: slot.createdAt)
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
            // HEADER ROW: INTERVIEW INDEX + BOOKED BADGE
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "INTERVIEW ${index + 1}",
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
                        text = "Booked",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // PARTICIPANT IDENTITY: NAME + COURSE / YEAR / DEPARTMENT
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = displayName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = affiliation,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // SCHEDULE, LOCATION, AND CONTACT
            Column(
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                BookingIconRow(
                    icon = { tint -> CalendarIcon(tint = tint) },
                    tint = MaterialTheme.colorScheme.primary,
                    text = formattedSchedule,
                    fontWeight = FontWeight.Medium
                )

                BookingIconRow(
                    icon = { tint -> LocationPinIcon(tint = tint) },
                    tint = MaterialTheme.colorScheme.primary,
                    text = locationText
                )

                if (rawEmail != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MailIcon(tint = MaterialTheme.colorScheme.primary)

                        Text(
                            text = rawEmail,
                            modifier = Modifier.weight(1f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Surface(
                            color = MaterialTheme.colorScheme.tertiary,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    clipboard.setText(AnnotatedString(rawEmail))
                                    onNotify("Copied $rawEmail")
                                }
                        ) {
                            Text(
                                text = "Copy",
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                    }
                } else {
                    BookingIconRow(
                        icon = { tint -> MailIcon(tint = tint) },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        text = "Email unavailable",
                        textColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (slot.notes.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Notes: ${slot.notes.trim()}",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // FOOTER: BOOKED-ON DATE
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClockIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant)

                Text(
                    text = formattedBookedOn,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BookingIconRow(
    icon: @Composable (Color) -> Unit,
    tint: Color,
    text: String,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight = FontWeight.Normal
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon(tint)

        Text(
            text = text,
            modifier = Modifier.weight(1f),
            fontSize = 13.sp,
            fontWeight = fontWeight,
            color = textColor
        )
    }
}

@Composable
internal fun CalendarIcon(tint: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.12f, h * 0.22f),
            size = Size(w * 0.76f, h * 0.66f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = stroke
        )
        drawLine(tint, Offset(w * 0.12f, h * 0.44f), Offset(w * 0.88f, h * 0.44f), strokeWidth = stroke.width)
        drawLine(tint, Offset(w * 0.34f, h * 0.12f), Offset(w * 0.34f, h * 0.28f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.66f, h * 0.12f), Offset(w * 0.66f, h * 0.28f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

@Composable
internal fun LocationPinIcon(tint: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.90f)
            cubicTo(w * 0.20f, h * 0.62f, w * 0.16f, h * 0.42f, w * 0.16f, h * 0.36f)
            cubicTo(w * 0.16f, h * 0.17f, w * 0.31f, h * 0.08f, w * 0.50f, h * 0.08f)
            cubicTo(w * 0.69f, h * 0.08f, w * 0.84f, h * 0.17f, w * 0.84f, h * 0.36f)
            cubicTo(w * 0.84f, h * 0.42f, w * 0.80f, h * 0.62f, w * 0.50f, h * 0.90f)
            close()
        }
        drawPath(path, color = tint, style = stroke)
        drawCircle(
            color = tint,
            radius = w * 0.11f,
            center = Offset(w * 0.5f, h * 0.36f),
            style = stroke
        )
    }
}

@Composable
private fun MailIcon(tint: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.10f, h * 0.22f),
            size = Size(w * 0.80f, h * 0.56f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = stroke
        )
        val flap = Path().apply {
            moveTo(w * 0.13f, h * 0.26f)
            lineTo(w * 0.50f, h * 0.55f)
            lineTo(w * 0.87f, h * 0.26f)
        }
        drawPath(flap, color = tint, style = stroke)
    }
}

@Composable
internal fun ClockIcon(tint: Color) {
    Canvas(modifier = Modifier.size(15.dp)) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height
        drawCircle(
            color = tint,
            radius = w * 0.40f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = stroke
        )
        drawLine(tint, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.28f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.67f, h * 0.58f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

internal fun formatCount(count: Int, singular: String, plural: String): String =
    if (count == 1) "1 $singular" else "$count $plural"

private val shortMonthNames = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

internal fun formatParticipantName(rawName: String?, fallbackEmail: String?): String {
    val trimmed = rawName?.trim().orEmpty()
    if (trimmed.isBlank()) {
        return fallbackEmail?.trim()?.takeIf { it.isNotBlank() } ?: "Respondent name unavailable"
    }
    if (trimmed.contains("@")) return trimmed

    val hasUpper = trimmed.any { it.isUpperCase() }
    val hasLower = trimmed.any { it.isLowerCase() }
    if (hasUpper && hasLower) return trimmed

    return trimmed.split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .joinToString(" ") { word ->
            word.split("-").joinToString("-") { part ->
                part.lowercase().replaceFirstChar { ch -> ch.titlecase() }
            }
        }
}

internal fun formatAffiliation(program: String?, yearLevel: Int?): String {
    val parts = buildList {
        program?.trim()?.takeIf { it.isNotBlank() }?.let { add(Programs.fullName(it)) }
        yearLevel?.takeIf { it in 1..6 }?.let { add(Programs.yearOrdinalShort(it)) }
    }
    return if (parts.isEmpty()) "SIT Participant" else parts.joinToString(" · ")
}

internal fun formatInterviewSchedule(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return "Schedule unavailable"
    val dateTime = parseDateTimeOrNull(trimmed) ?: return trimmed.replace("T", " ")
    val monthName = shortMonthNames[dateTime.month.ordinal]
    val hour12 = when (val mod = dateTime.hour % 12) {
        0 -> 12
        else -> mod
    }
    val period = if (dateTime.hour < 12) "AM" else "PM"
    val minute = dateTime.minute.toString().padStart(2, '0')
    return "$monthName ${dateTime.dayOfMonth}, ${dateTime.year} · $hour12:$minute $period"
}

internal fun formatBookedOnDate(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isBlank()) return "Booking date unavailable"
    val date = parseDateOrNull(trimmed) ?: return "Booked on $trimmed"
    val monthName = shortMonthNames[date.month.ordinal]
    return "Booked on $monthName ${date.dayOfMonth}, ${date.year}"
}

private fun normalizeIsoTimestamp(raw: String): String {
    val withT = raw.trim().replace(" ", "T")
    return when {
        withT.endsWith("+00") -> "${withT}:00"
        withT.endsWith("-00") -> "${withT}:00"
        else -> withT
    }
}

private fun parseDateTimeOrNull(raw: String): LocalDateTime? {
    val normalized = normalizeIsoTimestamp(raw)
    runCatching {
        return Instant.parse(normalized).toLocalDateTime(TimeZone.currentSystemDefault())
    }
    runCatching {
        return LocalDateTime.parse(normalized)
    }
    return null
}

private fun parseDateOrNull(raw: String): LocalDate? {
    val normalized = normalizeIsoTimestamp(raw)
    runCatching {
        return Instant.parse(normalized).toLocalDateTime(TimeZone.currentSystemDefault()).date
    }
    runCatching {
        return LocalDateTime.parse(normalized).date
    }
    runCatching {
        return LocalDate.parse(raw.trim().take(10))
    }
    return null
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(13.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.tertiary,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun EmptyResultsCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(15.dp)
    ) {
        Column(
            modifier = Modifier.padding(25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                text = "No responses yet",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Once participants submit their responses, the results and statistics will appear here.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyInterviewBookingsCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(15.dp)
    ) {
        Column(
            modifier = Modifier.padding(25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                text = "No interview bookings yet",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "When respondents choose an interview schedule, their names and selected schedules will appear here.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
