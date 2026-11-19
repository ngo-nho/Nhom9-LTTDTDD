package com.ute.foodgo.common

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityDangNhapBinding
import com.ute.foodgo.chuquan.TrangChuChuQuanActivity

class DangNhapActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDangNhapBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDangNhapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        xuLyDangNhap()
        xuLyDangKy()
    }

    private fun xuLyDangNhap() {
        binding.btnDangNhap.setOnClickListener {
            val taiKhoan = binding.edtTaiKhoan.text.toString().trim()
            val matKhau = binding.edtMatKhauDangNhap.text.toString()

            if (taiKhoan.isEmpty()) {
                binding.edtTaiKhoan.error = "Vui lòng nhập email hoặc số điện thoại"
                binding.edtTaiKhoan.requestFocus()
                return@setOnClickListener
            }

            if (matKhau.isEmpty()) {
                binding.edtMatKhauDangNhap.error = "Vui lòng nhập mật khẩu"
                binding.edtMatKhauDangNhap.requestFocus()
                return@setOnClickListener
            }

            Toast.makeText(
                this,
                "Thông tin hợp lệ",
                Toast.LENGTH_SHORT
            ).show()

            val intent = Intent(this, TrangChuChuQuanActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun xuLyDangKy() {
        binding.tvDangKy.setOnClickListener {
            startActivity(Intent(this, DangKyActivity::class.java))
            finish()
        }
    }
}
