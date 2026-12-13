package com.ute.foodgo.common

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.admin.DashboardAdminActivity
import com.ute.foodgo.chuquan.TrangChuChuQuanActivity
import com.ute.foodgo.customer.TrangChuActivity as CustomerTrangChuActivity
import com.ute.foodgo.databinding.ActivityDangNhapBinding
import com.ute.foodgo.driver.TrangChuActivity as DriverTrangChuActivity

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

            // Chuẩn hóa tên vai trò để tránh lệch chữ hoa/thường hoặc khoảng trắng
            val vaiTroChuan = taiKhoan.vaiTro.trim().uppercase()

            val dichActivity: Class<*>? = when (vaiTroChuan) {
                "KHACH_HANG", "CUSTOMER", "USER" ->
                    CustomerTrangChuActivity::class.java

                "CHU_QUAN", "OWNER", "SHOP_OWNER", "MERCHANT" ->
                    TrangChuChuQuanActivity::class.java

                "TAI_XE", "DRIVER", "SHIPPER" ->
                    DriverTrangChuActivity::class.java

                "ADMIN", "QUAN_TRI" ->
                    DashboardAdminActivity::class.java

                else -> null
            }

            if (dichActivity != null) {
                val intent = Intent(this, dichActivity).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            } else {
                Toast.makeText(
                    this,
                    "Role tài khoản không hợp lệ: ${taiKhoan.vaiTro}",
                    Toast.LENGTH_SHORT
                ).show()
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