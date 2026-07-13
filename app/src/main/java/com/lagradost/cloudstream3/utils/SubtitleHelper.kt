package com.lagradost.cloudstream3.utils

object SubtitleHelper {
    fun fromTagToLanguageName(languageCode: String?, localizedTo: String? = null): String? {
        return com.seoulentertainment.app.utils.SubtitleHelper.fromTagToLanguageName(languageCode, localizedTo)
    }

    fun fromTagToEnglishLanguageName(languageCode: String?): String? {
        return com.seoulentertainment.app.utils.SubtitleHelper.fromTagToEnglishLanguageName(languageCode)
    }

    fun fromCodeToOpenSubtitlesTag(languageCode: String?): String? {
        return com.seoulentertainment.app.utils.SubtitleHelper.fromCodeToOpenSubtitlesTag(languageCode)
    }

    fun fromCodeToLangTagIETF(languageCode: String?): String? {
        return com.seoulentertainment.app.utils.SubtitleHelper.fromCodeToLangTagIETF(languageCode)
    }
}
