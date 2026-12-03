package ecccomp.quan.scanova.app.ui.home

// ホームの「次の授業」カード（Figma m/NextLessonCard）の状態を決める関数。
// 画面（View）を使わない普通の関数にしておくと、JUnit で「この値ならこの状態」と確かめられる。

/**
 * カードの3つの状態（Figma の State）。
 *   OPEN    … 受付中。カードはアクセント色で、QRボタンを押せる
 *   BEFORE  … 受付前など、受付中ではない。カードは緑で、QRボタンは押せない
 *   BLOCKED … 端末利用不可。カードは緑で、QRボタンは押せない
 *
 * enum class は「決まった値のどれか1つ」を表す型。Java の enum、PHP 8.1 の enum と同じ。
 */
enum class NextLessonState {
    OPEN,
    BEFORE,
    BLOCKED
}

/** カードに出すものをまとめたもの。HomeViewModel が作り、HomeFragment が表示する */
data class NextLessonCard(
    val state: NextLessonState,
    // 例：1限 ・ 9:00〜10:30
    val period: String,
    val courseName: String,
    // 例：鈴木 一郎 ・ 開発研究2 A（担当の先生・クラス）
    val meta: String,
    // 右上の丸いラベルの文字
    val pillText: String
)

/**
 * カードの状態を決める。
 *
 * receptionStatus：B-03 の受付状態（NOT_STARTED＝未実施／OPEN＝受付中／CLOSED＝受付終了）
 * deviceUsageStatus：A-03 の device.usageStatus（AVAILABLE＝使える／UNAVAILABLE＝利用不可）
 *
 * 端末が利用不可なら、受付中でも BLOCKED にする。
 * 押しても DEVICE_UNAVAILABLE のエラーになるだけなので、先に理由を見せる（画面設計書 6.4 P4）。
 */
fun nextLessonState(receptionStatus: String, deviceUsageStatus: String): NextLessonState {
    if (isDeviceUnavailable(deviceUsageStatus)) {
        return NextLessonState.BLOCKED
    }
    if (receptionStatus == "OPEN") {
        return NextLessonState.OPEN
    }
    return NextLessonState.BEFORE
}

/**
 * 端末が「利用不可」か（A-03 の device.usageStatus が UNAVAILABLE）。
 * 利用不可のときは、カードを BLOCKED にし、シートの上にエラーのバナーを出す（M-002 ⑥）。
 */
fun isDeviceUnavailable(deviceUsageStatus: String): Boolean {
    return deviceUsageStatus == "UNAVAILABLE"
}

/**
 * 丸いラベルの文字。API の日本語ラベルをそのまま使い、アプリで英語のコードを日本語に変えない（CLAUDE.md）。
 * BLOCKED のときは端末の状態（A-03 の usageStatusLabel）、それ以外は受付状態（B-03 の receptionStatusLabel）。
 *
 * Figma の「受付中 9:21まで」「8:40から受付」のような時刻は出さない。
 * 学生向けの API（B-03）は受付の開始・終了の時刻を返さないため（2026-12-03 Quân と決定）。
 */
fun nextLessonPillText(
    state: NextLessonState,
    receptionStatusLabel: String,
    deviceUsageStatusLabel: String
): String {
    if (state == NextLessonState.BLOCKED) {
        return deviceUsageStatusLabel
    }
    return receptionStatusLabel
}
