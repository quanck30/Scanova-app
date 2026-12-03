package ecccomp.quan.scanova.app.ui.device

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** M-010 端末登録画面の ViewModel（DeviceRegisterViewModel）のテスト */
class DeviceRegisterViewModelTest {

    // LiveData を JUnit で動かすためのルール（理由は LoginViewModelTest のコメントを参照）
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Test
    fun 最初はログイン画面へ移る合図は出ていない() {
        val viewModel = DeviceRegisterViewModel()

        assertEquals(false, viewModel.navigateToLogin.value)
    }

    @Test
    fun ログアウトを押すと合図が出る() {
        val viewModel = DeviceRegisterViewModel()

        viewModel.onLogoutClicked()

        assertEquals(true, viewModel.navigateToLogin.value)
    }

    @Test
    fun ログイン画面へ移し終えたと伝えると合図が戻る() {
        val viewModel = DeviceRegisterViewModel()
        viewModel.onLogoutClicked()

        viewModel.onNavigatedToLogin()

        assertEquals(false, viewModel.navigateToLogin.value)
    }

    @Test
    fun 最初はホームへ移る合図は出ていない() {
        val viewModel = DeviceRegisterViewModel()

        assertEquals(false, viewModel.navigateToHome.value)
    }

    @Test
    fun この端末を登録するを押すとホームへ移る合図が出る() {
        val viewModel = DeviceRegisterViewModel()

        viewModel.onRegisterClicked()

        assertEquals(true, viewModel.navigateToHome.value)
    }

    @Test
    fun ホームへ移し終えたと伝えると合図が戻る() {
        val viewModel = DeviceRegisterViewModel()
        viewModel.onRegisterClicked()

        viewModel.onNavigatedToHome()

        assertEquals(false, viewModel.navigateToHome.value)
    }
}
