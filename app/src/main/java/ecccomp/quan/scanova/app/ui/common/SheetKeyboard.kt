package ecccomp.quan.scanova.app.ui.common

import android.view.View
import android.widget.EditText
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.NestedScrollView

/*
 * 入力欄を押したら、白いシートを画面の上（ステータスバーのすぐ下）まで上げる処理。
 * 複数の画面で使うので、ここにまとめる。
 *
 * 使える画面：上部の緑の帯と白いシートを、1つの NestedScrollView に入れた画面
 * （3.5b「手続きの画面」：M-001 ログイン・M-012 パスワード設定・M-010 端末登録 など）。
 * 使い方：Fragment の onViewCreated で、次のように1回呼ぶ。
 *   raiseSheetWhenTyping(binding.scrollView, binding.sheet, listOf(binding.入力欄1, binding.入力欄2))
 */

/**
 * 入力欄を押したら、白いシートを画面の上まで上げるように設定する。
 *
 * 入力欄を押した瞬間に上げようとしても動かない。キーボードが出る前は、中身がちょうど画面の高さ
 * （fillViewport）で、スクロールできる量が 0 だから。
 * キーボードが出ると、MainActivity が下にキーボード分の余白を付け、スクロールの範囲（scrollView）が低くなる。
 * そこで初めてスクロールできるので、「scrollView が低くなったとき」に上げる。
 *
 * @param scrollView 緑の帯と白いシートをまとめて入れている NestedScrollView
 * @param sheet 白いシート
 * @param inputs シートの中の入力欄（どれかを押したときに上げる）
 */
fun raiseSheetWhenTyping(scrollView: NestedScrollView, sheet: View, inputs: List<EditText>) {
    // addOnLayoutChangeListener：View の位置や大きさが決まり直すたびに呼ばれる
    scrollView.addOnLayoutChangeListener { _, _, top, _, bottom, _, oldTop, _, oldBottom ->
        if (shouldRaiseSheet(oldBottom - oldTop, bottom - top, isTyping(inputs))) {
            // post：今の配置の処理が終わってから実行する。
            // すぐ動かすと、NestedScrollView が「入力欄が見える最小限の位置」へ自分で動かす処理に上書きされる
            scrollView.post { scrollSheetToTop(scrollView, sheet) }
        }
    }

    // キーボードが出たまま別の欄へ移ったとき（「次へ」で次の欄へ など）も、シートを上に保つ。
    // キーボードがまだ出ていないときに呼ばれても、スクロールできないので何も起きない（害はない）
    val onFocusChanged = View.OnFocusChangeListener { _, hasFocus ->
        if (hasFocus) {
            scrollView.post { scrollSheetToTop(scrollView, sheet) }
        }
    }
    for (input in inputs) {
        input.onFocusChangeListener = onFocusChanged
    }
}

/** どれかの入力欄に入力中（フォーカスがある）か */
private fun isTyping(inputs: List<EditText>): Boolean {
    for (input in inputs) {
        if (input.hasFocus()) {
            return true
        }
    }
    return false
}

/**
 * シートの上端が、ステータスバーのすぐ下に来るまでスクロールする。
 * ステータスバーの高さ分を残すのは、時計・電池のアイコンが白いため。
 * シートを画面の一番上まで上げると、白いアイコンが白いシートに重なって見えなくなる。
 */
private fun scrollSheetToTop(scrollView: NestedScrollView, sheet: View) {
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

    scrollView.smoothScrollTo(0, sheetScrollY(sheet.top, statusBarHeight))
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
 * シートの上端をステータスバーのすぐ下に置くための、スクロールの位置（px）。
 * スクロールの位置はマイナスにできないので、0 より小さくなるときは 0 にする。
 */
fun sheetScrollY(sheetTop: Int, statusBarHeight: Int): Int {
    val y = sheetTop - statusBarHeight
    if (y < 0) {
        return 0
    }
    return y
}
