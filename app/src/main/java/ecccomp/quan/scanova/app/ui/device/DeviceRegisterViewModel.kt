package ecccomp.quan.scanova.app.ui.device

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * M-010 端末登録画面の状態を持つ ViewModel。
 *
 * いまは「ログアウト」と、仮の「この端末を登録する」（M-002 へ移るだけ）。
 * 端末登録（A-05）は、API を呼ぶ変更で足す。
 */
class DeviceRegisterViewModel : ViewModel() {

    // 「ログイン画面へ戻ってほしい」という合図（考え方は PasswordViewModel の navigateToLogin と同じ）
    private val _navigateToLogin = MutableLiveData(false)
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin

    // 「M-002（ホーム）へ移ってほしい」という合図
    private val _navigateToHome = MutableLiveData(false)
    val navigateToHome: LiveData<Boolean> = _navigateToHome

    /** 「この端末を登録する」が押されたとき */
    fun onRegisterClicked() {
        // 仮：端末登録（A-05）を作るまでは、M-002 へ移るだけにする（画面を順に試すため）。
        // 本当は、A-05 が成功したら M-002 へ移り、上部に「この端末を登録しました」を出す（6.3 P3）。
        _navigateToHome.value = true
    }

    /** Fragment が M-002 へ移し終えたときに呼ぶ。合図を false に戻す */
    fun onNavigatedToHome() {
        _navigateToHome.value = false
    }

    /** 「ログアウト」が押されたとき */
    fun onLogoutClicked() {
        // 仮：ログアウト（A-02）を作るまでは、画面を戻すだけにする。
        // 本当は、先に A-02 を呼んでセッションを消してから戻す。
        _navigateToLogin.value = true
    }

    /** Fragment がログイン画面へ移し終えたときに呼ぶ。合図を false に戻す */
    fun onNavigatedToLogin() {
        _navigateToLogin.value = false
    }
}
