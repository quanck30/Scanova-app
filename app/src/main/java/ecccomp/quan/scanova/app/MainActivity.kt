package ecccomp.quan.scanova.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ecccomp.quan.scanova.app.databinding.ActivityMainBinding

/**
 * アプリでただ1つの Activity。
 * 自分では画面を持たず、NavHostFragment（activity_main.xml）という「枠」を置くだけ。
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
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            val bottom = maxOf(systemBars.bottom, keyboard.bottom)
            v.setPadding(systemBars.left, 0, systemBars.right, bottom)
            insets
        }
    }
}
