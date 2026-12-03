package ecccomp.quan.scanova.app.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * M-002 ホームの状態を持つ ViewModel。
 * いまはあいさつに出す名前と「次の授業」カード。時間割のデータは次の変更で足す。
 */
class HomeViewModel : ViewModel() {

    // 仮：ログイン状態の取得（A-03）を作るまでは、Figma の見本と同じ名前を出す。
    // 本当は A-03 の応答の利用者の名前を入れる。
    private val _studentName = MutableLiveData("山田")
    val studentName: LiveData<String> = _studentName

    private val _nextLesson = MutableLiveData(makeFakeNextLesson())
    val nextLesson: LiveData<NextLessonCard> = _nextLesson

    /**
     * 仮：B-03（指定日の自分の授業回）と A-03（ログイン状態の取得）を作るまでは、Figma の見本と同じ値を出す。
     * 3つの状態を端末で見たいときは、下の4つの値を変える（受付状態とラベルは組で変える）：
     *   受付中（OPEN）          … "OPEN"・"受付中"        ＋ "AVAILABLE"
     *   受付前（BEFORE）        … "NOT_STARTED"・"未実施" ＋ "AVAILABLE"
     *   端末利用不可（BLOCKED） … どちらでも              ＋ "UNAVAILABLE"・"利用不可"
     */
    private fun makeFakeNextLesson(): NextLessonCard {
        val receptionStatus = "OPEN"
        val receptionStatusLabel = "受付中"
        val deviceUsageStatus = "AVAILABLE"
        val deviceUsageStatusLabel = "利用不可"

        val state = nextLessonState(receptionStatus, deviceUsageStatus)
        return NextLessonCard(
            state = state,
            period = "1限 ・ 9:00〜10:30",
            courseName = "Javaプログラミング",
            // TODO(Quân)：担当の先生・クラスは B-03 の応答にない。API をどうするか決めたら直す
            meta = "鈴木 一郎 ・ 開発研究2 A",
            pillText = nextLessonPillText(state, receptionStatusLabel, deviceUsageStatusLabel)
        )
    }
}
