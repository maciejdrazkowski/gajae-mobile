package dev.gajae.gjcmobile.core

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class LanguageTest {
    private val t0 = Instant.parse("2026-10-26T12:00:00Z")
    private fun min(n: Long) = t0.plusSeconds(n * 60)

    @After
    fun restoreKorean() {
        L10n.language = AppLanguage.KOREAN
    }

    @Test
    fun explicitChoiceWinsOverTheSystemLanguage() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.resolve("en", "ko"))
        assertEquals(AppLanguage.KOREAN, AppLanguage.resolve("ko", "en"))
    }

    @Test
    fun withoutChoiceOnlyAKoreanSystemPicksKorean() {
        assertEquals(AppLanguage.KOREAN, AppLanguage.resolve(null, "ko"))
        assertEquals(AppLanguage.KOREAN, AppLanguage.resolve(null, "KO"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.resolve(null, "en"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.resolve(null, "pl"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.resolve(null, ""))
    }

    @Test
    fun unknownStoredValueFollowsTheSystem() {
        assertEquals(AppLanguage.KOREAN, AppLanguage.resolve("fr", "ko"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.resolve("fr", "de"))
    }

    @Test
    fun switchingLanguageChangesTextAlreadyBuiltLaterOnly() {
        L10n.language = AppLanguage.ENGLISH
        val english = codeFailureMessage(CodeFailure.CODE_WRONG, left = 2)
        L10n.language = AppLanguage.KOREAN
        assertEquals("The code does not match (check that it is from the latest `pair`). 2 attempts left.", english)
        assertEquals("코드가 맞지 않습니다(가장 최근 `pair`의 코드인지 확인). 남은 시도 2회", codeFailureMessage(CodeFailure.CODE_WRONG, left = 2))
    }

    @Test
    fun widgetTextInEnglish() {
        L10n.language = AppLanguage.ENGLISH
        assertEquals("No computer paired", WidgetState.present(emptyList(), t0).headline)
        val host = WidgetHost.observe(
            null, "h", "mac",
            listOf(SessionSummary("r", "/w/r", null, null, true), SessionSummary("w", "/w/w", null, null, true)),
            listOf(PermissionRequest.from(parseJson("""{"requestId":"q","sessionId":"w","toolCall":{"title":"x"},"options":[]}"""))!!),
            t0,
        )
        val state = WidgetState.present(listOf(host), min(2))
        assertEquals("1 waiting for you", state.headline)
        assertEquals("1 waiting · 1 working · 2m ago", state.summary(min(2)))
        assertEquals("just now", WidgetState.age(t0, t0.plusSeconds(30)))
        assertEquals("3h ago", WidgetState.age(t0, min(180)))
        assertEquals("2d ago", WidgetState.age(t0, min(2 * 24 * 60)))
    }

    @Test
    fun pairingProgressAndLabelsInEnglish() {
        L10n.language = AppLanguage.ENGLISH
        assertEquals("Connecting", STAGE_CONNECTING)
        assertEquals("Verifying · 3 attempts left", confirmingStage(3))
        assertEquals("Verifying", confirmingStage(null))
        assertEquals(listOf("Ask every time", "Allow automatically", "Deny all"), PermissionMode.entries.map { it.label })
        assertEquals("Reasoning effort", ConfigTarget.THINKING.label)
    }

    @Test
    fun labelsFollowTheLanguageBackToKorean() {
        L10n.language = AppLanguage.ENGLISH
        assertEquals("Model", ConfigTarget.MODEL.label)
        L10n.language = AppLanguage.KOREAN
        assertEquals("모델", ConfigTarget.MODEL.label)
        assertEquals("매번 묻기", PermissionMode.Prompt.label)
        assertEquals("연결 중", STAGE_CONNECTING)
    }
}
