package compose.project.sit_research_hub.domain.model

object Programs {
    val options: List<String> = listOf(
        "BSIT",
        "BSCS",
        "BSCPE",
        "ACT-MM"
    )
    val yearLevels: List<Int> = listOf(1, 2, 3, 4)

    const val DEPARTMENT: String = "SIT"

    fun fullName(program: String): String = when (program.trim().uppercase()) {
        "BSIT" -> "BS Information Technology"
        "BSCS" -> "BS Computer Science"
        "BSCPE" -> "BS Computer Engineering"
        "ACT-MM" -> "ACT Multimedia"
        else -> program.trim()
    }

    fun yearOrdinalShort(yearLevel: Int): String = when (yearLevel) {
        1 -> "1st yr"
        2 -> "2nd yr"
        3 -> "3rd yr"
        else -> "${yearLevel}th yr"
    }
}
