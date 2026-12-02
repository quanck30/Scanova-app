package ecccomp.quan.scanova.app.ui.password

import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.databinding.FragmentPasswordBinding
import ecccomp.quan.scanova.app.ui.common.raiseSheetWhenTyping

/**
 * M-012 パスワード設定画面（いまは ① 初期設定の通常の状態だけ）。
 * 表示と操作の受け取りだけをする。状態は PasswordViewModel が持つ。
 * binding の持ち方・observe の書き方は LoginFragment と同じ（理由はそちらのコメントを参照）。
 */
class PasswordFragment : Fragment() {

    private var _binding: FragmentPasswordBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PasswordViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        keepTitleBelowStatusBar()
        // 入力欄を押したら白いシートを画面の上まで上げる（共通の処理：ui/common/SheetKeyboard.kt）。
        // 通常変更（⑤）の「現在のパスワード」欄を作ったら、このリストに足す
        raiseSheetWhenTyping(
            binding.scrollView,
            binding.sheet,
            listOf(binding.newPasswordInput, binding.confirmPasswordInput)
        )

        viewModel.isNewPasswordVisible.observe(viewLifecycleOwner) { visible ->
            showPassword(binding.newPasswordInput, binding.newPasswordToggle, visible)
        }
        viewModel.isConfirmPasswordVisible.observe(viewLifecycleOwner) { visible ->
            showPassword(binding.confirmPasswordInput, binding.confirmPasswordToggle, visible)
        }

        viewModel.navigateToLogin.observe(viewLifecycleOwner) { shouldNavigate ->
            if (shouldNavigate) {
                findNavController().navigate(R.id.action_password_to_login)
                viewModel.onNavigatedToLogin()
            }
        }

        viewModel.navigateToDevice.observe(viewLifecycleOwner) { shouldNavigate ->
            if (shouldNavigate) {
                findNavController().navigate(R.id.action_password_to_device)
                viewModel.onNavigatedToDevice()
            }
        }

        binding.submitButton.setOnClickListener {
            viewModel.onSubmitClicked()
        }

        binding.backToLoginButton.setOnClickListener {
            viewModel.onBackToLoginClicked()
        }

        binding.newPasswordToggle.setOnClickListener {
            viewModel.onNewPasswordToggleClicked()
        }
        binding.confirmPasswordToggle.setOnClickListener {
            viewModel.onConfirmPasswordToggleClicked()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /**
     * 画面名の上の余白を「48dp＋ステータスバーの高さ」にする。
     * ログイン画面の keepLogoBelowStatusBar と同じ理由（緑の帯はステータスバーの裏まで伸びているため）。
     */
    private fun keepTitleBelowStatusBar() {
        val baseTop = resources.getDimensionPixelSize(R.dimen.space_48)
        ViewCompat.setOnApplyWindowInsetsListener(binding.titleRow) { v, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            v.setPadding(v.paddingLeft, baseTop + statusBarTop, v.paddingRight, v.paddingBottom)
            insets
        }
    }

    /**
     * パスワードを見せる／隠す。ボタンの文字も「隠す／表示」に切り替える。
     * 欄が2つあるので、どの欄とボタンかを引数で受け取る（LoginFragment の showPassword と同じ処理）。
     */
    private fun showPassword(input: EditText, toggle: TextView, visible: Boolean) {
        if (visible) {
            input.transformationMethod = HideReturnsTransformationMethod.getInstance()
            toggle.setText(R.string.password_hide)
        } else {
            input.transformationMethod = PasswordTransformationMethod.getInstance()
            toggle.setText(R.string.password_show)
        }
        // 見せ方を変えるとカーソルが先頭に戻るので、文字の最後に戻す
        input.setSelection(input.text.length)
    }
}
