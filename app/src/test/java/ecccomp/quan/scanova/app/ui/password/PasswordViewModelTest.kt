package ecccomp.quan.scanova.app.ui.password

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** M-012 パスワード設定画面の ViewModel（PasswordViewModel）のテスト */
class PasswordViewModelTest {

    // LiveData を JUnit で動かすためのルール（理由は LoginViewModelTest のコメントを参照）
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Test
    fun 最初はどちらの欄も隠れている() {
        val viewModel = PasswordViewModel()

        assertEquals(false, viewModel.isNewPasswordVisible.value)
        assertEquals(false, viewModel.isConfirmPasswordVisible.value)
    }

    @Test
    fun 新しいパスワードの表示を押してもう一度押すと隠れる() {
        val viewModel = PasswordViewModel()

        viewModel.onNewPasswordToggleClicked()
        assertEquals(true, viewModel.isNewPasswordVisible.value)

        viewModel.onNewPasswordToggleClicked()
        assertEquals(false, viewModel.isNewPasswordVisible.value)
    }

    @Test
    fun 確認の表示を押してもう一度押すと隠れる() {
        val viewModel = PasswordViewModel()

        viewModel.onConfirmPasswordToggleClicked()
        assertEquals(true, viewModel.isConfirmPasswordVisible.value)

        viewModel.onConfirmPasswordToggleClicked()
        assertEquals(false, viewModel.isConfirmPasswordVisible.value)
    }

    @Test
    fun 最初はログイン画面へ移る合図は出ていない() {
        val viewModel = PasswordViewModel()

        assertEquals(false, viewModel.navigateToLogin.value)
    }

    @Test
    fun ログイン画面に戻るを押すと合図が出る() {
        val viewModel = PasswordViewModel()

        viewModel.onBackToLoginClicked()

        assertEquals(true, viewModel.navigateToLogin.value)
    }

    @Test
    fun ログイン画面へ移し終えたと伝えると合図が戻る() {
        val viewModel = PasswordViewModel()
        viewModel.onBackToLoginClicked()

        viewModel.onNavigatedToLogin()

        assertEquals(false, viewModel.navigateToLogin.value)
    }

    @Test
    fun 最初はM010へ移る合図は出ていない() {
        val viewModel = PasswordViewModel()

        assertEquals(false, viewModel.navigateToDevice.value)
    }

    @Test
    fun 設定するを押すとM010へ移る合図が出る() {
        val viewModel = PasswordViewModel()

        viewModel.onSubmitClicked()

        assertEquals(true, viewModel.navigateToDevice.value)
    }

    @Test
    fun M010へ移し終えたと伝えると合図が戻る() {
        val viewModel = PasswordViewModel()
        viewModel.onSubmitClicked()

        viewModel.onNavigatedToDevice()

        assertEquals(false, viewModel.navigateToDevice.value)
    }

    @Test
    fun 片方を表示してももう片方は隠れたまま() {
        val viewModel = PasswordViewModel()

        viewModel.onNewPasswordToggleClicked()

        assertEquals(true, viewModel.isNewPasswordVisible.value)
        assertEquals(false, viewModel.isConfirmPasswordVisible.value)
    }
}
