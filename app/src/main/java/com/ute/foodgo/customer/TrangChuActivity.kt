package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityTrangChuBinding

class TrangChuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrangChuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrangChuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvSearchBar.setOnClickListener {
            startActivity(Intent(this, TimKiemActivity::class.java))
        }

        binding.cardQuanAnNgon.setOnClickListener {
            startActivity(Intent(this, ChiTietQuanActivity::class.java))
        }

        binding.navDonHang.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }

        binding.navThongBao.setOnClickListener {
            startActivity(Intent(this, ThongBaoActivity::class.java))
        }

        binding.navCaNhan.setOnClickListener {
            startActivity(Intent(this, CaNhanActivity::class.java))
        }
    }
}