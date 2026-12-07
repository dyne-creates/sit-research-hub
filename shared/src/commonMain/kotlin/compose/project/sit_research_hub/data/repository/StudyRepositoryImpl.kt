package compose.project.sit_research_hub.data.repository

import compose.project.sit_research_hub.data.local.StudyDao
import compose.project.sit_research_hub.data.mapper.*
import compose.project.sit_research_hub.data.remote.StudyApi
import compose.project.sit_research_hub.data.remote.safeApiCall
import compose.project.sit_research_hub.domain.model.*
import compose.project.sit_research_hub.domain.repository.StudyRepository
import compose.project.sit_research_hub.domain.usecase.CheckEligibilityUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import compose.project.sit_research_hub.data.remote.NewInterviewScheduleDto
import compose.project.sit_research_hub.data.remote.PublishQualitativeStudyRequest

class StudyRepositoryImpl(
    private val api: StudyApi,
    private val dao: StudyDao,
    private val checkEligibility: CheckEligibilityUseCase = CheckEligibilityUseCase()
) : StudyRepository {
    override fun observeStudies(): Flow<List<Study>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun refresh(): AppResult<Unit> = when (val result = safeApiCall { api.list() }) {
        is AppResult.Failure -> result
        is AppResult.Success -> {
            val rows = result.data.map { dto ->
                val entity = dto.toEntity()
                val existing = dao.getById(dto.id)
                if (existing != null && dto.questions.isEmpty() && existing.questionsJson != "[]") {
                    entity.copy(questionsJson = existing.questionsJson)
                } else {
                    entity
                }
            }
            if (rows.isNotEmpty()) dao.upsertAll(rows)
            if (rows.isEmpty()) dao.deleteAll() else dao.deleteNotIn(rows.map { it.id })
            AppResult.Success(Unit)
        }
    }

    override suspend fun getStudy(id: String): AppResult<Study> {
        val cached = dao.getById(id)?.toDomain()
        if (cached != null && (cached.type == StudyType.QUALITATIVE || cached.questions.isNotEmpty())) {
            return AppResult.Success(cached)
        }
        return fetchFullStudy(id)
    }

    override suspend fun getEligibleStudy(id: String, userId: String, profile: StudentProfile): AppResult<Study> {
        val cached = dao.getById(id)?.toDomain()
        if (cached != null && cached.ownerId != userId && checkEligibility(cached, profile) is EligibilityResult.NotEligible) {
            return AppResult.Failure(NotEligibleException())
        }
        if (cached != null && (cached.type == StudyType.QUALITATIVE || cached.questions.isNotEmpty())) {
            return AppResult.Success(cached)
        }
        return when (val fetched = fetchFullStudy(id)) {
            is AppResult.Failure -> fetched
            is AppResult.Success -> {
                val study = fetched.data
                if (study.ownerId != userId && checkEligibility(study, profile) is EligibilityResult.NotEligible) {
                    AppResult.Failure(NotEligibleException())
                } else {
                    AppResult.Success(study)
                }
            }
        }
    }

    private suspend fun fetchFullStudy(id: String): AppResult<Study> {
        return when (val detailResult = safeApiCall { api.getDetail(id) }) {
            is AppResult.Success -> {
                dao.upsert(detailResult.data.toEntity())
                AppResult.Success(detailResult.data.toDomain())
            }
            is AppResult.Failure -> {
                val error = detailResult.error
                // Only fall back to direct table select if the RPC function is not yet deployed.
                if (error is NetworkException && "(404)" in error.message.orEmpty()) {
                    when (val fallback = safeApiCall { api.get(id) }) {
                        is AppResult.Failure -> fallback
                        is AppResult.Success -> {
                            val dto = fallback.data ?: return AppResult.Failure(ConflictException("This study is no longer available."))
                            dao.upsert(dto.toEntity())
                            AppResult.Success(dto.toDomain())
                        }
                    }
                } else {
                    detailResult
                }
            }
        }
    }

    override suspend fun saveStudy(study: Study): AppResult<Study> = when (val result = safeApiCall { api.create(study.toNewDto()) }) {
        is AppResult.Failure -> result
        is AppResult.Success -> { dao.upsert(result.data.toEntity()); AppResult.Success(result.data.toDomain()) }
    }

    override suspend fun publishQualitativeStudy(
        study: Study,
        slots: List<NewInterviewSchedule>
    ): AppResult<Study> = when (
        val result = safeApiCall {
            api.publishQualitativeStudy(
                PublishQualitativeStudyRequest(
                    study = study.toNewDto(),
                    slots = slots.map {
                        NewInterviewScheduleDto(
                            startsAt = it.startsAt,
                            location = it.location,
                            notes = it.notes
                        )
                    }
                )
            )
        }
    ) {
        is AppResult.Failure -> result

        is AppResult.Success -> {
            dao.upsert(result.data.toEntity())
            AppResult.Success(result.data.toDomain())
        }
    }

    override suspend fun setStatus(id: String, status: StudyStatus): AppResult<Unit> = when (val result = safeApiCall { api.setStatus(id, status.name) }) {
        is AppResult.Failure -> result
        is AppResult.Success -> {
            val dto = result.data ?: return AppResult.Failure(AuthException("You can only change your own research."))
            dao.upsert(dto.toEntity()); AppResult.Success(Unit)
        }
    }
}
