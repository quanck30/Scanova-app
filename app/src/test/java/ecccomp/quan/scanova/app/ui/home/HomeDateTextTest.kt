package ecccomp.quan.scanova.app.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** ホームの上部の日付の文字（HomeDateText.kt）のテスト */
class HomeDateTextTest {

    @Test
    fun 日にちは数字だけになる() {
        assertEquals("19", dayNumberText(LocalDate.of(2026, 11, 19)))
    }

    @Test
    fun 一桁の日は0を付けない() {
        assertEquals("2", dayNumberText(LocalDate.of(2026, 12, 2)))
    }

    @Test
    fun 曜日は日本語の正式な名前になる() {
        // Figma の見本と同じ日（2026-11-19 は木曜日）
        assertEquals("木曜日", weekdayText(LocalDate.of(2026, 11, 19)))
    }

    @Test
    fun 日曜日も正しく出る() {
        assertEquals("日曜日", weekdayText(LocalDate.of(2026, 11, 22)))
    }
}
