package ecccomp.quan.scanova.app.ui.device

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import ecccomp.quan.scanova.app.R
import ecccomp.quan.scanova.app.databinding.FragmentDeviceRegisterBinding

/**
 * M-010 端末登録画面（いまは ① 登録の案内の通常の状態だけ）。
 * 表示と操作の受け取りだけをする。状態は DeviceRegisterViewModel が持つ。
 * binding の持ち方・observe の書き方は LoginFragment と同じ（理由はそちらのコメントを参照）。
 */
class DeviceRegisterFragment : Fragment() {

    private var _binding: FragmentDeviceRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DeviceRegisterViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeviceRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        keepTitleBelowStatusBar()

        // 「この端末」に機種名（例：Pixel 8）を出す（6.3 P1）。
        // Build.MODEL は Android が持っている機種名。サーバーには送らず、表示するだけ。
        // 端末を見分ける ANDROID_ID は、利用者に見せる必要がないので出さない。
        binding.deviceName.text = Build.MODEL

        viewModel.navigateToLogin.observe(viewLifecycleOwner) { shouldNavigate ->
            if (shouldNavigate) {
                findNavController().navigate(R.id.action_device_to_login)
                viewModel.onNavigatedToLogin()
            }
        }

        viewModel.navigateToHome.observe(viewLifecycleOwner) { shouldNavigate ->
            if (shouldNavigate) {
                findNavController().navigate(R.id.action_device_to_home)
                viewModel.onNavigatedToHome()
            }
        }

        binding.registerButton.setOnClickListener {
            viewModel.onRegisterClicked()
        }

        binding.logoutButton.setOnClickListener {
            viewModel.onLogoutClicked()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /** 画面名の上の余白を「48dp＋ステータスバーの高さ」にする（PasswordFragment と同じ） */
    private fun keepTitleBelowStatusBar() {
        val baseTop = resources.getDimensionPixelSize(R.dimen.space_48)
        ViewCompat.setOnApplyWindowInsetsListener(binding.titleRow) { v, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            v.setPadding(v.paddingLeft, baseTop + statusBarTop, v.paddingRight, v.paddingBottom)
            insets
        }
    }
}
