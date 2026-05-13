package com.nammametro.sahaya.data

data class Station(
    val id: String,
    val nameEn: String,
    val nameKn: String,
    val line: MetroLine,
    val imageName: String,
    val exits: List<ExitInfo>
) {
    fun displayName(languageCode: String): String = if (languageCode == "kn") nameKn else nameEn
}

data class ExitInfo(
    val gate: String,
    val destinationEn: String,
    val destinationKn: String
) {
    fun destination(languageCode: String): String = if (languageCode == "kn") destinationKn else destinationEn
}

data class Connection(
    val from: String,
    val to: String,
    val minutes: Int
)

data class RouteResult(
    val stations: List<Station>,
    val totalMinutes: Int,
    val fare: Int,
    val interchangeIds: Set<String>
)

data class GuideStep(
    val title: String,
    val description: String,
    val imageRes: Int
)

enum class MetroLine(val raw: String) {
    PURPLE("purple"),
    GREEN("green"),
    YELLOW("yellow"),
    INTERCHANGE("interchange");

    companion object {
        fun fromRaw(raw: String): MetroLine = entries.firstOrNull { it.raw == raw } ?: PURPLE
    }
}
