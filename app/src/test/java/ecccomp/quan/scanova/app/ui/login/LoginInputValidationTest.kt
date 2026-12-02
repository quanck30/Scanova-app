package ecccomp.quan.scanova.app.ui.login

import ecccomp.quan.scanova.app.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** M-001 ② 未入力チェック（validateLoginInput）のテスト */
class LoginInputValidationTest {

    @Test
    fun 両方とも空なら両方にエラー() {
        val errors = validateLoginInput("", "")

        assertEquals(R.string.login_id_required, errors.loginIdError)
        assertEquals(R.string.login_password_required, errors.passwordError)
        assertTrue(errors.hasError)
    }

    @Test
    fun ログインIDだけ空ならログインIDだけにエラー() {
        val errors = validateLoginInput("", "pass1234")

        assertEquals(R.string.login_id_required, errors.loginIdError)
        assertNull(errors.passwordError)
    }

    @Test
    fun パスワードだけ空ならパスワードだけにエラー() {
        val errors = validateLoginInput("25001", "")

        assertNull(errors.loginIdError)
        assertEquals(R.string.login_password_required, errors.passwordError)
    }

    @Test
    fun 空白だけは未入力として扱う() {
        val errors = validateLoginInput("   ", "  ")

        assertEquals(R.string.login_id_required, errors.loginIdError)
        assertEquals(R.string.login_password_required, errors.passwordError)
    }

    @Test
    fun 両方とも入っていればエラーなし() {
        val errors = validateLoginInput("25001", "pass1234")

        assertNull(errors.loginIdError)
        assertNull(errors.passwordError)
        assertFalse(errors.hasError)
    }
}
