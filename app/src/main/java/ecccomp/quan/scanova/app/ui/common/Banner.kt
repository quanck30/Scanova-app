package ecccomp.quan.scanova.app.ui.common

import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.databinding.ViewBannerBinding

// バナー（res/layout/view_banner.xml。Figma m/Banner）の種類と、種類ごとの見た目を付ける関数。

/** バナーの種類。Figma の Type=Error／Success（Info は、使う画面を作るときに足す） */
enum class BannerType {
    ERROR,
    SUCCESS
}

/**
 * バナーの見た目（面の色・アイコン・タイトルの色）を種類に合わせる。
 * view_banner.xml は ERROR の見た目で作ってあるので、ERROR のバナーはこの関数を呼ばなくてもよい。
 * 本文の色はどの種類も同じ（mobile_text）。
 */
fun setBannerType(banner: ViewBannerBinding, type: BannerType) {
    val context = banner.root.context
    val backgroundColor: Int
    val mainColor: Int
    val icon: Int
    if (type == BannerType.SUCCESS) {
        backgroundColor = R.color.color_success_bg
        mainColor = R.color.color_success
        icon = R.drawable.ic_check_circle
    } else {
        backgroundColor = R.color.color_error_bg
        mainColor = R.color.color_error
        icon = R.drawable.ic_error
    }

    banner.root.backgroundTintList =
        ColorStateList.valueOf(ContextCompat.getColor(context, backgroundColor))
    banner.bannerIcon.setImageResource(icon)
    // imageTintList：アイコンの絵に色を付ける（アイコンのファイルの色の代わりに、この色で描く）
    banner.bannerIcon.imageTintList =
        ColorStateList.valueOf(ContextCompat.getColor(context, mainColor))
    banner.bannerTitle.setTextColor(ContextCompat.getColor(context, mainColor))
}
