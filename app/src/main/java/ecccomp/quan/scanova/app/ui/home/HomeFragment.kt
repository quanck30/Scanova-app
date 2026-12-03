package ecccomp.quan.scanova.app.ui.home

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.databinding.FragmentHomeContentBinding
import ecccomp.quan.scanova.app.databinding.ViewTimelineRowBinding
import ecccomp.quan.scanova.app.ui.common.BannerType
import ecccomp.quan.scanova.app.ui.common.TabScreenFragment
import ecccomp.quan.scanova.app.ui.common.setBannerType
import java.time.LocalDate

/**
 * M-002 ホーム（いまは上部の日付・あいさつ、「次の授業」カード、今日の時間割）。
 * 緑の帯と白いシートの枠は、親の TabScreenFragment が作る。
 * ここでは、上部に出す文字（日付・あいさつ）と、白いシートの中身を決める。
 */
class HomeFragment : TabScreenFragment() {

    // シートの中身の binding。持ち方は LoginFragment と同じ（画面が消えたら null に戻す）
    private var _content: FragmentHomeContentBinding? = null
    private val content get() = _content!!

    private val viewModel: HomeViewModel by viewModels()

    override val titleRes = R.string.home_title

    // シートの中身全体ではなく、時間割の行だけをスクロールする（fragment_home_content.xml）。
    // シートを画面名の下まで上げる動きは、ほかのタブと同じ
    override val scrollsWholeSheet = false

