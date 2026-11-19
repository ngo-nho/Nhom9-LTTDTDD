package com.ute.foodgo.common

import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.R
import com.google.android.material.textfield.TextInputEditText
import android.util.Patterns
import android.content.Intent
import android.os.Handler
import android.os.Looper

class DangKyActivity : AppCompatActivity() {

    private lateinit var rgVaiTro: RadioGroup
    private lateinit var rbKhachHang: RadioButton
    private lateinit var rbChuQuan: RadioButton
    private lateinit var rbTaiXe: RadioButton

    private lateinit var edtHoTen: EditText
    private lateinit var edtSoDienThoai: EditText
    private lateinit var edtEmail: EditText
    private lateinit var edtMatKhau: TextInputEditText
    private lateinit var edtXacNhanMatKhau: TextInputEditText

    private lateinit var edtTenQuan: EditText
    private lateinit var edtDiaChiQuan: EditText
    private lateinit var edtLoaiPhuongTien: EditText
    private lateinit var edtBienSo: EditText

    private lateinit var cbDongYDieuKhoan: CheckBox

    private lateinit var nhomEmail: LinearLayout
    private lateinit var nhomChuQuan: LinearLayout
    private lateinit var nhomTaiXe: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dang_ky)

        anhXaGiaoDien()
        xuLyChonVaiTro()
        xuLyDangKy()
        xuLyChuyenDangNhap()

        capNhatGiaoDienVaiTro(R.id.rbKhachHang)
    }

    private fun anhXaGiaoDien() {
        rgVaiTro = findViewById(R.id.rgVaiTro)

        rbKhachHang = findViewById(R.id.rbKhachHang)
        rbChuQuan = findViewById(R.id.rbChuQuan)
        rbTaiXe = findViewById(R.id.rbTaiXe)

        edtHoTen = findViewById(R.id.edtHoTen)
        edtSoDienThoai = findViewById(R.id.edtSoDienThoai)
        edtEmail = findViewById(R.id.edtEmail)
        edtMatKhau = findViewById(R.id.edtMatKhau)
        edtXacNhanMatKhau = findViewById(R.id.edtXacNhanMatKhau)

        edtTenQuan = findViewById(R.id.edtTenQuan)
        edtDiaChiQuan = findViewById(R.id.edtDiaChiQuan)
        edtLoaiPhuongTien = findViewById(R.id.edtLoaiPhuongTien)
        edtBienSo = findViewById(R.id.edtBienSo)

        cbDongYDieuKhoan = findViewById(R.id.cbDongYDieuKhoan)

        nhomEmail = findViewById(R.id.nhomEmail)
        nhomChuQuan = findViewById(R.id.nhomChuQuan)
        nhomTaiXe = findViewById(R.id.nhomTaiXe)
    }

    private fun xuLyChonVaiTro() {
        rgVaiTro.setOnCheckedChangeListener { _, id ->
            capNhatGiaoDienVaiTro(id)
        }
    }

    private fun capNhatGiaoDienVaiTro(idVaiTro: Int) {
        nhomEmail.visibility = View.GONE
        nhomChuQuan.visibility = View.GONE
        nhomTaiXe.visibility = View.GONE

        rbKhachHang.setBackgroundResource(R.drawable.bg_vai_tro)
        rbChuQuan.setBackgroundResource(R.drawable.bg_vai_tro)
        rbTaiXe.setBackgroundResource(R.drawable.bg_vai_tro)

        rbKhachHang.setTextColor(getColor(android.R.color.darker_gray))
        rbChuQuan.setTextColor(getColor(android.R.color.darker_gray))
        rbTaiXe.setTextColor(getColor(android.R.color.darker_gray))

        when (idVaiTro) {
            R.id.rbKhachHang -> {
                rbKhachHang.setBackgroundResource(R.drawable.bg_vai_tro_chon)
                rbKhachHang.setTextColor(getColor(R.color.xanh_foodgo))
            }

            R.id.rbChuQuan -> {
                nhomEmail.visibility = View.VISIBLE
                nhomChuQuan.visibility = View.VISIBLE
                rbChuQuan.setBackgroundResource(R.drawable.bg_vai_tro_chon)
                rbChuQuan.setTextColor(getColor(R.color.xanh_foodgo))
            }

            R.id.rbTaiXe -> {
                nhomEmail.visibility = View.VISIBLE
                nhomTaiXe.visibility = View.VISIBLE
                rbTaiXe.setBackgroundResource(R.drawable.bg_vai_tro_chon)
                rbTaiXe.setTextColor(getColor(R.color.xanh_foodgo))
            }
        }
    }

    private fun xuLyDangKy() {
        findViewById<View>(R.id.btnDangKy).setOnClickListener {
            kiemTraDuLieuDangKy()
        }
    }
    private fun xuLyChuyenDangNhap() {
        findViewById<View>(R.id.tvDangNhap).setOnClickListener {
            startActivity(
                android.content.Intent(this, DangNhapActivity::class.java)
            )
        }
    }

    private fun kiemTraDuLieuDangKy() {
        val hoTen = edtHoTen.text.toString().trim()
        val soDienThoai = edtSoDienThoai.text.toString().trim()
        val email = edtEmail.text.toString().trim()
        val matKhau = edtMatKhau.text.toString()
        val xacNhanMatKhau = edtXacNhanMatKhau.text.toString()

        // Kiem tra ho ten
        if (hoTen.isEmpty()) {
            edtHoTen.error = "Vui lòng nhập họ và tên"
            edtHoTen.requestFocus()
            return
        }

        if (hoTen.length < 3) {
            edtHoTen.error = "Họ tên phải có ít nhất 3 ký tự"
            edtHoTen.requestFocus()
            return
        }

        // Kiem tra so dien thoai
        if (soDienThoai.isEmpty()) {
            edtSoDienThoai.error = "Vui lòng nhập số điện thoại"
            edtSoDienThoai.requestFocus()
            return
        }

        if (!soDienThoai.matches(Regex("^0[0-9]{9}$"))) {
            edtSoDienThoai.error = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0"
            edtSoDienThoai.requestFocus()
            return
        }

        // Kiem tra email voi chu quan va tai xe
        if (rbChuQuan.isChecked || rbTaiXe.isChecked) {
            if (email.isEmpty()) {
                edtEmail.error = "Vui lòng nhập email"
                edtEmail.requestFocus()
                return
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtEmail.error = "Email không đúng định dạng"
                edtEmail.requestFocus()
                return
            }
        }

        // Kiem tra mat khau
        if (matKhau.isEmpty()) {
            edtMatKhau.error = "Vui lòng nhập mật khẩu"
            edtMatKhau.requestFocus()
            return
        }

        if (matKhau.length < 6) {
            edtMatKhau.error = "Mật khẩu phải có ít nhất 6 ký tự"
            edtMatKhau.requestFocus()
            return
        }

        // Kiem tra xac nhan mat khau
        if (xacNhanMatKhau.isEmpty()) {
            edtXacNhanMatKhau.error = "Vui lòng xác nhận mật khẩu"
            edtXacNhanMatKhau.requestFocus()
            return
        }

        if (matKhau != xacNhanMatKhau) {
            edtXacNhanMatKhau.error = "Mật khẩu xác nhận không khớp"
            edtXacNhanMatKhau.requestFocus()
            return
        }

        // Kiem tra thong tin rieng cua chu quan
        if (rbChuQuan.isChecked) {
            val tenQuan = edtTenQuan.text.toString().trim()
            val diaChiQuan = edtDiaChiQuan.text.toString().trim()

            if (tenQuan.isEmpty()) {
                edtTenQuan.error = "Vui lòng nhập tên quán"
                edtTenQuan.requestFocus()
                return
            }

            if (diaChiQuan.isEmpty()) {
                edtDiaChiQuan.error = "Vui lòng nhập địa chỉ quán"
                edtDiaChiQuan.requestFocus()
                return
            }
        }

        // Kiem tra thong tin rieng cua tai xe
        if (rbTaiXe.isChecked) {
            val loaiPhuongTien = edtLoaiPhuongTien.text.toString().trim()
            val bienSo = edtBienSo.text.toString().trim()

            if (loaiPhuongTien.isEmpty()) {
                edtLoaiPhuongTien.error = "Vui lòng nhập loại phương tiện"
                edtLoaiPhuongTien.requestFocus()
                return
            }

            if (bienSo.isEmpty()) {
                edtBienSo.error = "Vui lòng nhập biển số"
                edtBienSo.requestFocus()
                return
            }
        }

        // Kiem tra dieu khoan
        if (!cbDongYDieuKhoan.isChecked) {
            Toast.makeText(
                this,
                "Vui lòng đồng ý với điều khoản sử dụng",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        Toast.makeText(
            this,
            "Đăng ký thành công!",
            Toast.LENGTH_SHORT
        ).show()

        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, DangNhapActivity::class.java)
            startActivity(intent)
            finish()
        }, 1200)
    }
}