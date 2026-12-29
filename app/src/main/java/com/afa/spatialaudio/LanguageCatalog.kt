package com.afa.spatialaudio

/**
 * Work-language catalogue for Nigeria, India, Brazil and South Africa.
 * ML Kit support here means on-device TEXT translation only.
 */
data class WorkLanguage(
    val name: String,
    val nativeName: String,
    val tag: String,
    val regions: Set<String>,
    val mlKitTranslationSupported: Boolean
) {
    val label: String get() = "$name — $nativeName"
}

object LanguageCatalog {
    val languages = listOf(
        WorkLanguage("English", "English", "en", setOf("Nigeria", "South Africa"), true),
        WorkLanguage("Igbo", "Asụsụ Igbo", "ig", setOf("Nigeria"), false),
        WorkLanguage("Yoruba", "Èdè Yorùbá", "yo", setOf("Nigeria"), false),
        WorkLanguage("Hausa", "Harshen Hausa", "ha", setOf("Nigeria"), false),
        WorkLanguage("Nigerian Pidgin", "Naija", "pcm", setOf("Nigeria"), false),
        WorkLanguage("Hindi", "हिन्दी", "hi", setOf("India"), true),
        WorkLanguage("Bengali", "বাংলা", "bn", setOf("India"), true),
        WorkLanguage("Tamil", "தமிழ்", "ta", setOf("India"), true),
        WorkLanguage("Telugu", "తెలుగు", "te", setOf("India"), true),
        WorkLanguage("Marathi", "मराठी", "mr", setOf("India"), true),
        WorkLanguage("Gujarati", "ગુજરાતી", "gu", setOf("India"), true),
        WorkLanguage("Kannada", "ಕನ್ನಡ", "kn", setOf("India"), true),
        WorkLanguage("Malayalam", "മലയാളം", "ml", setOf("India"), false),
        WorkLanguage("Punjabi", "ਪੰਜਾਬੀ", "pa", setOf("India"), false),
        WorkLanguage("Urdu", "اردو", "ur", setOf("India"), true),
        WorkLanguage("Brazilian Portuguese", "Português brasileiro", "pt", setOf("Brazil"), true),
        WorkLanguage("Afrikaans", "Afrikaans", "af", setOf("South Africa"), true),
        WorkLanguage("isiZulu", "isiZulu", "zu", setOf("South Africa"), false),
        WorkLanguage("isiXhosa", "isiXhosa", "xh", setOf("South Africa"), false),
        WorkLanguage("Sesotho", "Sesotho", "st", setOf("South Africa"), false),
        WorkLanguage("Sepedi", "Sepedi", "nso", setOf("South Africa"), false),
        WorkLanguage("Setswana", "Setswana", "tn", setOf("South Africa"), false),
        WorkLanguage("siSwati", "siSwati", "ss", setOf("South Africa"), false),
        WorkLanguage("Tshivenda", "Tshivenḓa", "ve", setOf("South Africa"), false),
        WorkLanguage("itsonga", "itsonga", "ts", setOf("South Africa"), false),
        WorkLanguage("isiNdebele", "isiNdebele", "nr", setOf("South Africa"), false),
        WorkLanguage("South African Sign Language", "SASL", "sfs", setOf("South Africa"), false)
    )

    fun byTag(tag: String): WorkLanguage? = languages.firstOrNull { it.tag == tag }
}
