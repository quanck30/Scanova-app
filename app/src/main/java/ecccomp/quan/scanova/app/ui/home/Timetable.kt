package ecccomp.quan.scanova.app.ui.home

import ecccomp.quan.scanova.app.R

// ホームの「今日の時間割」の1行（Figma m/TimelineRow）に出すものと、それを決める関数。

/** 時間割の1行に出すもの。HomeViewModel が作り、HomeFragment が表示する */
data class TimetableRow(
    // 例：9:00
    val start: String,
    // 例：10:30
    val end: String,
    val courseName: String,
    // 例：1限 ・ 鈴木 一郎（時限・担当の先生）
    val meta: String,
    // B-03 の出席状態（UNREGISTERED・PRESENT・LATE・ABSENT・EXCUSED）。ラベルの色を決めるのに使う
    val status: String,
    // B-03 の statusLabel（例：未登録）。ラベルの文字はこれをそのまま出す
    val statusLabel: String,
    // 今の授業か（true ならアクセント色の枠のカードにする）
    val isCurrent: Boolean
)

/**
 * 今の授業か。受付中（B-03 の receptionStatus が OPEN）の授業を「今の授業」とする。
 * Figma の m/TimelineRow の説明「Current＝受付中など今の授業」による。
 */
fun isCurrentLesson(receptionStatus: String): Boolean {
    return receptionStatus == "OPEN"
}

/** 出席状態のラベルの色（文字の色と背景の色）。どちらも colors.xml の色の id */
data class StatusChipColors(val text: Int, val background: Int)

/**
 * 出席状態のラベルの色を決める（画面設計書 3.1 の A：一覧用）。
 * 色だけを変え、文字は API の statusLabel を出す（アプリで英語のコードを日本語にしない）。
 * 知らない状態が来たときは、未登録と同じ灰色にする。
 */
fun statusChipColors(status: String): StatusChipColors {
    return when (status) {
        "PRESENT" -> StatusChipColors(R.color.status_present_fg, R.color.status_present_bg)
        "LATE" -> StatusChipColors(R.color.status_late_fg, R.color.status_late_bg)
        "ABSENT" -> StatusChipColors(R.color.status_absent_fg, R.color.status_absent_bg)
        "EXCUSED" -> StatusChipColors(R.color.status_excused_fg, R.color.status_excused_bg)
        else -> StatusChipColors(R.color.status_unregistered_fg, R.color.status_unregistered_bg)
    }
}
