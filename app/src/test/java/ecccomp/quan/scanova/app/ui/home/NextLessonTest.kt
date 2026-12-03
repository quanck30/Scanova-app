package ecccomp.quan.scanova.app.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test

/** 「次の授業」カードの状態を決める関数（NextLesson.kt）のテスト */
class NextLessonTest {

    @Test
    fun 受付中で端末が使えるならOPEN() {
        assertEquals(NextLessonState.OPEN, nextLessonState("OPEN", "AVAILABLE"))
    }

    @Test
    fun 未実施ならBEFORE() {
        assertEquals(NextLessonState.BEFORE, nextLessonState("NOT_STARTED", "AVAILABLE"))
    }

    @Test
    fun 受付終了ならBEFORE() {
        assertEquals(NextLessonState.BEFORE, nextLessonState("CLOSED", "AVAILABLE"))
    }

    @Test
    fun 端末が利用不可なら受付中でもBLOCKED() {
        assertEquals(NextLessonState.BLOCKED, nextLessonState("OPEN", "UNAVAILABLE"))
    }

    @Test
    fun UNAVAILABLEだけが端末利用不可() {
        assertEquals(true, isDeviceUnavailable("UNAVAILABLE"))
        assertEquals(false, isDeviceUnavailable("AVAILABLE"))
    }

    @Test
    fun ラベルはBLOCKEDなら端末の状態() {
        assertEquals("利用不可", nextLessonPillText(NextLessonState.BLOCKED, "受付中", "利用不可"))
    }

    @Test
    fun ラベルはそれ以外なら受付状態() {
        assertEquals("受付中", nextLessonPillText(NextLessonState.OPEN, "受付中", "利用可"))
        assertEquals("未実施", nextLessonPillText(NextLessonState.BEFORE, "未実施", "利用可"))
    }
}
