package com.ute.foodgo.chuquan

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityDanhSachMonAnBinding

class DanhSachMonAnActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDanhSachMonAnBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDanhSachMonAnBinding.inflate(layoutInflater)
        setContentView(binding.root)

        xuLyDieuHuong()
    }

    private fun xuLyDieuHuong() {
        binding.navTongQuan.setOnClickListener {
            startActivity(
                Intent(this, TrangChuChuQuanActivity::class.java)
            )
            finish()
        }

        binding.navDonHang.setOnClickListener {
            startActivity(
                Intent(this, QuanLyDonHangActivity::class.java)
            )
            finish()
        }

        binding.navMonAn.setOnClickListener {
            // Đang ở màn hình Món ăn
        }

        binding.navTaiKhoan.setOnClickListener {
            // Chức năng tài khoản sẽ triển khai sau
        }
    }
}