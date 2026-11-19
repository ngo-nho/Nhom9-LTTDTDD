package com.ute.foodgo.chuquan

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityTrangChuChuQuanBinding

class TrangChuChuQuanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrangChuChuQuanBinding

    private var dangMoCua = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTrangChuChuQuanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        hienThiTrangThaiQuan()
        xuLyTrangThaiQuan()
        xuLyDieuHuong()
    }

    private fun hienThiTrangThaiQuan() {
        binding.swTrangThai.isChecked = dangMoCua

        binding.tvTrangThaiQuan.text =
            if (dangMoCua) "Đang mở cửa" else "Đang đóng cửa"

        binding.tvMoTaTrangThai.text =
            if (dangMoCua) {
                "Khách chỉ đặt được khi quán đang mở"
            } else {
                "Quán hiện không nhận đơn mới"
            }
    }

    private fun xuLyTrangThaiQuan() {
        binding.swTrangThai.setOnCheckedChangeListener { _, isChecked ->
            dangMoCua = isChecked
            hienThiTrangThaiQuan()

            thongBao(
                if (isChecked) "Quán đã mở cửa"
                else "Quán đã đóng cửa"
            )
        }
    }

    private fun xuLyDieuHuong() {
        // Nút Đơn hàng trên thanh điều hướng
        binding.navDonHang.setOnClickListener {
            moManHinhDonHang()
        }

        // Nút Xem tất cả đơn hàng
        binding.tvXemTatCa.setOnClickListener {
            moManHinhDonHang()
        }

        binding.navTongQuan.setOnClickListener {
            thongBao("Bạn đang ở trang Tổng quan")
        }

        binding.navMonAn.setOnClickListener {
            thongBao("Quản lý món ăn chưa được triển khai")
        }

        binding.navTaiKhoan.setOnClickListener {
            thongBao("Tài khoản chưa được triển khai")
        }

        binding.imgThongBao.setOnClickListener {
            thongBao("Thông báo của quán")
        }

        binding.btnChinhSua.setOnClickListener {
            thongBao("Chỉnh sửa thông tin quán chưa được triển khai")
        }
    }

    private fun moManHinhDonHang() {
        val intent = Intent(this, QuanLyDonHangActivity::class.java)
        startActivity(intent)
    }

    private fun thongBao(noiDung: String) {
        Toast.makeText(this, noiDung, Toast.LENGTH_SHORT).show()
    }
}
