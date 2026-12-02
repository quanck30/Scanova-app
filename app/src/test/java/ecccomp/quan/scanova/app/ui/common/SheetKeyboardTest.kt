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

    @Test
    fun シートの上端からステータスバーの高さを引いた位置まで上げる() {
        assertEquals(750, sheetScrollY(sheetTop = 840, statusBarHeight = 90))
    }

    @Test
    fun ステータスバーがなければシートの上端そのもの() {
        assertEquals(840, sheetScrollY(sheetTop = 840, statusBarHeight = 0))
    }

    @Test
    fun マイナスになるときは0() {
        assertEquals(0, sheetScrollY(sheetTop = 50, statusBarHeight = 90))
    }
}
