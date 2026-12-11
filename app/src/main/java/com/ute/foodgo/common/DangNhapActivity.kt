package com.ute.foodgo.common

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.chuquan.TrangChuChuQuanActivity
import com.ute.foodgo.driver.TrangChuActivity
import com.ute.foodgo.databinding.ActivityDangNhapBinding

class DangNhapActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDangNhapBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDangNhapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Nhận thông tin từ màn hình đăng ký
        binding.edtTaiKhoan.setText(
            intent.getStringExtra("tai_khoan_dang_ky") ?: ""
        )

        xuLyDangNhap()
        xuLyDangKy()
    }

    private fun xuLyDangNhap() {
        binding.btnDangNhap.setOnClickListener {

            val taiKhoanNhap = binding.edtTaiKhoan.text.toString().trim()
            val matKhau = binding.edtMatKhauDangNhap.text.toString()

            if (taiKhoanNhap.isEmpty()) {
                binding.edtTaiKhoan.error =
                    "Vui lòng nhập email hoặc số điện thoại"
                binding.edtTaiKhoan.requestFocus()
                return@setOnClickListener
            }

            if (matKhau.isEmpty()) {
                binding.edtMatKhauDangNhap.error =
                    "Vui lòng nhập mật khẩu"
                binding.edtMatKhauDangNhap.requestFocus()
                return@setOnClickListener
            }

            val taiKhoan = TaiKhoanRepository.dangNhap(
                this,
                taiKhoanNhap,
                matKhau
            )

            if (taiKhoan == null) {
                Toast.makeText(
                    this,
                    "Tài khoản hoặc mật khẩu không chính xác",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Lưu phiên đăng nhập
            PhienDangNhap.luu(this, taiKhoan)

            // Điều hướng theo vai trò
            when (taiKhoan.vaiTro) {

                "CHU_QUAN" -> {
                    val intent = Intent(
                        this,
                        TrangChuChuQuanActivity::class.java
                    )

                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)
                }

                "TAI_XE" -> {
                    val intent = Intent(
                        this,
                        TrangChuActivity::class.java
                    )

                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)
                }

                "KHACH_HANG" -> {
                    Toast.makeText(
                        this,
                        "Đăng nhập thành công - Khách hàng",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Chờ tích hợp màn hình actor Khách hàng
                }

                else -> {
                    Toast.makeText(
                        this,
                        "Role tài khoản không hợp lệ",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun xuLyDangKy() {
        binding.tvDangKy.setOnClickListener {
            startActivity(
                Intent(this, DangKyActivity::class.java)
            )
            finish()
        }
    }
}
