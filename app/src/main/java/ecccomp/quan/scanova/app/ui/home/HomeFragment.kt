package ecccomp.quan.scanova.app.ui.home

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.databinding.FragmentHomeContentBinding
import ecccomp.quan.scanova.app.databinding.ViewHomeHeaderBinding
import ecccomp.quan.scanova.app.ui.common.TabScreenFragment
import java.time.LocalDate

/**
 * M-002 ホーム（いまは上部の日付・あいさつと「次の授業」カード）。
 * 緑の帯と白いシートの枠は、親の TabScreenFragment が作る。
 * ここでは2つの差し込み口に、ホームだけの中身を入れる。
 */
class HomeFragment : TabScreenFragment() {

    // 差し込み口ごとに binding を持つ。持ち方は LoginFragment と同じ（画面が消えたら null に戻す）
    private var _header: ViewHomeHeaderBinding? = null
    private val header get() = _header!!

    private var _content: FragmentHomeContentBinding? = null
    private val content get() = _content!!

    private val viewModel: HomeViewModel by viewModels()

    override val titleRes = R.string.home_title

    override fun onCreateHeaderContent(inflater: LayoutInflater, container: ViewGroup) {
        _header = ViewHomeHeaderBinding.inflate(inflater, container, true)
    }

    override fun onCreateSheetContent(inflater: LayoutInflater, container: ViewGroup) {
        _content = FragmentHomeContentBinding.inflate(inflater, container, true)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // 親の onViewCreated（ステータスバーの余白・シートの角の切り取り）も必ず動かす
        super.onViewCreated(view, savedInstanceState)

        // 日付は端末の今日の日付。画面を開くたびに作り直すので、日付が変わっても次に開けば新しい日になる
        val today = LocalDate.now()
        header.dayNumber.text = dayNumberText(today)
        header.weekday.text = weekdayText(today)

        viewModel.studentName.observe(viewLifecycleOwner) { name ->
            header.greeting.text = getString(R.string.home_greeting, name)
        }

        // 飾りの円の、カードからはみ出た所を描かない。
        // 背景（bg_next_lesson_card）の角 24 の形が「輪郭」になるので、その外が切り取られる
        content.nextLesson.root.clipToOutline = true

        viewModel.nextLesson.observe(viewLifecycleOwner) { card ->
            showNextLesson(card)
        }
    }

    /** 「次の授業」カードに文字を入れ、状態に合わせて色とボタンを変える */
    private fun showNextLesson(card: NextLessonCard) {
        val view = content.nextLesson
        view.nextLessonPeriod.text = card.period
        view.nextLessonCourse.text = card.courseName
        view.nextLessonMeta.text = card.meta
        view.nextLessonPill.text = card.pillText

        // 受付中だけアクセント色、それ以外（受付前・端末利用不可）は緑（Figma m/NextLessonCard）
        val cardColor: Int
        val circleColor: Int
        val tintColor: Int
        val inkColor: Int
        if (card.state == NextLessonState.OPEN) {
            cardColor = R.color.mobile_accent
            circleColor = R.color.mobile_accent_soft
            tintColor = R.color.mobile_accent_tint
            inkColor = R.color.mobile_accent_ink
        } else {
            cardColor = R.color.mobile_brand
            circleColor = R.color.mobile_brand_mid
            tintColor = R.color.mobile_brand_tint
            inkColor = R.color.mobile_brand_ink
        }

        // backgroundTintList：背景の絵（白い形）に色を付ける。1つの形を、状態ごとの色で使い回せる
        view.root.backgroundTintList = colorOf(cardColor)
        view.nextLessonCircle.backgroundTintList = colorOf(circleColor)
        view.nextLessonPill.backgroundTintList = colorOf(tintColor)
        view.nextLessonPill.setTextColor(colorOf(inkColor))
        view.nextLessonMeta.setTextColor(colorOf(tintColor))

        // ボタンの文字とアイコンは、カードと同じ色
        view.nextLessonQrButton.setTextColor(colorOf(cardColor))
        view.nextLessonQrButton.iconTint = colorOf(cardColor)

        // 受付中のときだけ押せる。押せないときは Figma と同じく全体を 40% の濃さにする。
        // 色は上で「どの状態でも同じ1色」（colorOf）にしてあるので、押せなくしても
        // Material3 が自動で灰色に変えることはなく、薄くなるだけになる。
        // 押したときの動き（M-003 QR読取へ移る）は、M-003 を作るときに足す
        val canScan = card.state == NextLessonState.OPEN
        view.nextLessonQrButton.isEnabled = canScan
        if (canScan) {
            view.nextLessonQrButton.alpha = 1f
        } else {
            view.nextLessonQrButton.alpha = 0.4f
        }
    }

    /**
     * colors.xml の色を、ColorStateList（「状態ごとの色」の表）にして返す。
     * valueOf で作る表は色が1つだけなので、押せる・押せないなどの状態にかかわらず同じ色になる。
     */
    private fun colorOf(colorRes: Int): ColorStateList {
        return ColorStateList.valueOf(ContextCompat.getColor(requireContext(), colorRes))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _header = null
        _content = null
    }
}
