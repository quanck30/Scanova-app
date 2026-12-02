package ecccomp.quan.scanova.app.ui.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 入力欄を押したら白いシートを上げる共通の処理（SheetKeyboard.kt の shouldRaiseSheet・sheetScrollY）のテスト */
class SheetKeyboardTest {

    // ===== shouldRaiseSheet =====

    @Test
    fun キーボードが出て入力中なら上げる() {
        assertTrue(shouldRaiseSheet(oldHeight = 1400, newHeight = 700, isTyping = true))
    }

    @Test
    fun キーボードが出ても入力中でなければ上げない() {
        assertFalse(shouldRaiseSheet(oldHeight = 1400, newHeight = 700, isTyping = false))
    }

    @Test
    fun キーボードが閉じて高くなったときは上げない() {
        assertFalse(shouldRaiseSheet(oldHeight = 700, newHeight = 1400, isTyping = true))
    }

    @Test
    fun 高さが変わらないときは上げない() {
        assertFalse(shouldRaiseSheet(oldHeight = 1400, newHeight = 1400, isTyping = true))
    }

    @Test
    fun 最初の配置では上げない() {
        // 最初に配置されるときは、前の高さが 0
        assertFalse(shouldRaiseSheet(oldHeight = 0, newHeight = 1400, isTyping = true))
    }

    // ===== sheetScrollY =====
    // focusedBottom = 入力欄の下端、visibleHeight = 見えている範囲の高さ

    @Test
    fun シートの上端からステータスバーの高さを引いた位置まで上げる() {
        // 入力欄は上げた後も見える（1500 - 1000 = 500 は 750 より小さい）
        assertEquals(750, sheetScrollY(sheetTop = 840, statusBarHeight = 90, focusedBottom = 1500, visibleHeight = 1000))
    }

    @Test
    fun ステータスバーがなければシートの上端そのもの() {
        assertEquals(840, sheetScrollY(sheetTop = 840, statusBarHeight = 0, focusedBottom = 1500, visibleHeight = 1000))
    }

    @Test
    fun マイナスになるときは0() {
        // シートを上げる位置も、入力欄が見える位置も、どちらもマイナス
        assertEquals(0, sheetScrollY(sheetTop = 50, statusBarHeight = 90, focusedBottom = 300, visibleHeight = 1000))
    }

    @Test
    fun シートを上げても入力欄が隠れるときは入力欄が見えるところまで下げる() {
        // シートを上げる位置は 750。そこでは入力欄（下端 2200）が見えないので、2200 - 1000 = 1200 まで
        assertEquals(1200, sheetScrollY(sheetTop = 840, statusBarHeight = 90, focusedBottom = 2200, visibleHeight = 1000))
    }

    @Test
    fun 入力欄の下端がちょうど見える範囲の下端なら上げる位置のまま() {
        // 1750 - 1000 = 750 で、シートを上げる位置と同じ
        assertEquals(750, sheetScrollY(sheetTop = 840, statusBarHeight = 90, focusedBottom = 1750, visibleHeight = 1000))
    }
}
