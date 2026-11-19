package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityCaNhanBinding

class CaNhanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCaNhanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCaNhanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnLuuDiaChi.setOnClickListener {
            val diaChiMoi = binding.etDiaChi.text.toString().trim()
            if (diaChiMoi.isNotEmpty()) {
                binding.tvDiaChiMacDinh.text = "Địa chỉ: $diaChiMoi"
                Toast.makeText(this, "Đã cập nhật địa chỉ giao hàng", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Vui lòng nhập địa chỉ hợp lệ", Toast.LENGTH_SHORT).show()
            }
        }

        binding.itemLichSuDon.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }

        binding.itemThongBao.setOnClickListener {
            startActivity(Intent(this, ThongBaoActivity::class.java))
        }

        binding.navTrangChu.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }

        binding.navDonHang.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }

        binding.navThongBao.setOnClickListener {
            startActivity(Intent(this, ThongBaoActivity::class.java))
        }
    }
}