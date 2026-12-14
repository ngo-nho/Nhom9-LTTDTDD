package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.data.repository.DonHangRepository as DonHangSupabaseRepository
import com.ute.foodgo.databinding.ActivityThongBaoDaHuyBinding
import kotlinx.coroutines.launch

class ThongBaoDaHuyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityThongBaoDaHuyBinding
    private var maDonHuy: String = ""
    private var lyDoHuy: String = "Đổi ý / Đặt nhầm món"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityThongBaoDaHuyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        maDonHuy = intent.getStringExtra("MA_DON").orEmpty()
        lyDoHuy = intent.getStringExtra("LY_DO_HUY")?.takeIf { it.isNotBlank() }
            ?: "Đổi ý / Đặt nhầm món"
        capNhatNoiDung()

        if (maDonHuy.isNotBlank()) {
            lifecycleScope.launch {
                try {
                    val don = DonHangSupabaseRepository.getById(maDonHuy)
                    if (don != null && don.lyDoHuy.isNotBlank()) {
                        lyDoHuy = don.lyDoHuy
                        capNhatNoiDung()
                    }
                } catch (_: Exception) {
                    // Giữ lý do từ Intent nếu lỗi mạng
                }
            }
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnXemLichSuHuy.setOnClickListener {
            val intent = Intent(this, LichSuDonHangDaHuyActivity::class.java).apply {
                putExtra("MA_DON", maDonHuy)
                putExtra("LY_DO_HUY", lyDoHuy)
            }
            startActivity(intent)
        }

        binding.btnVeTrangChu.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }
    }

    private fun capNhatNoiDung() {
        val prefixMaDon = if (maDonHuy.isNotBlank()) "Đơn #$maDonHuy • " else ""
        binding.tvNoiDungThongBaoHuy.text =
            "${prefixMaDon}Lý do: $lyDoHuy. Nếu bạn đã thanh toán online, khoản tiền sẽ được hoàn lại theo chính sách."
    }
}