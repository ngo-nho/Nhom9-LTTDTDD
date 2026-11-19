
package com.ute.foodgo.chuquan

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTrangChuChuQuanBinding

class TrangChuChuQuanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrangChuChuQuanBinding

    private var dangMoCua = true

    private val preferences by lazy {
        getSharedPreferences("FoodGo_Quan", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTrangChuChuQuanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Đọc trạng thái quán đã lưu
        dangMoCua = preferences.getBoolean("dangMoCua", true)

        hienThiTrangThaiQuan()
        xuLyTrangThaiQuan()
        xuLyDieuHuong()
    }

    // HIỂN THỊ GIAO DIỆN THEO TRẠNG THÁI QUÁN
    private fun hienThiTrangThaiQuan() {

        binding.swTrangThai.setOnCheckedChangeListener(null)
        binding.swTrangThai.isChecked = dangMoCua

        // Trạng thái đóng / mở cửa
        binding.tvTrangThaiQuan.text =
            if (dangMoCua) {
                "Đang mở cửa"
            } else {
                "Đang đóng cửa"
            }

        // Mô tả trạng thái
        binding.tvMoTaTrangThai.text =
            if (dangMoCua) {
                "Khách có thể đặt món khi quán đang mở cửa"
            } else {
                "Khách không thể đặt món khi quán đang đóng cửa"
            }

        // Trạng thái trực tuyến / ngoại tuyến
        binding.tvTrangThaiKetNoi.text =
            if (dangMoCua) {
                "● Trực tuyến"
            } else {
                "● Đang offline"
            }

        binding.tvTrangThaiKetNoi.setTextColor(
            getColor(
                if (dangMoCua) {
                    R.color.green_foodgo
                } else {
                    R.color.red_foodgo
                }
            )
        )

        // Màu công tắc
        binding.swTrangThai.thumbTintList =
            ColorStateList.valueOf(getColor(android.R.color.white))

        binding.swTrangThai.trackTintList =
            ColorStateList.valueOf(
                getColor(
                    if (dangMoCua) {
                        R.color.green_foodgo
                    } else {
                        R.color.gray_foodgo
                    }
                )
            )

        // Ẩn / hiện đơn hàng
        binding.cardDonHang1.visibility =
            if (dangMoCua) android.view.View.VISIBLE
            else android.view.View.GONE

        binding.cardDonHang2.visibility =
            if (dangMoCua) android.view.View.VISIBLE
            else android.view.View.GONE

        // Nội dung khu vực đơn cần xử lý
        binding.tvXemTatCa.text =
            if (dangMoCua) {
                "Xem tất cả"
            } else {
                "Chưa có đơn"
            }

        binding.tvXemTatCa.isEnabled = dangMoCua
    }

    // XỬ LÝ ĐÓNG / MỞ QUÁN
    private fun xuLyTrangThaiQuan() {

        binding.swTrangThai.setOnCheckedChangeListener { _, isChecked ->

            if (dangMoCua == isChecked) return@setOnCheckedChangeListener

            dangMoCua = isChecked

            // Lưu trạng thái
            preferences.edit()
                .putBoolean("dangMoCua", dangMoCua)
                .apply()

            hienThiTrangThaiQuan()

            thongBao(
                if (dangMoCua) {
                    "Quán đã mở cửa"
                } else {
                    "Quán đã đóng cửa"
                }
            )
        }
    }

    // XỬ LÝ ĐIỀU HƯỚNG
    private fun xuLyDieuHuong() {

        // Nút Đơn hàng
        binding.navDonHang.setOnClickListener {
            moManHinhDonHang()
        }

        // Xem tất cả đơn hàng
        binding.tvXemTatCa.setOnClickListener {
            if (dangMoCua) {
                moManHinhDonHang()
            }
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

    // MỞ TRANG QUẢN LÝ ĐƠN HÀNG
    private fun moManHinhDonHang() {
        val intent = Intent(
            this,
            QuanLyDonHangActivity::class.java
        )
        startActivity(intent)
    }

    // HIỂN THỊ THÔNG BÁO
    private fun thongBao(noiDung: String) {
        Toast.makeText(
            this,
            noiDung,
            Toast.LENGTH_SHORT
        ).show()
    }
}
