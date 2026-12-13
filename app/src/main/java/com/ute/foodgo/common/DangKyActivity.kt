
package com.ute.foodgo.common

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityDangKyBinding
import kotlinx.coroutines.launch

class DangKyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDangKyBinding

    private var vaiTroDuocChon = "KHACH_HANG"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDangKyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        khoiTaoGiaoDien()
        xuLyChonVaiTro()
        xuLyDangKy()
        xuLyDangNhap()
    }

    private fun khoiTaoGiaoDien() {
        binding.rbKhachHang.isChecked = true
        capNhatGiaoDienVaiTro("KHACH_HANG")
    }

    private fun xuLyChonVaiTro() {
        binding.rgVaiTro.setOnCheckedChangeListener { _, checkedId ->

            vaiTroDuocChon = when (checkedId) {
                binding.rbKhachHang.id -> "KHACH_HANG"
                binding.rbChuQuan.id -> "CHU_QUAN"
                binding.rbTaiXe.id -> "TAI_XE"
                else -> "KHACH_HANG"
            }

            capNhatGiaoDienVaiTro(vaiTroDuocChon)
        }
    }

    private fun capNhatGiaoDienVaiTro(vaiTro: String) {

        vaiTroDuocChon = vaiTro

        binding.nhomEmail.visibility =
            if (vaiTro == "KHACH_HANG") View.GONE else View.VISIBLE

        binding.nhomChuQuan.visibility =
            if (vaiTro == "CHU_QUAN") View.VISIBLE else View.GONE

        binding.nhomTaiXe.visibility =
            if (vaiTro == "TAI_XE") View.VISIBLE else View.GONE

        capNhatMauNut(
            binding.rbKhachHang,
            vaiTro == "KHACH_HANG"
        )

        capNhatMauNut(
            binding.rbChuQuan,
            vaiTro == "CHU_QUAN"
        )

        capNhatMauNut(
            binding.rbTaiXe,
            vaiTro == "TAI_XE"
        )
    }

    private fun capNhatMauNut(
        nut: RadioButton,
        duocChon: Boolean
    ) {
        if (duocChon) {
            nut.setBackgroundResource(R.drawable.bg_vai_tro_chon)
            nut.setTextColor(Color.parseColor("#16A34A"))
        } else {
            nut.setBackgroundResource(R.drawable.bg_vai_tro)
            nut.setTextColor(Color.parseColor("#64748B"))
        }
    }

    private fun xuLyDangKy() {
        binding.btnDangKy.setOnClickListener {

            val hoTen = binding.edtHoTen.text.toString().trim()

            val soDienThoai =
                binding.edtSoDienThoai.text.toString().trim()

            val email =
                binding.edtEmail.text.toString().trim()

            val matKhau =
                binding.edtMatKhau.text.toString()

            val xacNhanMatKhau =
                binding.edtXacNhanMatKhau.text.toString()

            val tenQuan =
                binding.edtTenQuan.text.toString().trim()

            val diaChiQuan =
                binding.edtDiaChiQuan.text.toString().trim()

            val loaiPhuongTien =
                binding.edtLoaiPhuongTien.text.toString().trim()

            val bienSo =
                binding.edtBienSo.text.toString().trim()

            if (!kiemTraDuLieu(
                    hoTen,
                    soDienThoai,
                    email,
                    matKhau,
                    xacNhanMatKhau,
                    tenQuan,
                    diaChiQuan,
                    loaiPhuongTien,
                    bienSo
                )
            ) {
                return@setOnClickListener
            }

            if (!binding.cbDongYDieuKhoan.isChecked) {
                thongBao("Vui lòng đồng ý với điều khoản sử dụng")
                return@setOnClickListener
            }

            val taiKhoanMoi = TaiKhoan(
                hoTen = hoTen,
                soDienThoai = soDienThoai,
                email = email.ifBlank { null },
                matKhau = matKhau,
                vaiTro = vaiTroDuocChon,
                trangThai = if (vaiTroDuocChon == "CHU_QUAN") {
                    "CHO_DUYET"
                } else {
                    "HOAT_DONG"
                },
                diaChi = if (vaiTroDuocChon == "CHU_QUAN") {
                    diaChiQuan
                } else {
                    ""
                },
                loaiPhuongTien = loaiPhuongTien.ifBlank {
                    "Xe máy"
                },
                bienSo = bienSo,
                tenQuan = tenQuan,
                diaChiQuan = diaChiQuan
            )

            binding.btnDangKy.isEnabled = false

            lifecycleScope.launch {
                try {
                    val loi = TaiKhoanRepository.dangKy(
                        taiKhoan = taiKhoanMoi,
                        tenQuan = tenQuan,
                        diaChiQuan = diaChiQuan
                    )

                    if (loi != null) {
                        thongBao(loi)
                        return@launch
                    }

                    thongBao(
                        if (vaiTroDuocChon == "CHU_QUAN") {
                            "Đăng ký thành công. Tài khoản đang chờ duyệt."
                        } else {
                            "Đăng ký tài khoản thành công"
                        }
                    )

                    val taiKhoanDangNhap =
                        email.ifBlank { soDienThoai }

                    val intent = Intent(
                        this@DangKyActivity,
                        DangNhapActivity::class.java
                    ).apply {
                        putExtra(
                            "tai_khoan_dang_ky",
                            taiKhoanDangNhap
                        )
                    }

                    startActivity(intent)
                    finish()

                } catch (e: Exception) {
                    thongBao(
                        "Đăng ký thất bại: ${e.message ?: "Lỗi kết nối"}"
                    )
                } finally {
                    binding.btnDangKy.isEnabled = true
                }
            }
        }
    }

    private fun kiemTraDuLieu(
        hoTen: String,
        soDienThoai: String,
        email: String,
        matKhau: String,
        xacNhanMatKhau: String,
        tenQuan: String,
        diaChiQuan: String,
        loaiPhuongTien: String,
        bienSo: String
    ): Boolean {

        if (hoTen.length < 3) {
            binding.edtHoTen.error =
                "Họ tên phải có ít nhất 3 ký tự"
            binding.edtHoTen.requestFocus()
            return false
        }

        if (!soDienThoai.matches(Regex("^0[0-9]{9}$"))) {
            binding.edtSoDienThoai.error =
                "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0"
            binding.edtSoDienThoai.requestFocus()
            return false
        }

        if (vaiTroDuocChon != "KHACH_HANG") {

            if (email.isBlank()) {
                binding.edtEmail.error = "Vui lòng nhập email"
                binding.edtEmail.requestFocus()
                return false
            }

            if (!android.util.Patterns.EMAIL_ADDRESS
                    .matcher(email).matches()
            ) {
                binding.edtEmail.error = "Email không hợp lệ"
                binding.edtEmail.requestFocus()
                return false
            }
        }

        if (matKhau.length < 6) {
            binding.edtMatKhau.error =
                "Mật khẩu phải có ít nhất 6 ký tự"
            binding.edtMatKhau.requestFocus()
            return false
        }

        if (matKhau != xacNhanMatKhau) {
            binding.edtXacNhanMatKhau.error =
                "Mật khẩu xác nhận không khớp"
            binding.edtXacNhanMatKhau.requestFocus()
            return false
        }

        if (vaiTroDuocChon == "CHU_QUAN") {

            if (tenQuan.isBlank()) {
                binding.edtTenQuan.error =
                    "Vui lòng nhập tên quán"
                binding.edtTenQuan.requestFocus()
                return false
            }

            if (diaChiQuan.isBlank()) {
                binding.edtDiaChiQuan.error =
                    "Vui lòng nhập địa chỉ quán"
                binding.edtDiaChiQuan.requestFocus()
                return false
            }
        }

        if (vaiTroDuocChon == "TAI_XE") {

            if (loaiPhuongTien.isBlank()) {
                binding.edtLoaiPhuongTien.error =
                    "Vui lòng nhập loại phương tiện"
                binding.edtLoaiPhuongTien.requestFocus()
                return false
            }

            if (bienSo.isBlank()) {
                binding.edtBienSo.error =
                    "Vui lòng nhập biển số xe"
                binding.edtBienSo.requestFocus()
                return false
            }
        }

        return true
    }

    private fun xuLyDangNhap() {
        binding.tvDangNhap.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    DangNhapActivity::class.java
                )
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
