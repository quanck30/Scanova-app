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

    @Test
    fun APIを作るまでは読み込めた状態になっている() {
        val viewModel = HomeViewModel()

        assertEquals(HomeLoadState.LOADED, viewModel.loadState.value)
    }

    @Test
    fun APIを作るまでは端末は使える状態になっている() {
        val viewModel = HomeViewModel()

        assertEquals(false, viewModel.deviceUnavailable.value)
    }

    @Test
    fun APIを作るまでは端末登録の直後ではない() {
        val viewModel = HomeViewModel()

        assertEquals(false, viewModel.justRegistered.value)
    }

    @Test
    fun もう一度読み込むと読み込めた状態になる() {
        val viewModel = HomeViewModel()

        viewModel.reload()

        assertEquals(HomeLoadState.LOADED, viewModel.loadState.value)
    }

    @Test
    fun APIを作るまでは時間割に見本の3つの授業が入り最初の授業だけが今の授業() {
        val viewModel = HomeViewModel()

        val rows = viewModel.timetable.value!!
        assertEquals(3, rows.size)
        assertEquals("Javaプログラミング", rows[0].courseName)
        assertEquals(true, rows[0].isCurrent)
        assertEquals(false, rows[1].isCurrent)
        assertEquals(false, rows[2].isCurrent)
    }
}
