package compose.project.sit_research_hub.data.remote

import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType

class StudyApi(private val rest: RestClient) {
    suspend fun list(): List<StudyDto> = rest.send(HttpMethod.Get, "rest/v1/studies") {
        parameter(
            "select",
            "id,owner_id,owner_name,title,description,study_type,requirements,eligible_programs,eligible_year_levels,is_anonymous,one_response_per_respondent,status,created_at"
        )
        parameter("order", "created_at.desc")
    }.body()

    suspend fun get(id: String): StudyDto? = rest.send(HttpMethod.Get, "rest/v1/studies") {
        parameter("id", "eq.$id"); parameter("select", "*")
    }.body<List<StudyDto>>().firstOrNull()

    suspend fun getDetail(id: String): StudyDto = rest.send(HttpMethod.Post, "rest/v1/rpc/get_study_detail") {
        contentType(ContentType.Application.Json)
        setBody(StudyIdRequest(id))
    }.body()

    suspend fun create(dto: NewStudyDto): StudyDto = rest.send(HttpMethod.Post, "rest/v1/studies") {
        header("Prefer", "return=representation"); contentType(ContentType.Application.Json); setBody(dto)
    }.body<List<StudyDto>>().first()

    suspend fun setStatus(id: String, status: String): StudyDto? = rest.send(HttpMethod.Patch, "rest/v1/studies") {
        parameter("id", "eq.$id"); header("Prefer", "return=representation")
        contentType(ContentType.Application.Json); setBody(StatusPatch(status))
    }.body<List<StudyDto>>().firstOrNull()

    suspend fun publishQualitativeStudy(
        request: PublishQualitativeStudyRequest
    ): StudyDto = rest.send(
        HttpMethod.Post,
        "rest/v1/rpc/publish_qualitative_study"
    ) {
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body()
}
