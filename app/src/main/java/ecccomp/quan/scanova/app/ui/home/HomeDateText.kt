package ecccomp.quan.scanova.app.ui.home

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

// ホームの上部に出す日付の文字を作る関数。
// 画面（View）を使わない普通の関数にしておくと、JUnit で「この日ならこの文字」と確かめられる。

/** 日にちの数字（例：2026-11-19 → "19"） */
fun dayNumberText(date: LocalDate): String {
    return date.dayOfMonth.toString()
}

/**
 * 曜日（例：2026-11-19 → "木曜日"）。
 * TextStyle.FULL は「省略しない名前」（木 ではなく 木曜日）。
 * Locale.JAPANESE を渡すので、端末の言語の設定が英語でも日本語で出る（画面の文字はすべて日本語のため）。
 */
fun weekdayText(date: LocalDate): String {
    return date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.JAPANESE)
}
