package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityChiTietQuanBinding

class ChiTietQuanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChiTietQuanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChiTietQuanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.cardMon1.setOnClickListener {
            val intent = Intent(this, ChiTietMonAnActivity::class.java)
            intent.putExtra("TEN_MON", "Cơm Tấm Sườn Nướng")
            intent.putExtra("GIA_MON", "45.000đ")
            startActivity(intent)
        }

        binding.cardMon2.setOnClickListener {
            val intent = Intent(this, ChiTietMonAnActivity::class.java)
            intent.putExtra("TEN_MON", "Phở Bò Gân")
            intent.putExtra("GIA_MON", "50.000đ")
            startActivity(intent)
        }

        binding.btnXemGioHang.setOnClickListener {
            startActivity(Intent(this, GioHangActivity::class.java))
        }
    }
}