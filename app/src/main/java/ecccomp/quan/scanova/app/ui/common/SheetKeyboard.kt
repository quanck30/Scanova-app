package ecccomp.quan.scanova.app.ui.common

import android.graphics.Rect
import android.view.View
import android.widget.EditText
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.NestedScrollView

/*
 * 入力欄を押してキーボードが出たら、白いシートを画面の上（ステータスバーのすぐ下）まで上げる処理。
 * 複数の画面で使うので、ここにまとめる。
 *
 * 使える画面：上部の緑の帯と白いシートを、1つの NestedScrollView に入れた画面
 * （3.5b「手続きの画面」：M-001 ログイン・M-012 パスワード設定・M-010 端末登録 など）。
 * 使い方：Fragment の onViewCreated で、次のように1回呼ぶ。
 *   raiseSheetWhenTyping(binding.scrollView, binding.sheet, listOf(binding.入力欄1, binding.入力欄2))
 */

/**
 * キーボードが出たら、白いシートを画面の上まで上げるように設定する。
 * ただし、押した入力欄がそれでもキーボード（下のボタンの帯）に隠れるときは、
 * 入力欄が見えるところまで、画面全体をもっとスクロールする（中身の長い画面のため）。
 *
 * 入力欄を押した瞬間に上げようとしても動かない。キーボードが出る前は、中身がちょうど画面の高さ
 * （fillViewport）で、スクロールできる量が 0 だから。
 * キーボードが出ると、MainActivity が下にキーボード分の余白を付け、スクロールの範囲（scrollView）が低くなる。
 * そこで初めてスクロールできるので、「scrollView が低くなったとき」に上げる。
 *
 * キーボードが出たまま別の欄へ移ったとき（「次へ」など）は、ここでは何もしない。
 * NestedScrollView が自分で「新しい欄が見える最小限の位置」へスクロールしてくれるので、それに任せる。
 * （ここでシートの上端へ戻すと、中身の長い画面では下の欄が隠れてしまう。）
 *
 * @param scrollView 緑の帯と白いシートをまとめて入れている NestedScrollView
 * @param sheet 白いシート
 * @param inputs シートの中の入力欄（どれかを押したときに上げる）
 */
fun raiseSheetWhenTyping(scrollView: NestedScrollView, sheet: View, inputs: List<EditText>) {
    // addOnLayoutChangeListener：View の位置や大きさが決まり直すたびに呼ばれる
    scrollView.addOnLayoutChangeListener { _, _, top, _, bottom, _, oldTop, _, oldBottom ->
        val focusedInput = findFocusedInput(inputs)
        val isTyping = focusedInput != null
        // 「focusedInput != null」も条件に書くと、Kotlin が { } の中では null でないと分かってくれる（スマートキャスト）
        if (shouldRaiseSheet(oldBottom - oldTop, bottom - top, isTyping) && focusedInput != null) {
            // post：今の配置の処理が終わってから実行する。
            // すぐ動かすと、NestedScrollView が自分でスクロールする処理に上書きされる
            scrollView.post { scrollToShowSheet(scrollView, sheet, focusedInput) }
        }
    }
}

/** 入力中（フォーカスがある）の入力欄を探す。どれも入力中でなければ null */
private fun findFocusedInput(inputs: List<EditText>): EditText? {
    for (input in inputs) {
        if (input.hasFocus()) {
            return input
        }
    }
    return null
}

/**
 * シートの上端がステータスバーのすぐ下に来るまでスクロールする。
 * ただし、それで入力欄が隠れるなら、入力欄が見えるところまでスクロールする。
 *
 * ステータスバーの高さ分を残すのは、時計・電池のアイコンが白いため。
 * シートを画面の一番上まで上げると、白いアイコンが白いシートに重なって見えなくなる。
 */
private fun scrollToShowSheet(scrollView: NestedScrollView, sheet: View, focusedInput: EditText) {
    // post で後から呼ばれるので、その間に画面が閉じていたら何もしない
    // （isAttachedToWindow：View がまだ画面に付いているか）
    if (!scrollView.isAttachedToWindow) {
        return
    }

    // ステータスバーの高さは端末ごとに違うので、端末から受け取る（insets）。
    // getRootWindowInsets は、まだ受け取っていないとき null を返すので、そのときは 0 にする
    var statusBarHeight = 0
    val insets = ViewCompat.getRootWindowInsets(scrollView)
    if (insets != null) {
        statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
    }

    // 入力欄の位置を「スクロールの中身の中での位置」に直す。
    // 入力欄の top・bottom は、すぐ外側の入れ物（入力欄の箱など）から見た位置なので、そのままでは使えない。
    // offsetDescendantRectToMyCoords は、入れ物を1つずつ外へたどって位置を足し、scrollView の中身から見た位置に直す。
    val rect = Rect()
    focusedInput.getDrawingRect(rect)
    scrollView.offsetDescendantRectToMyCoords(focusedInput, rect)

    val y = sheetScrollY(sheet.top, statusBarHeight, rect.bottom, scrollView.height)
    scrollView.smoothScrollTo(0, y)
}

/*
 * 以下の2つは「計算」の部分。View を使わない普通の関数にしておくと、
 * 端末やエミュレーターがなくても JUnit だけでテストできる（SheetKeyboardTest）。
 */

/**
 * シートを上げるかどうか。
 * スクロールの範囲が前より低くなった（＝キーボードが出た）うえで、入力欄に入力中のときだけ上げる。
 * 最初の配置では前の高さが 0 なので、上げない。
 */
fun shouldRaiseSheet(oldHeight: Int, newHeight: Int, isTyping: Boolean): Boolean {
    val keyboardOpened = newHeight < oldHeight
    return keyboardOpened && isTyping
}

/**
 * キーボードが出たときのスクロールの位置（px）。次の2つのうち、大きい方にする。
 *   A：シートの上端をステータスバーのすぐ下に置く位置
 *   B：入力欄の下端が、見えている範囲のいちばん下に来る位置（入力欄が見える最小限の位置）
 * 大きい方にすると「シートを上まで上げる」が基本で、入力欄が隠れるときだけ、さらに下へスクロールする。
 * スクロールの位置はマイナスにできないので、0 より小さくなるときは 0 にする。
 *
 * @param focusedBottom 入力欄の下端（スクロールの中身の中での位置）
 * @param visibleHeight 見えている範囲の高さ（キーボードが出た後の scrollView の高さ）
 */
fun sheetScrollY(sheetTop: Int, statusBarHeight: Int, focusedBottom: Int, visibleHeight: Int): Int {
    val sheetAtTop = sheetTop - statusBarHeight
    val inputVisible = focusedBottom - visibleHeight

    var y = sheetAtTop
    if (inputVisible > y) {
        y = inputVisible
    }
    if (y < 0) {
        return 0
    }
    return y
}
