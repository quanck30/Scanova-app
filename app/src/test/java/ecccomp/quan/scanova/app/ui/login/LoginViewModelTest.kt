package ecccomp.quan.scanova.app.ui.login

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import ecccomp.quan.scanova.app.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** M-001 ログイン画面の ViewModel（LoginViewModel）のテスト */
class LoginViewModelTest {

    /*
     * LiveData は、値を変えるとき「Android のメインスレッド（画面を動かすスレッド）」を使おうとする。
     * JUnit のテストは Android の外で動くのでメインスレッドがなく、そのままだとエラーになる。
     * InstantTaskExecutorRule を付けると、テストの間だけ「今のスレッドですぐ実行する」に替わり、
     * value を書いた直後に読んで確かめられる。
     * @get:Rule は「各テストの前後にこのルールを動かす」という JUnit の印。
     */
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Test
    fun 最初は何も起きていない() {
        val viewModel = LoginViewModel()

        assertEquals(false, viewModel.isPasswordVisible.value)
        assertNull(viewModel.loginIdError.value)
        assertNull(viewModel.passwordError.value)
        assertEquals(false, viewModel.navigateToPassword.value)
    }

    @Test
    fun 空のままログインを押すとエラーが出てM012へ移らない() {
        val viewModel = LoginViewModel()

        viewModel.onLoginClicked("", "")

        assertEquals(R.string.login_id_required, viewModel.loginIdError.value)
        assertEquals(R.string.login_password_required, viewModel.passwordError.value)
        assertEquals(false, viewModel.navigateToPassword.value)
    }

    @Test
    fun 片方だけ空でもM012へ移らない() {
        val viewModel = LoginViewModel()

        viewModel.onLoginClicked("25001", "")

        assertNull(viewModel.loginIdError.value)
        assertEquals(R.string.login_password_required, viewModel.passwordError.value)
        assertEquals(false, viewModel.navigateToPassword.value)
    }

    @Test
    fun 両方入力してログインを押すとM012へ移る合図が出る() {
        val viewModel = LoginViewModel()

        viewModel.onLoginClicked("25001", "pass1234")

        assertNull(viewModel.loginIdError.value)
        assertNull(viewModel.passwordError.value)
        assertEquals(true, viewModel.navigateToPassword.value)
    }

    @Test
    fun 移し終えたと伝えると合図が戻る() {
        // 戻らないと、M-012 から戻ったときにログイン画面がもう一度 M-012 へ移ってしまう
        val viewModel = LoginViewModel()
        viewModel.onLoginClicked("25001", "pass1234")

        viewModel.onNavigatedToPassword()

        assertEquals(false, viewModel.navigateToPassword.value)
    }

    @Test
    fun エラーのあと入力し直してログインを押すとエラーが消えてM012へ移る() {
        val viewModel = LoginViewModel()
        viewModel.onLoginClicked("", "")

        viewModel.onLoginClicked("25001", "pass1234")

        assertNull(viewModel.loginIdError.value)
        assertNull(viewModel.passwordError.value)
        assertEquals(true, viewModel.navigateToPassword.value)
    }

    @Test
    fun 表示を押すたびにパスワードの表示と非表示が切り替わる() {
        val viewModel = LoginViewModel()

        viewModel.onPasswordToggleClicked()
        assertTrue(viewModel.isPasswordVisible.value!!)

        viewModel.onPasswordToggleClicked()
        assertFalse(viewModel.isPasswordVisible.value!!)
    }

    @Test
    fun ログインIDに文字が入るとその欄のエラーだけ消える() {
        val viewModel = LoginViewModel()
        viewModel.onLoginClicked("", "")

        viewModel.onLoginIdChanged("2")

        assertNull(viewModel.loginIdError.value)
        assertEquals(R.string.login_password_required, viewModel.passwordError.value)
    }

    @Test
    fun 欄が空のまま変わってもエラーは消えない() {
        // 画面を回転したとき、Android が空の欄を元に戻す際にも呼ばれるため（onLoginIdChanged のコメント参照）
        val viewModel = LoginViewModel()
        viewModel.onLoginClicked("", "")

        viewModel.onLoginIdChanged("")
        viewModel.onPasswordChanged("")

        assertEquals(R.string.login_id_required, viewModel.loginIdError.value)
        assertEquals(R.string.login_password_required, viewModel.passwordError.value)
    }

    @Test
    fun パスワードに文字が入るとその欄のエラーだけ消える() {
        val viewModel = LoginViewModel()
        viewModel.onLoginClicked("", "")

        viewModel.onPasswordChanged("p")

        assertEquals(R.string.login_id_required, viewModel.loginIdError.value)
        assertNull(viewModel.passwordError.value)
    }
}
