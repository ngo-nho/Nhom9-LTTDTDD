package com.ute.foodgo.common

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityDangKyBinding

class DangKyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDangKyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDangKyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        xuLyChonVaiTro()
        xuLyDangKy()
        xuLyDangNhap()

        capNhatGiaoDienVaiTro(R.id.rbKhachHang)
    }

    private fun xuLyChonVaiTro() {
        binding.rgVaiTro.setOnCheckedChangeListener { _, id ->
            capNhatGiaoDienVaiTro(id)
        }
    }

    private fun capNhatGiaoDienVaiTro(idVaiTro: Int) {
        binding.nhomEmail.visibility = View.GONE
        binding.nhomChuQuan.visibility = View.GONE
        binding.nhomTaiXe.visibility = View.GONE

        binding.rbKhachHang.setBackgroundResource(R.drawable.bg_vai_tro)
        binding.rbChuQuan.setBackgroundResource(R.drawable.bg_vai_tro)
        binding.rbTaiXe.setBackgroundResource(R.drawable.bg_vai_tro)

        binding.rbKhachHang.setTextColor(getColor(android.R.color.darker_gray))
        binding.rbChuQuan.setTextColor(getColor(android.R.color.darker_gray))
        binding.rbTaiXe.setTextColor(getColor(android.R.color.darker_gray))

        when (idVaiTro) {
            R.id.rbKhachHang -> {
                binding.rbKhachHang.setBackgroundResource(R.drawable.bg_vai_tro_chon)
                binding.rbKhachHang.setTextColor(getColor(R.color.xanh_foodgo))
            }

            R.id.rbChuQuan -> {
                binding.nhomEmail.visibility = View.VISIBLE
                binding.nhomChuQuan.visibility = View.VISIBLE
                binding.rbChuQuan.setBackgroundResource(R.drawable.bg_vai_tro_chon)
                binding.rbChuQuan.setTextColor(getColor(R.color.xanh_foodgo))
            }

            R.id.rbTaiXe -> {
                binding.nhomEmail.visibility = View.VISIBLE
                binding.nhomTaiXe.visibility = View.VISIBLE
                binding.rbTaiXe.setBackgroundResource(R.drawable.bg_vai_tro_chon)
                binding.rbTaiXe.setTextColor(getColor(R.color.xanh_foodgo))
            }
        }
    }

    private fun xuLyDangNhap() {
        binding.tvDangNhap.setOnClickListener {
            startActivity(Intent(this, DangNhapActivity::class.java))
        }
    }

    private fun xuLyDangKy() {
        binding.btnDangKy.setOnClickListener {
            kiemTraDuLieu()
        }
    }

    private fun kiemTraDuLieu() {
        val hoTen = binding.edtHoTen.text.toString().trim()
        val soDienThoai = binding.edtSoDienThoai.text.toString().trim()
        val matKhau = binding.edtMatKhau.text.toString()
        val xacNhanMatKhau = binding.edtXacNhanMatKhau.text.toString()

        val vaiTroId = binding.rgVaiTro.checkedRadioButtonId
        val laChuQuan = vaiTroId == R.id.rbChuQuan
        val laTaiXe = vaiTroId == R.id.rbTaiXe
        val laKhachHang = vaiTroId == R.id.rbKhachHang

        if (hoTen.length < 3) {
            binding.edtHoTen.error = "Họ tên phải có ít nhất 3 ký tự"
            binding.edtHoTen.requestFocus()
            return
        }

        if (!soDienThoai.matches(Regex("^0[0-9]{9}$"))) {
            binding.edtSoDienThoai.error = "Số điện thoại phải có 10 chữ số"
            binding.edtSoDienThoai.requestFocus()
            return
        }

        var email = ""

        if (laChuQuan || laTaiXe) {
            email = binding.edtEmail.text.toString().trim()

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.edtEmail.error = "Email không hợp lệ"
                binding.edtEmail.requestFocus()
                return
            }
        }

        if (matKhau.length < 6) {
            binding.edtMatKhau.error = "Mật khẩu phải có ít nhất 6 ký tự"
            binding.edtMatKhau.requestFocus()
            return
        }

        if (xacNhanMatKhau != matKhau) {
            binding.edtXacNhanMatKhau.error = "Mật khẩu không khớp"
            binding.edtXacNhanMatKhau.requestFocus()
            return
        }

        var tenQuan = ""
        var diaChiQuan = ""
        var loaiPhuongTien = ""
        var bienSo = ""

        if (laChuQuan) {
            tenQuan = binding.edtTenQuan.text.toString().trim()
            diaChiQuan = binding.edtDiaChiQuan.text.toString().trim()

            if (tenQuan.isEmpty()) {
                binding.edtTenQuan.error = "Vui lòng nhập tên quán"
                binding.edtTenQuan.requestFocus()
                return
            }

            if (diaChiQuan.isEmpty()) {
                binding.edtDiaChiQuan.error = "Vui lòng nhập địa chỉ quán"
                binding.edtDiaChiQuan.requestFocus()
                return
            }
        }

        if (laTaiXe) {
            loaiPhuongTien = binding.edtLoaiPhuongTien.text.toString().trim()
            bienSo = binding.edtBienSo.text.toString().trim()

            if (loaiPhuongTien.isEmpty()) {
                binding.edtLoaiPhuongTien.error = "Vui lòng nhập loại phương tiện"
                binding.edtLoaiPhuongTien.requestFocus()
                return
            }

            if (bienSo.isEmpty()) {
                binding.edtBienSo.error = "Vui lòng nhập biển số"
                binding.edtBienSo.requestFocus()
                return
            }
        }

        if (!binding.cbDongYDieuKhoan.isChecked) {
            Toast.makeText(
                this,
                "Vui lòng đồng ý với điều khoản",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val role = when {
            laKhachHang -> "KHACH_HANG"
            laChuQuan -> "CHU_QUAN"
            laTaiXe -> "TAI_XE"
            else -> {
                Toast.makeText(this, "Vui lòng chọn vai trò", Toast.LENGTH_SHORT).show()
                return
            }
        }

        val taiKhoanMoi = TaiKhoan(
            id = "",
            hoTen = hoTen,
            soDienThoai = soDienThoai,
            email = email,
            matKhau = matKhau,
            vaiTro = role,
            tenQuan = tenQuan,
            diaChiQuan = diaChiQuan,
            loaiPhuongTien = loaiPhuongTien,
            bienSo = bienSo
        )

        val loi = TaiKhoanRepository.dangKy(this, taiKhoanMoi)

        if (loi != null) {
            Toast.makeText(this, loi, Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "Đăng ký tài khoản thành công", Toast.LENGTH_SHORT).show()

        val intent = Intent(this, DangNhapActivity::class.java)
        intent.putExtra("tai_khoan_dang_ky", email.ifBlank { soDienThoai })
        startActivity(intent)
        finish()
    }
}