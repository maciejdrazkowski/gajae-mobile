package dev.gajae.gjcmobile.core

/** The languages the app's own text comes in. Agent output and host text are shown as they arrive. */
enum class AppLanguage(val tag: String) {
    KOREAN("ko"),
    ENGLISH("en");

    companion object {
        fun of(tag: String?): AppLanguage? = entries.firstOrNull { it.tag == tag }

        /**
         * The language a stored choice resolves to: an explicit choice wins; without one ("follow the system"), a Korean
         * system language picks Korean and every other system language picks English.
         */
        fun resolve(stored: String?, systemLanguage: String): AppLanguage =
            of(stored) ?: if (systemLanguage.equals("ko", ignoreCase = true)) KOREAN else ENGLISH
    }
}

/** The language every [tr] call answers in. The app sets it at start and when the user picks another language. */
object L10n {
    @Volatile
    var language: AppLanguage = AppLanguage.KOREAN
}

/** The app's text in the current [L10n.language]: each call site carries both texts, so no language can miss a string. */
fun tr(ko: String, en: String): String = when (L10n.language) {
    AppLanguage.KOREAN -> ko
    AppLanguage.ENGLISH -> en
}
