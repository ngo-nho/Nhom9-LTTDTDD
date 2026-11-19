package com.ute.foodgo.chuquan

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
        xuLyDonHang()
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

            Toast.makeText(
                this,
                if (isChecked) "Quán đã mở cửa" else "Quán đã đóng cửa",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun xuLyDonHang() {
        binding.btnNhanDon1.setOnClickListener {
            xuLyCapNhatDon("FG1024", "Đã nhận đơn")
        }

        binding.btnTuChoi1.setOnClickListener {
            xuLyCapNhatDon("FG1024", "Đã từ chối đơn")
        }

        binding.btnNhanDon2.setOnClickListener {
            xuLyCapNhatDon("FG1023", "Đã nhận đơn")
        }

        binding.btnTuChoi2.setOnClickListener {
            xuLyCapNhatDon("FG1023", "Đã từ chối đơn")
        }

        binding.tvXemTatCa.setOnClickListener {
            thongBao("Chuyển đến quản lý đơn hàng")
        }

        binding.btnChinhSua.setOnClickListener {
            thongBao("Chuyển đến chỉnh sửa thông tin quán")
        }
    }

    private fun xuLyCapNhatDon(maDon: String, trangThai: String) {
        thongBao("$maDon: $trangThai")
    }

    private fun xuLyDieuHuong() {
        binding.navTongQuan.setOnClickListener {
            thongBao("Bạn đang ở trang Tổng quan")
        }

        binding.navDonHang.setOnClickListener {
            thongBao("Chuyển đến Đơn hàng")
        }

        binding.navMonAn.setOnClickListener {
            thongBao("Chuyển đến Quản lý món ăn")
        }

        binding.navTaiKhoan.setOnClickListener {
            thongBao("Chuyển đến Tài khoản")
        }

        binding.imgThongBao.setOnClickListener {
            thongBao("Thông báo của quán")
        }
    }

    private fun thongBao(noiDung: String) {
        Toast.makeText(this, noiDung, Toast.LENGTH_SHORT).show()
    }
}
