package ecccomp.quan.scanova.app

import android.os.Bundle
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
        // 画面の上下（ステータスバー・ナビゲーションバー）の裏まで描けるようにする
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 裏まで描けるようにした分、中身がバーに隠れないよう、バーの大きさだけ内側に余白を取る。
        // 上部の緑の帯をステータスバーの裏まで伸ばす画面を作るときは、この余白を画面ごとに見直す。
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
