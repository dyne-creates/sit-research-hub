package compose.project.sit_research_hub.data.repository

import compose.project.sit_research_hub.data.local.ParticipationDao
import compose.project.sit_research_hub.data.local.StudyDao
import compose.project.sit_research_hub.domain.repository.LocalDataCleaner

class RoomLocalDataCleaner(private val studies: StudyDao, private val participations: ParticipationDao) : LocalDataCleaner {
    override suspend fun clear() {
        studies.deleteAll()
        participations.deleteAll()
    }
}
