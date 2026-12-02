package ecccomp.quan.scanova.app.ui.login

import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.databinding.FragmentLoginBinding

/**
 * M-001 ログイン画面。
 * 表示と操作の受け取りだけをする。状態は LoginViewModel が持つ。
 */
class LoginFragment : Fragment() {

    // Fragment の ViewBinding は、Activity と違って null を入れられる形で持つ。
    // Fragment の「画面（View）」は、Fragment 本体より先に消えることがある（例：別の画面へ進んだとき）。
    // View が消えた後も binding を持ち続けると、消えた View をメモリに残してしまう（メモリリーク）。
    // そのため onDestroyView で null に戻す。
    private var _binding: FragmentLoginBinding? = null

    // onCreateView 〜 onDestroyView の間だけ使う。この間は null にならないので「!!」で取り出す。
    private val binding get() = _binding!!

    // by viewModels()：この Fragment 用の ViewModel を取り出す（なければ作る）。
    // 画面を回転して Fragment が作り直されても、同じ ViewModel が返ってくる。
    private val viewModel: LoginViewModel by viewModels()

    // ステータスバー（時計・電池の表示）の高さ（px）。keepLogoBelowStatusBar で端末から受け取る
    private var statusBarHeight = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        keepLogoBelowStatusBar()
        raiseSheetWhenTyping()

        // observe：LiveData の値が変わるたびに、{ } の中が呼ばれる。
        // 第1引数に viewLifecycleOwner（View の寿命）を渡すと、View が消えたら自動で見るのをやめる。
        // this（Fragment の寿命）を渡すと、View が消えた後も呼ばれて、消えた View を触ってしまう。
        viewModel.isPasswordVisible.observe(viewLifecycleOwner) { visible ->
            showPassword(visible)
        }

        viewModel.loginIdError.observe(viewLifecycleOwner) { errorRes ->
            showFieldError(binding.loginIdBox, binding.loginIdErrorRow, binding.loginIdError, errorRes)
        }
        viewModel.passwordError.observe(viewLifecycleOwner) { errorRes ->
            showFieldError(binding.passwordBox, binding.passwordErrorRow, binding.passwordError, errorRes)
        }

        // findNavController()：この Fragment を入れている NavHostFragment（activity_main.xml）の
        // 「画面を移す道具」を取り出す。navigate に nav_graph.xml の action の id を渡すと、その先の画面へ移る。
        viewModel.navigateToPassword.observe(viewLifecycleOwner) { shouldNavigate ->
            if (shouldNavigate) {
                findNavController().navigate(R.id.action_login_to_password)
                viewModel.onNavigatedToPassword()
            }
        }

        // doAfterTextChanged：欄の文字が変わるたびに { } の中が呼ばれる（core-ktx の便利な関数）
        binding.loginIdInput.doAfterTextChanged { text ->
            viewModel.onLoginIdChanged(text.toString())
        }
        binding.passwordInput.doAfterTextChanged { text ->
            viewModel.onPasswordChanged(text.toString())
        }

        binding.passwordToggle.setOnClickListener {
            viewModel.onPasswordToggleClicked()
        }

        binding.loginButton.setOnClickListener {
            viewModel.onLoginClicked(
                binding.loginIdInput.text.toString(),
                binding.passwordInput.text.toString()
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * 緑の帯はステータスバー（時計・電池の表示）の裏まで伸ばしている（MainActivity の edge-to-edge）。
     * そのままだとロゴがステータスバーに重なるので、ロゴの上の余白を「40dp＋ステータスバーの高さ」にする。
     * ステータスバーの高さは端末ごとに違うので、決まった数字ではなく、端末から受け取った値（insets）を使う。
     */
    private fun keepLogoBelowStatusBar() {
        val baseTop = resources.getDimensionPixelSize(R.dimen.space_40)
        ViewCompat.setOnApplyWindowInsetsListener(binding.logoArea) { v, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            statusBarHeight = statusBarTop
            v.setPadding(v.paddingLeft, baseTop + statusBarTop, v.paddingRight, v.paddingBottom)
            insets
        }
    }

    /**
     * 入力欄を押したら、白いシートを画面の上（ステータスバーのすぐ下）まで上げる。
     *
     * 入力欄を押した瞬間に上げようとしても動かない。キーボードが出る前は、中身がちょうど画面の高さ
     * （fillViewport）で、スクロールできる量が 0 だから。
     * キーボードが出ると、MainActivity が下にキーボード分の余白を付け、スクロールの範囲（scrollView）が低くなる。
     * そこで初めてスクロールできるので、「scrollView が低くなったとき」に上げる。
     */
    private fun raiseSheetWhenTyping() {
        // addOnLayoutChangeListener：View の位置や大きさが決まり直すたびに呼ばれる
        binding.scrollView.addOnLayoutChangeListener { _, _, top, _, bottom, _, oldTop, _, oldBottom ->
            if (shouldRaiseSheet(oldBottom - oldTop, bottom - top, isTyping())) {
                // post：今の配置の処理が終わってから実行する。
                // すぐ動かすと、NestedScrollView が「入力欄が見える最小限の位置」へ自分で動かす処理に上書きされる
                binding.scrollView.post { scrollSheetToTop() }
            }
        }

        // キーボードが出たまま別の欄へ移ったとき（「次へ」でパスワード欄へ など）も、シートを上に保つ。
        // キーボードがまだ出ていないときに呼ばれても、スクロールできないので何も起きない（害はない）
        val onFocusChanged = View.OnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.scrollView.post { scrollSheetToTop() }
            }
        }
        binding.loginIdInput.onFocusChangeListener = onFocusChanged
        binding.passwordInput.onFocusChangeListener = onFocusChanged
    }

