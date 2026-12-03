package ecccomp.quan.scanova.app.ui.common

import android.graphics.Outline
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.databinding.ViewTabScreenBinding

/**
 * タブの画面（M-002 ホーム・M-005 出席・M-006 申請・M-009 アカウント）の共通の親クラス。
 * 緑の帯＋中だけスクロールする白いシート（res/layout/view_tab_screen.xml）を作る。
 *
 * 各画面はこのクラスを継承して、次の2つを書くだけでよい：
 *   ・titleRes：上部に出す画面名
 *   ・onCreateSheetContent：白いシートの中身（必要なら onCreateHeaderContent で上部の中身も）
 *
 * abstract（抽象）クラスは「そのままでは使えず、継承して足りない所を埋めて使う」クラス。
 * Laravel で、共通の処理を持つ親の Controller を作り、各 Controller が extends するのと同じ考え方。
 */
abstract class TabScreenFragment : Fragment() {

    // 枠の binding。持ち方は LoginFragment と同じ（画面が消えたら null に戻す）
    private var _frame: ViewTabScreenBinding? = null
    private val frame get() = _frame!!

    /** 上部に出す画面名（例：R.string.home_title）。各画面が必ず決める */
    abstract val titleRes: Int

    /**
     * 白いシートの中身を作る。各画面が必ず書く。
     * container は白いシートの中の縦の並び（sheetContent）。
     * ここに自分のレイアウトを inflate して入れる（第3引数を true にすると container に入る）。
     */
    abstract fun onCreateSheetContent(inflater: LayoutInflater, container: ViewGroup)

    /**
     * 上部の緑の帯の、画面名の下の中身を作る（例：ホームの大きな日付）。
     * open は「上書きしてもよい」という意味。書かない画面は、何も入れない（空のまま）。
     */
    open fun onCreateHeaderContent(inflater: LayoutInflater, container: ViewGroup) {
    }

    /**
     * 白いシートの中身を、まるごとスクロールするか。
     *   true（ふつう）：シートの中身全体がスクロールする。container は余白付きの縦の並び（sheetContent）。
     *   false：シートはスクロールしない。container はシートそのもの（余白なし）で、
     *          どこをスクロールさせるかは各画面が自分のレイアウトで決める
     *          （例：ホームは「次の授業」を止めたまま、時間割だけをスクロールする）。
     */
    open val scrollsWholeSheet = true

    // final：子の画面ではこの関数を上書きできないようにする。
    // 子が上書きすると枠が作られなくなるため。子は上の2つの関数だけを書く。
    final override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _frame = ViewTabScreenBinding.inflate(inflater, container, false)
        frame.title.setText(titleRes)
        onCreateHeaderContent(inflater, frame.headerSlot)
        if (scrollsWholeSheet) {
            onCreateSheetContent(inflater, frame.sheetContent)
        } else {
            // シート全体のスクロール（sheetScroll）を使わないので隠し、中身はシートに直接入れる
            frame.sheetScroll.visibility = View.GONE
            onCreateSheetContent(inflater, frame.sheet)
        }
        return frame.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        keepHeaderBelowStatusBar()
        cutSheetContentAtRoundCorners()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _frame = null
    }

    /**
     * Figma の上部（360×800 の絵）を、まるごとステータスバーの高さだけ下へずらす。
     *
     * Figma の絵にはステータスバーがない（このアプリの値では、ロゴ y=16、大きな数字 y=56〜112、シート y=136、帯の高さ 176）。
     * 実際の端末では、緑の帯はステータスバーの裏まで伸びている（MainActivity の edge-to-edge）。
     * 中身だけを下げてシートの位置をそのままにすると、大きな数字がシートの下に隠れてしまう。
     * そこで、次の3つを同じ量（ステータスバーの高さ）だけ動かす：
     *   ・緑の帯：上の余白をステータスバーの高さにし、その分だけ帯を高くする
     *     （FrameLayout は中の部品を余白の内側に置くので、ロゴ・画面名・飾りの円がいっしょに下がる）
     *   ・白いシート：上端をその分だけ下げる
     * ステータスバーの裏に見えるのは、緑の色だけになる。
     */
    private fun keepHeaderBelowStatusBar() {
        val headerHeight = resources.getDimensionPixelSize(R.dimen.size_tab_header)
        val sheetTop = resources.getDimensionPixelSize(R.dimen.space_tab_sheet_top)

        // ステータスバーの高さは端末ごとに違い、画面ができた後にしか分からない。
        // そのため「高さが分かったら呼ばれる」listener の中で大きさを決める
        ViewCompat.setOnApplyWindowInsetsListener(frame.root) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top

            frame.header.setPadding(0, statusBarTop, 0, 0)
            val headerParams = frame.header.layoutParams
            headerParams.height = headerHeight + statusBarTop
            frame.header.layoutParams = headerParams

            val sheetParams = frame.sheet.layoutParams as ViewGroup.MarginLayoutParams
            sheetParams.topMargin = sheetTop + statusBarTop
            frame.sheet.layoutParams = sheetParams

            insets
        }
    }

    /**
     * シートの中をスクロールしたとき、中身がシートの上の丸い角からはみ出さないようにする。
     *
     * View は「輪郭（outline）」を持てて、clipToOutline = true にすると輪郭の外を描かない。
     * 背景（bg_sheet）は上の2つの角だけが丸い形だが、角ごとに丸みが違う輪郭では、
     * Android 13 より前は切り取りが効かない。そこで、4つの角が全部丸い四角を輪郭にして、
     * 下の辺だけ角の大きさ分シートの外へずらす。下の丸い角は画面に見えないので、上の2つの角だけ丸く切り取れる。
     *
     *   ┌╮ 上の角は丸い（切り取られる）
     *   │ │
     *   │ │ ← シートの下の端
     *   └╯ 下の丸い角はシートの外（見えない）
     */
    private fun cutSheetContentAtRoundCorners() {
        val radius = resources.getDimension(R.dimen.radius_32)
        // object : ViewOutlineProvider() { ... } は、その場で ViewOutlineProvider を継承したクラスを作って使う書き方。
        // Java の「無名クラス」（new ViewOutlineProvider() { ... }）と同じ
        frame.sheet.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height + radius.toInt(), radius)
            }
        }
        frame.sheet.clipToOutline = true
    }
}
