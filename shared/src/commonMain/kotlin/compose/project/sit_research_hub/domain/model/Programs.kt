package compose.project.sit_research_hub.domain.model

object Programs {
    const val ACT_MM = "ACT-MM"

    val options: List<String> = listOf(
        "BSIT",
        "BSCS",
        "BSCPE",
        ACT_MM
    )
    val yearLevels: List<Int> = listOf(1, 2, 3, 4)
    val yearLevelOptions: List<String> = yearLevels.map(::yearLevelLabel)

    fun yearLevelsFor(program: String): List<Int> =
        if (program.trim().uppercase() == ACT_MM) listOf(1, 2) else yearLevels

    fun yearLevelOptionsFor(program: String): List<String> =
        yearLevelsFor(program).map(::yearLevelLabel)

    fun yearLevelLabel(yearLevel: Int): String = when (yearLevel) {
        1 -> "1st Year"
        2 -> "2nd Year"
        3 -> "3rd Year"
        else -> "${yearLevel}th Year"
    }

    fun yearLevelNumber(label: String): Int? =
        label.firstOrNull(Char::isDigit)?.digitToIntOrNull()

    fun isValidProfile(program: String, yearLevel: String): Boolean =
        program in options && yearLevelNumber(yearLevel) in yearLevelsFor(program)

    fun fullName(program: String): String = when (program.trim().uppercase()) {
        "BSIT" -> "BS Information Technology"
        "BSCS" -> "BS Computer Science"
        "BSCPE" -> "BS Computer Engineering"
        ACT_MM -> "ACT Multimedia"
        else -> program.trim()
    }

    fun yearOrdinalShort(yearLevel: Int): String = when (yearLevel) {
        1 -> "1st yr"
        2 -> "2nd yr"
        3 -> "3rd yr"
        else -> "${yearLevel}th yr"
    }
}
