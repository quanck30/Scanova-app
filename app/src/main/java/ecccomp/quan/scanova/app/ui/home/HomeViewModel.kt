package ecccomp.quan.scanova.app.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * M-002 ホームの状態を持つ ViewModel。
 * いまはあいさつに出す名前だけ。「次の授業」・時間割のデータは次の変更で足す。
 */
class HomeViewModel : ViewModel() {

    // 仮：ログイン状態の取得（A-03）を作るまでは、Figma の見本と同じ名前を出す。
    // 本当は A-03 の応答の利用者の名前を入れる。
    private val _studentName = MutableLiveData("山田")
    val studentName: LiveData<String> = _studentName
}
