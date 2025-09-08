package me.lich.viet.data.models

import kotlinx.serialization.Serializable
import me.lich.viet.data.Language

@Serializable
data class HolidayFile(
    val version: String,
    val lastUpdated: String,
    val holidays: HolidayCategories
)

@Serializable
data class HolidayCategories(
    val solar: List<HolidayData>,
    val lunar: List<HolidayData>
)

@Serializable
data class HolidayData(
    val id: String,
    val name: String,
    val month: Int,
    val day: Int,
    val description: String = "",
    val color: String = "#FF0000",
    val startDate: String? = null
)

// Extension functions to get localized content - always return Vietnamese
fun HolidayData.getLocalizedName(language: Language): String {
    return name
}

fun HolidayData.getLocalizedDescription(language: Language): String {
    return description
}
