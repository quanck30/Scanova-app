package ecccomp.quan.scanova.app.ui.password

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * M-012 パスワード設定画面の状態を持つ ViewModel。
 * 考え方は LoginViewModel と同じ（画面を回転しても状態が消えないよう、ここに置く）。
 *
 * いまは「表示／隠す」と「ログイン画面に戻る」だけ。入力チェックや API（A-04）は後の変更で足す。
 */
class PasswordViewModel : ViewModel() {

    // 欄ごとに別々に「表示／隠す」を持つ。片方を表示しても、もう片方は隠れたままにするため
    private val _isNewPasswordVisible = MutableLiveData(false)
    val isNewPasswordVisible: LiveData<Boolean> = _isNewPasswordVisible

    private val _isConfirmPasswordVisible = MutableLiveData(false)
    val isConfirmPasswordVisible: LiveData<Boolean> = _isConfirmPasswordVisible

    // 「ログイン画面へ戻ってほしい」という合図（考え方は LoginViewModel の navigateToPassword と同じ）
    private val _navigateToLogin = MutableLiveData(false)
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin

    /** 「ログイン画面に戻る」が押されたとき */
    fun onBackToLoginClicked() {
        // 仮：ログアウト（A-02）を作るまでは、画面を戻すだけにする。
        // 本当は、先に A-02 を呼んでセッションを消してから戻す（6.2 P3）。
        _navigateToLogin.value = true
    }

    /** Fragment がログイン画面へ移し終えたときに呼ぶ。合図を false に戻す */
    fun onNavigatedToLogin() {
        _navigateToLogin.value = false
    }

    /** 「新しいパスワード」欄の「表示／隠す」が押されたとき */
    fun onNewPasswordToggleClicked() {
        val visibleNow = _isNewPasswordVisible.value ?: false
        _isNewPasswordVisible.value = !visibleNow
    }

    /** 「新しいパスワード（確認）」欄の「表示／隠す」が押されたとき */
    fun onConfirmPasswordToggleClicked() {
        val visibleNow = _isConfirmPasswordVisible.value ?: false
        _isConfirmPasswordVisible.value = !visibleNow
    }
}
