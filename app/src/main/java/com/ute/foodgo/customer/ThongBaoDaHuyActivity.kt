package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityThongBaoDaHuyBinding

class ThongBaoDaHuyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityThongBaoDaHuyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityThongBaoDaHuyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val lyDoHuy = intent.getStringExtra("LY_DO_HUY") ?: "Đổi ý / Đặt nhầm món"
        binding.tvNoiDungThongBaoHuy.text =
            "Lý do: $lyDoHuy. Nếu bạn đã thanh toán online, khoản tiền sẽ được hoàn lại theo chính sách."

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnXemLichSuHuy.setOnClickListener {
            val intent = Intent(this, LichSuDonHangDaHuyActivity::class.java)
            intent.putExtra("LY_DO_HUY", lyDoHuy)
            startActivity(intent)
        }

        binding.btnVeTrangChu.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }
    }
}