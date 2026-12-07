package compose.project.sit_research_hub.domain.repository

interface LocalDataCleaner {
    suspend fun clear()
}
