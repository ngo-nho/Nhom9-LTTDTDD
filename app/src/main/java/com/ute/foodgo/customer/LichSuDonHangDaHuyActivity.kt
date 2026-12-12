package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityLichSuDonHangDaHuyBinding

class LichSuDonHangDaHuyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLichSuDonHangDaHuyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLichSuDonHangDaHuyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val lyDoHuy = intent.getStringExtra("LY_DO_HUY")
        if (!lyDoHuy.isNullOrBlank()) {
            binding.tvLyDoHuyHienThi.text = "Lý do: $lyDoHuy"
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.tabTatCaDon.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }

        binding.btnXemThongBaoHuy.setOnClickListener {
            val nextIntent = Intent(this, ThongBaoDaHuyActivity::class.java)
            nextIntent.putExtra("LY_DO_HUY", lyDoHuy ?: "Đổi ý / Đặt nhầm món")
            startActivity(nextIntent)
        }

        binding.btnDatLai.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }
    }
}