    override fun onCreateSheetContent(inflater: LayoutInflater, container: ViewGroup) {
        _content = FragmentHomeContentBinding.inflate(inflater, container, true)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // 親の onViewCreated（ステータスバーの余白・シートの角の切り取り）も必ず動かす
        super.onViewCreated(view, savedInstanceState)

        // 日付は端末の今日の日付。画面を開くたびに作り直すので、日付が変わっても次に開けば新しい日になる
        val today = LocalDate.now()

        // 上部の「大きな文字＋2行の補足」：日にち・曜日・あいさつ。形は親（TabScreenFragment）が持つ
        viewModel.studentName.observe(viewLifecycleOwner) { name ->
            showHeaderNumber(
                dayNumberText(today),
                weekdayText(today),
                getString(R.string.home_greeting, name)
            )
        }

        // 飾りの円の、カードからはみ出た所を描かない。
        // 背景（bg_next_lesson_card）の角 24 の形が「輪郭」になるので、その外が切り取られる
        content.nextLesson.root.clipToOutline = true

        viewModel.nextLesson.observe(viewLifecycleOwner) { card ->
            showNextLesson(card)
        }

        viewModel.timetable.observe(viewLifecycleOwner) { rows ->
            showTimetable(rows)
            showSections()
        }

        viewModel.loadState.observe(viewLifecycleOwner) {
            showSections()
        }

        // ⑤ 取得失敗のバナーの文字。いまは通信の失敗（NETWORK_ERROR）だけなので、アプリの文を出す。
        // SERVER_ERROR などのときは、本文に API の message をそのまま出すようにする（B-03 を作るとき）
        content.errorBanner.bannerTitle.setText(R.string.home_error_title)
        content.errorBanner.bannerBody.setText(R.string.home_error_network_body)

        content.reloadButton.setOnClickListener {
            viewModel.reload()
        }

        // ⑦ 端末登録の直後のバナー（成功の見た目にする）
        setBannerType(content.registeredBanner, BannerType.SUCCESS)
        content.registeredBanner.bannerTitle.setText(R.string.home_registered_title)
        content.registeredBanner.bannerBody.setText(R.string.home_registered_body)
        viewModel.justRegistered.observe(viewLifecycleOwner) { justRegistered ->
            content.registeredBanner.root.isVisible = justRegistered
        }

        // ⑥ 端末利用不可のバナー。カードの QR ボタンを押せなくするだけでなく、理由を先に見せる（画面設計書 6.4 P4）
        content.deviceBanner.bannerTitle.setText(R.string.home_device_unavailable_title)
        content.deviceBanner.bannerBody.setText(R.string.home_device_unavailable_body)
        viewModel.deviceUnavailable.observe(viewLifecycleOwner) { unavailable ->
            content.deviceBanner.root.isVisible = unavailable
        }

        // 「QRで出席する」：M-003（QR読取）へ。
        // 受付中（OPEN）以外ではボタンを押せなくしてある（showNextLesson）ので、押されるのは受付中のときだけ
        content.nextLesson.nextLessonQrButton.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_qrScan)
        }

        // 「すべて見る」：出席のタブ（M-005）へ。下のタブの色は MainActivity が画面に合わせて変える
        content.timetableAll.setOnClickListener {
            findNavController().navigate(R.id.attendanceFragment)
        }
    }

    /**
     * 今日の時間割を、授業の数だけ行（view_timeline_row.xml）を作って並べる。
     *
     * 一覧は RecyclerView（たくさんの行を、見えている分だけ作って使い回す部品）で作ることも多い。
     * ただ、時間割は1日に最大5時限と少ないので、全部の行をそのまま作って縦に並べる方が簡単で読みやすい。
     */
    /**
     * シートの中で、どのかたまりを出すかを決める。
     *   読込中（④）    … 灰色の仮の形だけ
     *   取得失敗（⑤）  … エラーのバナーと「授業の情報を表示できません。」＋「もう一度読み込む」
     *   授業なし（③）  … 「今日の授業はありません」だけ
     *   ふつう（①）    … 「次の授業」のカードと時間割
     *
     * 読み込みの状態（loadState）と時間割（timetable）の2つで決まるので、どちらが変わってもここを呼ぶ。
     * 2つの observe でそれぞれ出し隠しをすると、後から呼ばれた方が前の結果を上書きしてしまうため、1か所にまとめる。
     */
    private fun showSections() {
        val loadState = viewModel.loadState.value
        val loading = loadState == HomeLoadState.LOADING
        val failed = loadState == HomeLoadState.ERROR
        val loaded = loadState == HomeLoadState.LOADED
        // ?: は「左が null なら右を使う」。まだ時間割が来ていないときは、空として扱う
        val rows = viewModel.timetable.value ?: emptyList()
        val hasLessons = rows.isNotEmpty()

        content.loadingSkeleton.isVisible = loading
        content.errorBanner.root.isVisible = failed
        content.errorBox.isVisible = failed
        content.noLessonBox.isVisible = loaded && !hasLessons
        content.nextLesson.root.isVisible = loaded && hasLessons
        content.timetableHeader.isVisible = loaded && hasLessons
        content.timetableScroll.isVisible = loaded && hasLessons
    }

    private fun showTimetable(rows: List<TimetableRow>) {
        val container = content.timetableRows
        // observe はデータが変わるたびに呼ばれるので、前に作った行を消してから作り直す
        container.removeAllViews()

        val rowGap = resources.getDimensionPixelSize(R.dimen.space_12)
        for ((index, row) in rows.withIndex()) {
            // 第3引数 false：ここではまだ container に入れない（下で間の余白を決めてから addView で入れる）
            val rowView = ViewTimelineRowBinding.inflate(layoutInflater, container, false)
            rowView.timelineStart.text = row.start
            rowView.timelineEnd.text = row.end
            rowView.timelineCourse.text = row.courseName
            rowView.timelineMeta.text = row.meta
            rowView.timelineStatus.text = row.statusLabel

            val chipColors = statusChipColors(row.status)
            rowView.timelineStatus.setTextColor(colorOf(chipColors.text))
            rowView.timelineStatus.backgroundTintList = colorOf(chipColors.background)

            if (row.isCurrent) {
                rowView.timelineCard.setBackgroundResource(R.drawable.bg_timeline_card_current)
            } else {
                rowView.timelineCard.setBackgroundResource(R.drawable.bg_timeline_card)
            }

            // 2行目からは、上の行との間を 12 あける（Figma）
            if (index > 0) {
                val params = rowView.root.layoutParams as ViewGroup.MarginLayoutParams
                params.topMargin = rowGap
                rowView.root.layoutParams = params
            }
            container.addView(rowView.root)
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
        _content = null
    }
}