    private fun isTyping(): Boolean {
        return binding.loginIdInput.hasFocus() || binding.passwordInput.hasFocus()
    }

    /**
     * シートの上端が、ステータスバーのすぐ下に来るまでスクロールする。
     * ステータスバーの高さ分を残すのは、時計・電池のアイコンが白いため。
     * シートを画面の一番上まで上げると、白いアイコンが白いシートに重なって見えなくなる。
     */
    private fun scrollSheetToTop() {
        // post で後から呼ばれるので、その間に画面が閉じていたら何もしない
        if (_binding == null) {
            return
        }
        binding.scrollView.smoothScrollTo(0, sheetScrollY(binding.sheet.top, statusBarHeight))
    }

    /**
     * 欄のエラーを出す／消す（M-001 ②）。
     * エラーがあるとき：箱を赤い太枠にし、欄の下にアイコン付きのエラー文を出す。
     * errorRes が null のとき：元の枠に戻し、エラー文を隠す。
     */
    private fun showFieldError(box: LinearLayout, errorRow: View, errorText: TextView, errorRes: Int?) {
        if (errorRes == null) {
            box.setBackgroundResource(R.drawable.bg_text_field)
            errorRow.visibility = View.GONE
        } else {
            box.setBackgroundResource(R.drawable.bg_text_field_error)
            errorText.setText(errorRes)
            errorRow.visibility = View.VISIBLE
        }
    }

    /** パスワードを見せる／隠す。ボタンの文字も「隠す／表示」に切り替える */
    private fun showPassword(visible: Boolean) {
        val input = binding.passwordInput
        if (visible) {
            input.transformationMethod = HideReturnsTransformationMethod.getInstance()
            binding.passwordToggle.setText(R.string.password_hide)
        } else {
            input.transformationMethod = PasswordTransformationMethod.getInstance()
            binding.passwordToggle.setText(R.string.password_show)
        }
        // 見せ方を変えるとカーソルが先頭に戻るので、文字の最後に戻す
        input.setSelection(input.text.length)
    }
}

/*
 * 以下の2つは、白いシートを上げる処理のうち「計算」の部分。
 * View を使わない普通の関数にしておくと、端末やエミュレーターがなくても JUnit だけでテストできる
 * （CI でも .\gradlew.bat test だけで動く）。
 */

/**
 * シートを上げるかどうか。
 * スクロールの範囲が前より低くなった（＝キーボードが出た）うえで、入力欄に入力中のときだけ上げる。
 * 最初の配置では前の高さが 0 なので、上げない。
 */
fun shouldRaiseSheet(oldHeight: Int, newHeight: Int, isTyping: Boolean): Boolean {
    val keyboardOpened = newHeight < oldHeight
    return keyboardOpened && isTyping
}

/**
 * シートの上端をステータスバーのすぐ下に置くための、スクロールの位置（px）。
 * スクロールの位置はマイナスにできないので、0 より小さくなるときは 0 にする。
 */
fun sheetScrollY(sheetTop: Int, statusBarHeight: Int): Int {
    val y = sheetTop - statusBarHeight
    if (y < 0) {
        return 0
    }
    return y
}
