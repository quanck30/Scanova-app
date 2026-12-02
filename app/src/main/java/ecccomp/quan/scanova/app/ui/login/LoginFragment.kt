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
import ecccomp.quan.scanova.app.ui.common.raiseSheetWhenTyping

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
        // 入力欄を押したら白いシートを画面の上まで上げる（共通の処理：ui/common/SheetKeyboard.kt）
        raiseSheetWhenTyping(
            binding.scrollView,
            binding.sheet,
            listOf(binding.loginIdInput, binding.passwordInput)
        )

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
            v.setPadding(v.paddingLeft, baseTop + statusBarTop, v.paddingRight, v.paddingBottom)
            insets
        }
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
