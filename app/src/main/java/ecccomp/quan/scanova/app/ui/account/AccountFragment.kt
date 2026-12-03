package ecccomp.quan.scanova.app.ui.account

import android.view.LayoutInflater
import android.view.ViewGroup
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.ui.common.TabScreenFragment

/**
 * M-009 アカウント・登録端末情報（いまは枠だけ。下のタブから移れることを試すため先に置く）。
 * 緑の帯と白いシートの枠は、親の TabScreenFragment が作る。
 */
class AccountFragment : TabScreenFragment() {

    override val titleRes = R.string.account_title

    override fun onCreateSheetContent(inflater: LayoutInflater, container: ViewGroup) {
        // まだ中身はない。M-009 を作るときに入れる
    }
}
