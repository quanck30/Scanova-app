package ecccomp.quan.scanova.app.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * M-001 ログイン画面の状態を持つ ViewModel。
 *
 * ViewModel は画面（Fragment）より長生きする。画面を回転すると Fragment は作り直されるが、
 * ViewModel は残るので、ここに置いた状態（パスワードを表示中か など）は消えない。
 * Fragment は「状態を表示する」「操作を ViewModel に伝える」だけにする。
 */
class LoginViewModel : ViewModel() {

    // 書き換えられる MutableLiveData は ViewModel の中だけで持ち、
    // 外（Fragment）には読み取り専用の LiveData として見せる。Fragment が勝手に状態を変えられないようにするため。
    private val _isPasswordVisible = MutableLiveData(false)
    val isPasswordVisible: LiveData<Boolean> = _isPasswordVisible

    /** 「表示／隠す」が押されたとき */
    fun onPasswordToggleClicked() {
        val visibleNow = _isPasswordVisible.value ?: false
        _isPasswordVisible.value = !visibleNow
    }
}
