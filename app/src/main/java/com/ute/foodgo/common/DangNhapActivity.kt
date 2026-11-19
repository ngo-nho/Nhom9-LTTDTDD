
package com.ute.foodgo.common

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.R

class DangNhapActivity : AppCompatActivity() {

    private lateinit var edtSoDienThoai: EditText
    private lateinit var edtMatKhau: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dang_nhap)

        anhXaGiaoDien()
        xuLySuKien()
    }

    private fun anhXaGiaoDien() {
        edtSoDienThoai = findViewById(R.id.edtSoDienThoai)
        edtMatKhau = findViewById(R.id.edtMatKhau)
    }

    private fun xuLySuKien() {

        // Chuyen sang man hinh dang ky
        findViewById<TextView>(R.id.tvDangKy).setOnClickListener {
            startActivity(Intent(this, DangKyActivity::class.java))
        }

        // Xu ly quen mat khau
        findViewById<TextView>(R.id.tvQuenMatKhau).setOnClickListener {
            Toast.makeText(
                this,
                "Chức năng quên mật khẩu sẽ được phát triển sau",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Dang nhap Google
        findViewById<TextView>(R.id.btnDangNhapGoogle).setOnClickListener {
            Toast.makeText(
                this,
                "Đăng nhập Google chưa được tích hợp",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Dang nhap Facebook
        findViewById<TextView>(R.id.btnDangNhapFacebook).setOnClickListener {
            Toast.makeText(
                this,
                "Đăng nhập Facebook chưa được tích hợp",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Nut dang nhap
        findViewById<View>(R.id.btnDangNhap).setOnClickListener {
            kiemTraDangNhap()
        }
    }

    private fun kiemTraDangNhap() {
        val soDienThoai = edtSoDienThoai.text.toString().trim()
        val matKhau = edtMatKhau.text.toString()

        // Kiem tra so dien thoai
        if (soDienThoai.isEmpty()) {
            edtSoDienThoai.error = "Vui lòng nhập số điện thoại"
            edtSoDienThoai.requestFocus()
            return
        }

        if (!soDienThoai.matches(Regex("^0[0-9]{9}$"))) {
            edtSoDienThoai.error =
                "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0"
            edtSoDienThoai.requestFocus()
            return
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

        Toast.makeText(
            this,
            "Thông tin hợp lệ! Chức năng xác thực tài khoản sẽ được kết nối với API sau.",
            Toast.LENGTH_LONG
        ).show()
    }
}
