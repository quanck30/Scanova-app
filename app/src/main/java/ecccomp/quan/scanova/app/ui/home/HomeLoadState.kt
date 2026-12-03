package ecccomp.quan.scanova.app.ui.home

/**
 * ホームの「今日の授業」のデータを読み込む状態。
 *   LOADING … 読み込み中（④）。カードと時間割の代わりに、灰色の仮の形（Skeleton）を出す
 *   LOADED  … 読み込めた。授業があればカードと時間割、なければ「今日の授業はありません」（③）
 * 取得失敗（⑤）は、次の変更でここに足す。
 */
enum class HomeLoadState {
    LOADING,
    LOADED
}
