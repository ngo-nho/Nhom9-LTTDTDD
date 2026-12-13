package com.ute.foodgo.common

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.chuquan.TrangChuChuQuanActivity
import com.ute.foodgo.driver.TrangChuActivity
import com.ute.foodgo.databinding.ActivityDangNhapBinding
import kotlinx.coroutines.launch

class DangNhapActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDangNhapBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDangNhapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.edtTaiKhoan.setText(
            intent.getStringExtra("tai_khoan_dang_ky") ?: ""
        )

        xuLyDangNhap()
        xuLyDangKy()
    }

    private fun xuLyDangNhap() {
        binding.btnDangNhap.setOnClickListener {

            val taiKhoanNhap =
                binding.edtTaiKhoan.text.toString().trim()

            val matKhau =
                binding.edtMatKhauDangNhap.text.toString()

            if (taiKhoanNhap.isBlank()) {
                binding.edtTaiKhoan.error =
                    "Vui lòng nhập email hoặc số điện thoại"
                binding.edtTaiKhoan.requestFocus()
                return@setOnClickListener
            }

            if (matKhau.isBlank()) {
                binding.edtMatKhauDangNhap.error =
                    "Vui lòng nhập mật khẩu"
                binding.edtMatKhauDangNhap.requestFocus()
                return@setOnClickListener
            }

            binding.btnDangNhap.isEnabled = false

            lifecycleScope.launch {
                try {
                    val taiKhoan = TaiKhoanRepository.dangNhap(
                        taiKhoanNhap = taiKhoanNhap,
                        matKhau = matKhau
                    )

                    if (taiKhoan == null) {
                        thongBao("Tài khoản hoặc mật khẩu không chính xác")
                        return@launch
                    }

                    PhienDangNhap.luu(this@DangNhapActivity, taiKhoan)

                    when (taiKhoan.vaiTro) {
                        "CHU_QUAN" -> {
                            moManHinh(TrangChuChuQuanActivity::class.java)
                        }

                        "TAI_XE" -> {
                            moManHinh(TrangChuActivity::class.java)
                        }

                        "KHACH_HANG" -> {
                            thongBao("Đăng nhập khách hàng thành công")
                            // Sẽ kết nối màn hình khách hàng ở phần tiếp theo.
                        }

                        "ADMIN" -> {
                            thongBao("Đăng nhập quản trị viên thành công")
                            // Sẽ kết nối màn hình quản trị ở phần tiếp theo.
                        }

                        else -> {
                            PhienDangNhap.dangXuat(this@DangNhapActivity)
                            thongBao("Vai trò tài khoản không hợp lệ")
                        }
                    }

                } catch (e: Exception) {
                    thongBao(
                        "Đăng nhập thất bại: ${e.message ?: "Lỗi kết nối"}"
                    )
                } finally {
                    binding.btnDangNhap.isEnabled = true
                }
            }
        }
    }

    private fun moManHinh(manHinh: Class<*>) {
        val intent = Intent(this, manHinh).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)
    }

    private fun xuLyDangKy() {
        binding.tvDangKy.setOnClickListener {
            startActivity(
                Intent(this, DangKyActivity::class.java)
            )
            finish()
        }
    }

    private fun thongBao(noiDung: String) {
        Toast.makeText(
            this,
            noiDung,
            Toast.LENGTH_LONG
        ).show()
    }
}