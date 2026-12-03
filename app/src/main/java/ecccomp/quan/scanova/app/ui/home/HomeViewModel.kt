package ecccomp.quan.scanova.app.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * M-002 ホームの状態を持つ ViewModel。
 * いまはあいさつに出す名前、読み込みの状態、「次の授業」カード、今日の時間割。
 */
class HomeViewModel : ViewModel() {

    // 仮：A-03（ログイン状態の取得）の device.usageStatus と usageStatusLabel。
    // 「次の授業」カード（BLOCKED）とバナー（⑥）の両方がこの値を使うので、ここで1つだけ持つ。
    // ⑥ 端末利用不可 を端末で見たいときは "UNAVAILABLE"・"利用不可" にする（2つは組で変える）
    private val fakeDeviceUsageStatus = "AVAILABLE"
    private val fakeDeviceUsageStatusLabel = "利用可"

    // 仮：ログイン状態の取得（A-03）を作るまでは、Figma の見本と同じ名前を出す。
    // 本当は A-03 の応答の利用者の名前を入れる。
    private val _studentName = MutableLiveData("山田")
    val studentName: LiveData<String> = _studentName

    // 仮：B-03 を呼ぶまでは、いつも「読み込めた」にしておく。
    // ④ 読込中 を端末で見たいときは HomeLoadState.LOADING、⑤ 取得失敗 は HomeLoadState.ERROR にする
    private val _loadState = MutableLiveData(HomeLoadState.LOADED)
    val loadState: LiveData<HomeLoadState> = _loadState

    /**
     * 「もう一度読み込む」が押されたとき（⑤）。
     * 仮：B-03 を作るまでは、読み込み直すと必ず成功したことにする。
     * 本当は、ここで LOADING にしてから B-03 を呼び、結果で LOADED か ERROR にする。
     */
    fun reload() {
        _loadState.value = HomeLoadState.LOADED
    }

    // 端末を登録した直後か（true ならシートの上に成功のバナーを出す。M-002 ⑦）。
    // 仮：⑦ を端末で見たいときは true にする。
    // TODO(Quân)：本当は M-010（端末登録）の成功の後に一度だけ true にする（M-010 からホームへ移るときに知らせる）
    private val _justRegistered = MutableLiveData(false)
    val justRegistered: LiveData<Boolean> = _justRegistered

    // 端末が利用不可か（true ならシートの上にバナーを出す。M-002 ⑥）
    private val _deviceUnavailable = MutableLiveData(isDeviceUnavailable(fakeDeviceUsageStatus))
    val deviceUnavailable: LiveData<Boolean> = _deviceUnavailable

    private val _nextLesson = MutableLiveData(makeFakeNextLesson())
    val nextLesson: LiveData<NextLessonCard> = _nextLesson

    private val _timetable = MutableLiveData(makeFakeTimetable())
    val timetable: LiveData<List<TimetableRow>> = _timetable

    /**
     * 仮：B-03（指定日の自分の授業回）と A-03（ログイン状態の取得）を作るまでは、Figma の見本と同じ値を出す。
     * 3つの状態を端末で見たいときは、下の2つの値（受付状態とラベルは組で変える）と、上の端末の値を変える：
     *   受付中（OPEN）          … "OPEN"・"受付中"        ＋ 端末 "AVAILABLE"
     *   受付前（BEFORE）        … "NOT_STARTED"・"未実施" ＋ 端末 "AVAILABLE"
     *   端末利用不可（BLOCKED） … どちらでも              ＋ 端末 "UNAVAILABLE"・"利用不可"
     */
    private fun makeFakeNextLesson(): NextLessonCard {
        val receptionStatus = "OPEN"
        val receptionStatusLabel = "受付中"

        val state = nextLessonState(receptionStatus, fakeDeviceUsageStatus)
        return NextLessonCard(
            state = state,
            period = "1限 ・ 9:00〜10:30",
            courseName = "Javaプログラミング",
            // TODO(Quân)：担当の先生・クラスは B-03 の応答にない。API をどうするか決めたら直す
            meta = "鈴木 一郎 ・ 開発研究2 A",
            pillText = nextLessonPillText(state, receptionStatusLabel, fakeDeviceUsageStatusLabel)
        )
    }

    /**
     * 仮：B-03（指定日の自分の授業回）を作るまでは、Figma の見本と同じ3つの授業を出す。
     * TODO(Quân)：meta の担当の先生の名前は B-03 の応答にない。API をどうするか決めたら直す
     */
    private fun makeFakeTimetable(): List<TimetableRow> {
        // ③ 授業なし を端末で見たいときは、fakeHasLessons を false にする（B-03 の items が空のときと同じ）
        val fakeHasLessons = true
        if (!fakeHasLessons) {
            return emptyList()
        }

        return listOf(
            TimetableRow(
                start = "9:00",
                end = "10:30",
                courseName = "Javaプログラミング",
                meta = "1限 ・ 鈴木 一郎",
                status = "UNREGISTERED",
                statusLabel = "未登録",
                isCurrent = isCurrentLesson("OPEN")
            ),
            TimetableRow(
                start = "10:40",
                end = "12:10",
                courseName = "データベース",
                meta = "2限 ・ 佐藤 花子",
                status = "EXCUSED",
                statusLabel = "公欠",
                isCurrent = isCurrentLesson("NOT_STARTED")
            ),
            TimetableRow(
                start = "13:30",
                end = "15:00",
                courseName = "英語コミュニケーション",
                meta = "3限 ・ 田中 誠",
                status = "UNREGISTERED",
                statusLabel = "未登録",
                isCurrent = isCurrentLesson("NOT_STARTED")
            )
        )
    }
}
