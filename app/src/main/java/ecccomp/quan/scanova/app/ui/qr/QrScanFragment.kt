package ecccomp.quan.scanova.app.ui.qr

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import ecccomp.quan.scanova.app.databinding.FragmentQrScanBinding

/**
 * M-003 QRコード読取（いまは枠だけ。ホームの「QRで出席する」から移れることを試すため先に置く）。
 * カメラ（CameraX＋ML Kit）・許可のお願い・結果のシートは、M-003 を作るときに入れる。
 * 戻るのは、端末の「戻る」（nav_graph の前の画面＝ホームへ戻る）。
 */
class QrScanFragment : Fragment() {

    // binding の持ち方は LoginFragment と同じ（画面が消えたら null に戻す）
    private var _binding: FragmentQrScanBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQrScanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
