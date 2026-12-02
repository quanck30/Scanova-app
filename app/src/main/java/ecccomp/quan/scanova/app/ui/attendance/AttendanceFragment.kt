package ecccomp.quan.scanova.app.ui.attendance

import android.view.LayoutInflater
import android.view.ViewGroup
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.ui.common.TabScreenFragment

/**
 * M-005 出席状況・履歴（いまは枠だけ。下のタブから移れることを試すため先に置く）。
 * 緑の帯と白いシートの枠は、親の TabScreenFragment が作る。
 */
class AttendanceFragment : TabScreenFragment() {

    override val titleRes = R.string.attendance_title

    override fun onCreateSheetContent(inflater: LayoutInflater, container: ViewGroup) {
        // まだ中身はない。M-005 を作るときに入れる
    }
}
