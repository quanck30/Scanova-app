package ecccomp.quan.scanova.app.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.databinding.FragmentHomeContentBinding
import ecccomp.quan.scanova.app.databinding.ViewHomeHeaderBinding
import ecccomp.quan.scanova.app.ui.common.TabScreenFragment
import java.time.LocalDate

/**
 * M-002 ホーム（いまは ① 通常の状態の、上部の日付・あいさつと見出しだけ）。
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
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _header = null
        _content = null
    }
}
