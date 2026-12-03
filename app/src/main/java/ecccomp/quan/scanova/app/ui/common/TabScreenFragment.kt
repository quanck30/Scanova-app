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
import com.google.android.material.bottomsheet.BottomSheetBehavior
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.databinding.ViewTabScreenBinding

/**
 * タブの画面（M-002 ホーム・M-005 出席・M-006 申請・M-009 アカウント）の共通の親クラス。
 * 緑の帯＋上下に動く白いシート（res/layout/view_tab_screen.xml）を作る。
 *
 * 各画面はこのクラスを継承して、次の2つを書くだけでよい：
 *   ・titleRes：上部に出す画面名
 *   ・onCreateSheetContent：白いシートの中身
 * 上部の「大きな文字＋2行の補足」は、showHeaderNumber に文字を渡して出す。
 *
 * abstract（抽象）クラスは「そのままでは使えず、継承して足りない所を埋めて使う」クラス。
 * Laravel で、共通の処理を持つ親の Controller を作り、各 Controller が extends するのと同じ考え方。
 */
abstract class TabScreenFragment : Fragment() {

    // 枠の binding。持ち方は LoginFragment と同じ（画面が消えたら null に戻す）
    private var _frame: ViewTabScreenBinding? = null
    private val frame get() = _frame!!

    // ステータスバーの高さ（px）。keepHeaderBelowStatusBar で分かったら入れる
    private var statusBarTop = 0

    /** 上部に出す画面名（例：R.string.home_title）。各画面が必ず決める */
    abstract val titleRes: Int

    /**
     * 白いシートの中身を作る。各画面が必ず書く。
     * container は白いシートの中の縦の並び（sheetContent）。
     * ここに自分のレイアウトを inflate して入れる（第3引数を true にすると container に入る）。
     */
    abstract fun onCreateSheetContent(inflater: LayoutInflater, container: ViewGroup)

    /**
     * 白いシートの中身を、まるごとスクロールするか。
     *   true（ふつう）：シートの中身全体がスクロールする。container は余白付きの縦の並び（sheetContent）。
     *   false：中身全体はスクロールしない。container はシートそのもの（余白なし）で、
     *          どこをスクロールさせるかは各画面が自分のレイアウトで決める
     *          （例：ホームは「次の授業」を止めたまま、時間割の行だけをスクロールする）。
     * どちらでも、シートを画面名の下まで上げる動き（placeSheet）は同じ。
     */
    open val scrollsWholeSheet = true

    /**
     * 上部の画面名の下に「大きな文字＋2行の補足」を出す（m/HeaderMain の Type=Number）。
     * 例：ホームは showHeaderNumber("19", "木曜日", "おはよう、山田さん")。
     * 形はどのタブの画面も同じなので、ここ（親）が持ち、各画面は文字だけを渡す。
     *
     * protected：このクラスと、継承した子の画面からだけ呼べる（外のクラスからは呼べない）。Java・PHP の protected と同じ。
     */
    protected fun showHeaderNumber(bigText: String, sub1: String, sub2: String) {
        frame.headerBigText.text = bigText
        frame.headerSub1.text = sub1
        frame.headerSub2.text = sub2
        frame.headerBig.visibility = View.VISIBLE
    }

