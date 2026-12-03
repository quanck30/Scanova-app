package ecccomp.quan.scanova.app.ui.requests

import android.view.LayoutInflater
import android.view.ViewGroup
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.ui.common.TabScreenFragment

/**
 * M-006 申請状況・履歴（いまは枠だけ。下のタブから移れることを試すため先に置く）。
 * 緑の帯と白いシートの枠は、親の TabScreenFragment が作る。
 */
class RequestsFragment : TabScreenFragment() {

    override val titleRes = R.string.requests_title

    override fun onCreateSheetContent(inflater: LayoutInflater, container: ViewGroup) {
        // まだ中身はない。M-006 を作るときに入れる
    }
}
