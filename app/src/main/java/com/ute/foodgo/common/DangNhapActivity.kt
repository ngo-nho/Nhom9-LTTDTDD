package com.ute.foodgo.common

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.admin.DashboardAdminActivity
import com.ute.foodgo.chuquan.TrangChuChuQuanActivity
import com.ute.foodgo.customer.TrangChuActivity as CustomerTrangChuActivity
import com.ute.foodgo.databinding.ActivityDangNhapBinding
import com.ute.foodgo.driver.TrangChuActivity as DriverTrangChuActivity
import kotlinx.coroutines.launch

class DangNhapActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDangNhapBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDangNhapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Nhận thông tin tài khoản vừa tạo từ màn hình đăng ký
        val taiKhoanTuDangKy = intent.getStringExtra("tai_khoan_dang_ky")
        if (!taiKhoanTuDangKy.isNullOrBlank()) {
            binding.edtTaiKhoan.setText(taiKhoanTuDangKy)
        }

        xuLyDangNhap()
        xuLyDangKy()
    }

    private fun xuLyDangNhap() {
        binding.btnDangNhap.setOnClickListener {

            val taiKhoanNhap = binding.edtTaiKhoan.text.toString().trim()
            val matKhau = binding.edtMatKhauDangNhap.text.toString()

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

                    val vaiTroChuan = taiKhoan.vaiTro.trim().uppercase()

                    when (vaiTroChuan) {
                        "KHACH_HANG", "CUSTOMER", "USER" -> {
                            moManHinh(CustomerTrangChuActivity::class.java)
                        }

                        "CHU_QUAN", "OWNER", "SHOP_OWNER", "MERCHANT" -> {
                            moManHinh(TrangChuChuQuanActivity::class.java)
                        }

                        "TAI_XE", "DRIVER", "SHIPPER" -> {
                            moManHinh(DriverTrangChuActivity::class.java)
                        }

                        "ADMIN", "QUAN_TRI" -> {
                            moManHinh(DashboardAdminActivity::class.java)
                        }

                        else -> {
                            PhienDangNhap.dangXuat(this@DangNhapActivity)
                            thongBao("Vai trò tài khoản không hợp lệ: ${taiKhoan.vaiTro}")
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