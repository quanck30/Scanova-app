package ecccomp.quan.scanova.app.ui.home

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** M-002 ホームの ViewModel（HomeViewModel）のテスト */
class HomeViewModelTest {

    // LiveData を JUnit で動かすためのルール（理由は LoginViewModelTest のコメントを参照）
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Test
    fun APIを作るまでは見本の名前が入っている() {
        val viewModel = HomeViewModel()

        assertEquals("山田", viewModel.studentName.value)
    }

    @Test
    fun APIを作るまでは次の授業に見本の受付中の授業が入っている() {
        val viewModel = HomeViewModel()

        val card = viewModel.nextLesson.value!!
        assertEquals(NextLessonState.OPEN, card.state)
        assertEquals("Javaプログラミング", card.courseName)
        assertEquals("受付中", card.pillText)
    }
}
