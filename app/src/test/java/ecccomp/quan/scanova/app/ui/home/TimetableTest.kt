package ecccomp.quan.scanova.app.ui.home

import ecccomp.quan.scanova.app.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 今日の時間割の関数（Timetable.kt）のテスト */
class TimetableTest {

    @Test
    fun 受付中の授業は今の授業() {
        assertTrue(isCurrentLesson("OPEN"))
    }

    @Test
    fun 未実施と受付終了の授業は今の授業ではない() {
        assertFalse(isCurrentLesson("NOT_STARTED"))
        assertFalse(isCurrentLesson("CLOSED"))
    }

    @Test
    fun 出席状態ごとにラベルの色が決まる() {
        assertEquals(
            StatusChipColors(R.color.status_present_fg, R.color.status_present_bg),
            statusChipColors("PRESENT")
        )
        assertEquals(
            StatusChipColors(R.color.status_late_fg, R.color.status_late_bg),
            statusChipColors("LATE")
        )
        assertEquals(
            StatusChipColors(R.color.status_absent_fg, R.color.status_absent_bg),
            statusChipColors("ABSENT")
        )
        assertEquals(
            StatusChipColors(R.color.status_excused_fg, R.color.status_excused_bg),
            statusChipColors("EXCUSED")
        )
        assertEquals(
            StatusChipColors(R.color.status_unregistered_fg, R.color.status_unregistered_bg),
            statusChipColors("UNREGISTERED")
        )
    }

    @Test
    fun 知らない出席状態は未登録と同じ色() {
        assertEquals(
            StatusChipColors(R.color.status_unregistered_fg, R.color.status_unregistered_bg),
            statusChipColors("SOMETHING_NEW")
        )
    }
}
