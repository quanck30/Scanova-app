package ecccomp.quan.scanova.app.ui.login

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ecccomp.quan.scanova.app.R

/**
 * M-001 ログイン画面の状態を持つ ViewModel。
 *
 * ViewModel は画面（Fragment）より長生きする。画面を回転すると Fragment は作り直されるが、
 * ViewModel は残るので、ここに置いた状態（パスワードを表示中か・エラー など）は消えない。
 * Fragment は「状態を表示する」「操作を ViewModel に伝える」だけにする。
 */
class LoginViewModel : ViewModel() {

    // 書き換えられる MutableLiveData は ViewModel の中だけで持ち、
    // 外（Fragment）には読み取り専用の LiveData として見せる。Fragment が勝手に状態を変えられないようにするため。
    private val _isPasswordVisible = MutableLiveData(false)
    val isPasswordVisible: LiveData<Boolean> = _isPasswordVisible

    // 欄の下に出すエラー文。strings.xml の ID を入れる。null はエラーなし。
    // 文字そのものではなく ID を持つのは、ViewModel が画面（Context）なしで文字を取り出せないため。
    private val _loginIdError = MutableLiveData<Int?>(null)
    val loginIdError: LiveData<Int?> = _loginIdError

    private val _passwordError = MutableLiveData<Int?>(null)
    val passwordError: LiveData<Int?> = _passwordError

    /*
     * 「M-012（パスワード設定）へ移ってほしい」という合図。true になったら Fragment が画面を移す。
     * ViewModel は自分で画面を移さない。画面を移す道具（NavController）は View に結びついていて、
     * View より長生きする ViewModel が持つと、消えた View をメモリに残してしまうため。
     */
    private val _navigateToPassword = MutableLiveData(false)
    val navigateToPassword: LiveData<Boolean> = _navigateToPassword

    /** 「表示／隠す」が押されたとき */
    fun onPasswordToggleClicked() {
        val visibleNow = _isPasswordVisible.value ?: false
        _isPasswordVisible.value = !visibleNow
    }

    /** 「ログイン」が押されたとき */
    fun onLoginClicked(loginId: String, password: String) {
        val errors = validateLoginInput(loginId, password)
        _loginIdError.value = errors.loginIdError
        _passwordError.value = errors.passwordError

        if (errors.hasError) {
            return
        }
        // 仮：API（A-01 ログイン）を作るまで、nextAction=CHANGE_PASSWORD のときと同じ動きにする。
        // API を作るときは、ここで API を呼び、nextAction を見て行き先を決める形に変える。
        _navigateToPassword.value = true
    }

    /**
     * Fragment が M-012 へ移し終えたときに呼ぶ。合図を false に戻す。
     * LiveData は最後の値を覚えていて、observe を始めるとすぐその値を渡す。
     * true のままだと、M-012 から戻ってログイン画面がまた observe を始めたとき、もう一度 M-012 へ移ってしまう。
     */
    fun onNavigatedToPassword() {
        _navigateToPassword.value = false
    }

    /**
     * ログインIDの欄の文字が変わったとき：文字が入ったら、その欄のエラーを消す。
     * 「変わったら必ず消す」にしないのは、画面を回転したとき Android が欄の文字を元に戻す際にも
     * この関数が呼ばれるため。空のまま戻っただけでエラーが消えないよう、文字が入ったときだけ消す。
     */
    fun onLoginIdChanged(loginId: String) {
        if (loginId.isNotBlank()) {
            _loginIdError.value = null
        }
    }

    /** パスワードの欄の文字が変わったとき（考え方は onLoginIdChanged と同じ） */
    fun onPasswordChanged(password: String) {
        if (password.isNotBlank()) {
            _passwordError.value = null
        }
    }
}

/** 未入力チェックの結果。欄ごとのエラー文の ID（null はエラーなし） */
data class LoginInputErrors(
    @StringRes val loginIdError: Int?,
    @StringRes val passwordError: Int?
) {
    val hasError: Boolean
        get() = loginIdError != null || passwordError != null
}

/**
 * 未入力のチェック（M-001 ②）。空、または空白だけのときはエラー。
 * LiveData を使わない普通の関数にしておくと、Android がなくても JUnit だけでテストできる。
 */
fun validateLoginInput(loginId: String, password: String): LoginInputErrors {
    var loginIdError: Int? = null
    if (loginId.isBlank()) {
        loginIdError = R.string.login_id_required
    }

    var passwordError: Int? = null
    if (password.isBlank()) {
        passwordError = R.string.login_password_required
    }

    return LoginInputErrors(loginIdError, passwordError)
}
