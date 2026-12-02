package ecccomp.quan.scanova.app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.ui.common.TabScreenFragment

/**
 * M-002 ホーム（いまは枠だけ）。
 * 緑の帯と白いシートの枠は、親の TabScreenFragment が作る。
 */
class HomeFragment : TabScreenFragment() {

    override val titleRes = R.string.home_title

    override fun onCreateSheetContent(inflater: LayoutInflater, container: ViewGroup) {
        // まだ中身はない。「次の授業」「今日の時間割」を次の変更で入れる
    }
}
