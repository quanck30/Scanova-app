package ecccomp.quan.scanova.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import ecccomp.quan.scanova.app.databinding.ActivityMainBinding

/**
 * アプリでただ1つの Activity。
 * 自分では画面を持たず、NavHostFragment（activity_main.xml）という「枠」と、下のタブを置くだけ。
 * 各画面は Fragment として作り、nav_graph.xml に従ってこの枠の中で入れ替わる。
 */
class MainActivity : AppCompatActivity() {

    // ViewBinding：activity_main.xml から自動で作られるクラス。
    // onCreate より前には作れないので lateinit（後で必ず入れる、という約束）にする。
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 画面の上下（ステータスバー・ナビゲーションバー）の裏まで描けるようにする。
        // SystemBarStyle.dark：「バーの後ろは暗い色」と伝えて、時計・電池のアイコンを白にする。
        // このアプリの画面は、どれも上部が濃い色（緑の帯・カメラ）なので、アプリ全体でこの設定にする（3.5b）。
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 中身がバーやキーボードに隠れないよう、その大きさだけ内側に余白を取る。
        // ・上は余白を取らない：上部の緑の帯をステータスバーの裏まで伸ばすため。
        //   ロゴなどが隠れないようにするのは、各画面（例：LoginFragment）の仕事。
        // ・下は「ナビゲーションバー」と「キーボード」の大きい方。
        //   edge-to-edge にすると、AndroidManifest の adjustResize（キーボードの分だけ画面を縮める）が効かなくなる。
        //   そのため自分でキーボードの高さ（ime）を読んで余白にする。これがないと、キーボードが「ログイン」ボタンを隠す。
        // ・ただし下のタブが出ているときは、ナビゲーションバーの分を取らない（キーボードの分だけ）。
        //   ここで取ると、下のタブの下に何もない帯ができてしまう。代わりに下のタブ自身が
        //   ナビゲーションバーの裏まで白い面を伸ばす（下の setOnApplyWindowInsetsListener(binding.bottomNav)）。
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            val bottom = if (binding.bottomNav.isVisible) {
                keyboard.bottom
            } else {
                maxOf(systemBars.bottom, keyboard.bottom)
            }
            v.setPadding(systemBars.left, 0, systemBars.right, bottom)
            insets
        }

        // 下のタブ：高さを「72dp＋ナビゲーションバーの高さ」にし、下にナビゲーションバーの分の余白を取る。
        // こうすると、アイコンと文字は上の 72dp（Figma の m/TabBar と同じ）に並び、
        // 白い面だけがナビゲーションバーの裏まで伸びる。
        val tabBarHeight = resources.getDimensionPixelSize(R.dimen.size_tab_bar)
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNav) { v, insets ->
            val navigationBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            v.setPadding(0, 0, 0, navigationBarBottom)
            val params = v.layoutParams
            params.height = tabBarHeight + navigationBarBottom
            v.layoutParams = params
            insets
        }

        // Material3 の下のタブは、今のタブのアイコンの後ろに丸い色の面（indicator）を出す。
        // Figma にはないので出さない。XML の itemActiveIndicatorStyle="@null" では消えなかったため、ここで止める
        binding.bottomNav.isItemActiveIndicatorEnabled = false

        // 画面を入れる枠（NavHostFragment）から、画面を移す係（NavController）を取り出す
        val navHost = supportFragmentManager.findFragmentById(R.id.navHost) as NavHostFragment
        connectBottomTabs(navHost.navController)
    }

    /**
     * 下のタブと画面の移動をつなぐ。
     *
     * Navigation には、これを1行でする setupWithNavController（navigation-ui ライブラリ）もある。
     * ただ、それは「戻る」でアプリの最初の画面（ログイン）へ戻ろうとする。
     * このアプリは、ホームに来るときにログインまでの履歴を消すので、うまく動かない。
     * そのため、ここで自分でつなぐ（ライブラリも増やさずに済む）。
     */
    private fun connectBottomTabs(navController: NavController) {
        // ① タブが押されたら、そのタブの画面へ移る（タブの id ＝ nav_graph.xml の画面の id）。
        //    setPopUpTo(ホーム)：移る前に、履歴をホームまで戻す。こうすると履歴はいつも「ホーム → 今のタブ」の2つまでになり、
        //    どのタブで「戻る」を押してもホームに戻る（ホームで押すとアプリを閉じる）。
        //    setLaunchSingleTop(true)：今いるのと同じ画面へは、もう1つ重ねて作らない。
        val tabOptions = NavOptions.Builder()
            .setPopUpTo(R.id.homeFragment, false)
            .setLaunchSingleTop(true)
            .build()
        binding.bottomNav.setOnItemSelectedListener { item ->
            navController.navigate(item.itemId, null, tabOptions)
            true
        }

        // ② 画面が変わるたびに呼ばれる。
        //    ・タブの画面なら下のタブを出し、その画面のタブを「今のタブ」にする
        //      （「戻る」でホームに戻ったときも、ホームのタブに色が付くように）。
        //    ・それ以外（ログイン・M-012・M-010）なら下のタブを隠す。
        navController.addOnDestinationChangedListener { _, destination, _ ->
            // 下のタブの中に、移った先の画面と同じ id の項目があるか（なければ null）
            val tab = binding.bottomNav.menu.findItem(destination.id)
            binding.bottomNav.isVisible = tab != null
            if (tab != null) {
                tab.isChecked = true
            }
            // 下のタブを出したか隠したかで、画面の下の余白（上の setOnApplyWindowInsetsListener）が変わる。
            // 余白は insets が届いたときにしか計算されないので、「もう一度計算して」と頼む
            ViewCompat.requestApplyInsets(binding.main)
        }
    }
}
