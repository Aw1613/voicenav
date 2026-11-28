package com.elderassist.app.core.localization

enum class AppLanguage(
    val code: String,
    val speechTag: String,
    val badgeLabel: String,
    val nativeName: String,
    val englishName: String,
    val displayTag: String
) {
    ENGLISH("en", "en-IN", "Eng", "English", "English", "eng"),
    HINDI("hi", "hi-IN", "हिंदी", "हिंदी", "Hindi", "hindi"),
    MARATHI("mr", "mr-IN", "मराठी", "मराठी", "Marathi", "marathi");

    companion object {
        fun fromTagOrCode(tagOrCode: String?): AppLanguage {
            if (tagOrCode.isNullOrBlank()) return ENGLISH
            val lower = tagOrCode.trim().lowercase()
            return when {
                lower.startsWith("hi") -> HINDI
                lower.startsWith("mr") -> MARATHI
                else -> ENGLISH
            }
        }

        fun fromSpeechTag(speechTag: String?): AppLanguage = fromTagOrCode(speechTag)
    }
}