    // final：子の画面ではこの関数を上書きできないようにする。
    // 子が上書きすると枠が作られなくなるため。子は titleRes と onCreateSheetContent だけを書く。
    final override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _frame = ViewTabScreenBinding.inflate(inflater, container, false)
        frame.title.setText(titleRes)
        if (scrollsWholeSheet) {
            onCreateSheetContent(inflater, frame.sheetContent)
        } else {
            // 中身全体のスクロール（sheetScroll）は使わないので、隠すのではなくシートから取り外す。
            // BottomSheetBehavior は、シートの中で最初に見つけたスクロールする部品と組んで動く
            // （上へスクロールすると、先にシートを上げ、上がりきってからその部品をスクロールする）。
            // sheetScroll が残っていると、それを選んでしまい、画面の本当のスクロールの部品と組めないことがある
            frame.sheet.removeView(frame.sheetScroll)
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
     * そこで、緑の帯と白いシートを同じ量（ステータスバーの高さ）だけ動かす：
     *   ・緑の帯：上の余白をステータスバーの高さにし、その分だけ帯を高くする
     *     （FrameLayout は中の部品を余白の内側に置くので、ロゴ・画面名・飾りの円がいっしょに下がる）
     *   ・白いシート：placeSheet で、ステータスバーの高さを足した位置に置く
     * ステータスバーの裏に見えるのは、緑の色だけになる。
     */
    private fun keepHeaderBelowStatusBar() {
        val headerHeight = resources.getDimensionPixelSize(R.dimen.size_tab_header)

        // ステータスバーの高さは端末ごとに違い、画面ができた後にしか分からない。
        // そのため「高さが分かったら呼ばれる」listener の中で大きさを決める
        ViewCompat.setOnApplyWindowInsetsListener(frame.root) { _, insets ->
            statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top

            frame.header.setPadding(0, statusBarTop, 0, 0)
            val headerParams = frame.header.layoutParams
            headerParams.height = headerHeight + statusBarTop
            frame.header.layoutParams = headerParams

            placeSheet()
            insets
        }

        // 画面（frame.root）の高さが分かったとき・変わったときも、シートを置き直す。
        // この listener は部品を並べている最中に呼ばれるので、その最中に大きさを変えないよう、
        // post（並べ終わった後に実行する）で後回しにする
        frame.root.addOnLayoutChangeListener { _, _, top, _, bottom, _, oldTop, _, oldBottom ->
            if (bottom - top != oldBottom - oldTop) {
                frame.root.post { placeSheet() }
            }
        }
    }

    /**
     * 白いシートの高さと、2つの止まる位置を決める（2026-12-03 Quân の決定）。
     *
     *   ふだんの位置   … 上端が「136＋ステータスバー」（Figma のシートの位置）
     *   上がりきった位置 … 上端が「画面名の行の 16dp 下」
     *
     *   ┌──────────────┐ ← 画面の上
     *   │ ロゴ ホーム   │
     *   │              │ ← 上がりきった位置（expandedTop）
     *   │ 19 木曜日     │
     *   │╭────────────╮│ ← ふだんの位置（collapsedTop）
     *   ││ 白いシート  ││
     *   └──────────────┘ ← 画面の下（下のタブの上）
     *
     * BottomSheetBehavior は「シートの高さ」と「ふだん見えている高さ（peekHeight）」で位置を決める：
     *   ・シートの高さ ＝ 画面の高さ − 上がりきった位置 → 上がりきると、上端がちょうど expandedTop に来る
     *   ・peekHeight   ＝ 画面の高さ − ふだんの位置      → ふだんは、上端が collapsedTop に来る
     * ふだんの位置では、シートの下の部分は画面の外に出ている（上がると見えてくる）。
     */
    private fun placeSheet() {
        // 画面ができて閉じた後に post の処理が来ることがあるので、そのときは何もしない
        val currentFrame = _frame ?: return
        val screenHeight = currentFrame.root.height
        if (screenHeight == 0) {
            return
        }

        // 画面名の行の下 ＝ ステータスバー＋上の余白 16＋ロゴの高さ 32（view_tab_screen.xml）
        val titleRowBottom = statusBarTop +
            resources.getDimensionPixelSize(R.dimen.space_16) +
            resources.getDimensionPixelSize(R.dimen.size_logo_mark)
        val expandedTop = titleRowBottom + resources.getDimensionPixelSize(R.dimen.space_16)
        val collapsedTop = statusBarTop + resources.getDimensionPixelSize(R.dimen.space_tab_sheet_top)

        val sheetHeight = screenHeight - expandedTop
        val params = currentFrame.sheet.layoutParams
        if (params.height != sheetHeight) {
            params.height = sheetHeight
            currentFrame.sheet.layoutParams = params
        }

        // from：シートに付けた behavior（view_tab_screen.xml の layout_behavior）を取り出す
        val behavior = BottomSheetBehavior.from(currentFrame.sheet)
        behavior.peekHeight = screenHeight - collapsedTop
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
