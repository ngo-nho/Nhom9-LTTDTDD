package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityThongBaoBinding

class ThongBaoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityThongBaoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityThongBaoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.cardThongBaoDon.setOnClickListener {
            startActivity(Intent(this, TheoDoiDonHangActivity::class.java))
        }

        binding.cardThongBaoUuDai.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }

        binding.navTrangChu.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }

        binding.navDonHang.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }

        binding.navCaNhan.setOnClickListener {
            startActivity(Intent(this, CaNhanActivity::class.java))
        }
        binding.cardThongBaoDaHuy.setOnClickListener {
            startActivity(Intent(this, ThongBaoDaHuyActivity::class.java))
        }
    }
}