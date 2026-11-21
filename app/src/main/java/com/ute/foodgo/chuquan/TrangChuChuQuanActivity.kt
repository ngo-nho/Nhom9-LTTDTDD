
package com.ute.foodgo.chuquan

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTrangChuChuQuanBinding
import java.text.NumberFormat
import java.util.Locale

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

        dangMoCua = preferences.getBoolean("dangMoCua", true)

        hienThiThongTinQuan()
        hienThiTrangThaiQuan()
        xuLyDieuHuong()
        hienThiTongDoanhThu()
    }

    override fun onResume() {
        super.onResume()

        if (::binding.isInitialized) {
            dangMoCua = preferences.getBoolean("dangMoCua", true)
            hienThiThongTinQuan()
            hienThiTrangThaiQuan()
            hienThiTongDoanhThu()
        }
    }

    // HIỂN THỊ THÔNG TIN QUÁN
    private fun hienThiThongTinQuan() {
        binding.tvTenQuan.text =
            preferences.getString("tenQuan", "Quán Ăn Ngon")

        binding.tvDiaChiQuan.text =
            "●  Địa chỉ: ${preferences.getString("diaChi", "123 Nguyễn Văn Linh")}"

        val gioMo = preferences.getString("gioMo", "07:00")
        val gioDong = preferences.getString("gioDong", "22:00")

        binding.tvGioHoatDong.text =
            "●  Giờ hoạt động: $gioMo – $gioDong"
    }

    // HIỂN THỊ GIAO DIỆN THEO TRẠNG THÁI QUÁN
    private fun hienThiTrangThaiQuan() {
        binding.swTrangThai.setOnCheckedChangeListener(null)
        binding.swTrangThai.isChecked = dangMoCua

        binding.tvTrangThaiQuan.text =
            if (dangMoCua) "Đang mở cửa" else "Đang đóng cửa"

        binding.tvMoTaTrangThai.text =
            if (dangMoCua) {
                "Khách có thể đặt món khi quán đang mở cửa"
            } else {
                "Khách không thể đặt món khi quán đang đóng cửa"
            }

        binding.tvTrangThaiKetNoi.text =
            if (dangMoCua) "● Trực tuyến" else "● Đang offline"

        binding.tvTrangThaiKetNoi.setTextColor(
            getColor(
                if (dangMoCua) R.color.green_foodgo
                else R.color.red_foodgo
            )
        )

        binding.swTrangThai.thumbTintList =
            ColorStateList.valueOf(getColor(android.R.color.white))

        binding.swTrangThai.trackTintList =
            ColorStateList.valueOf(
                getColor(
                    if (dangMoCua) R.color.green_foodgo
                    else R.color.gray_foodgo
                )
            )

        binding.cardDonHang1.visibility =
            if (dangMoCua) View.VISIBLE else View.GONE

        binding.cardDonHang2.visibility =
            if (dangMoCua) View.VISIBLE else View.GONE

        binding.tvXemTatCa.text =
            if (dangMoCua) "Xem tất cả" else "Chưa có đơn"

        binding.tvXemTatCa.isEnabled = dangMoCua

        xuLyTrangThaiQuan()
    }

    // HIỂN THỊ TỔNG DOANH THU
    private fun hienThiTongDoanhThu() {
        val tongTien = DonHangRepository.layDanhSach(this)
            .filter { it.trangThai == DonHang.HOAN_THANH }
            .sumOf { it.tongTien }

        val dinhDang = NumberFormat.getNumberInstance(
            Locale("vi", "VN")
        )

        binding.tvDoanhThu.text = dinhDang.format(tongTien) + "đ"
    }

    // XỬ LÝ ĐÓNG / MỞ QUÁN
    private fun xuLyTrangThaiQuan() {
        binding.swTrangThai.setOnCheckedChangeListener { _, isChecked ->

            if (dangMoCua == isChecked) {
                return@setOnCheckedChangeListener
            }

            dangMoCua = isChecked

            preferences.edit()
                .putBoolean("dangMoCua", dangMoCua)
                .apply()

            hienThiTrangThaiQuan()

            thongBao(
                if (dangMoCua) "Quán đã mở cửa"
                else "Quán đã đóng cửa"
            )
        }
    }

    // XỬ LÝ ĐIỀU HƯỚNG
    private fun xuLyDieuHuong() {

        binding.navDonHang.setOnClickListener {
            moManHinhDonHang()
        }

        binding.tvXemTatCa.setOnClickListener {
            if (dangMoCua) {
                moManHinhDonHang()
            }
        }

        binding.navTongQuan.setOnClickListener {
            thongBao("Bạn đang ở trang Tổng quan")
        }

        binding.navMonAn.setOnClickListener {
            startActivity(
                Intent(this, DanhSachMonAnActivity::class.java)
            )
        }

        binding.navTaiKhoan.setOnClickListener {
            startActivity(
                Intent(this, TaiKhoanChuQuanActivity::class.java)
            )
            finish()
        }

        binding.imgThongBao.setOnClickListener {
            thongBao("Thông báo của quán")
        }

        binding.btnChinhSua.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    ChinhSuaThongTinQuanActivity::class.java
                )
            )
        }

        binding.cardDoanhThu.setOnClickListener {
            startActivity(
                Intent(this, DoanhThuActivity::class.java)
            )
        }

        // NHẬN ĐƠN HÀNG 1
        binding.btnNhanDon1.setOnClickListener {
            nhanDonHang(0)
        }

        // NHẬN ĐƠN HÀNG 2
        binding.btnNhanDon2.setOnClickListener {
            nhanDonHang(1)
        }
    }

    // NHẬN ĐƠN - CẬP NHẬT REPOSITORY
    private fun nhanDonHang(viTri: Int) {

        val danhSachChoXacNhan = DonHangRepository.layDanhSach(this)
            .filter { it.trangThai == DonHang.CHO_XAC_NHAN }

        if (viTri !in danhSachChoXacNhan.indices) {
            thongBao("Đơn hàng không còn chờ xác nhận")
            return
        }

        val donHang = danhSachChoXacNhan[viTri]

        val capNhatThanhCong = DonHangRepository.capNhatTrangThai(
            this,
            donHang.maDon,
            DonHang.DANG_CHUAN_BI
        )

        if (capNhatThanhCong) {
            hienThiTongDoanhThu()

            thongBao("Đã nhận đơn ${donHang.maDon}")

            // Mở màn hình quản lý đơn hàng ở tab đang chuẩn bị
            val intent = Intent(
                this,
                QuanLyDonHangActivity::class.java
            )

            intent.putExtra(
                "TAB_DON_HANG",
                DonHang.DANG_CHUAN_BI
            )

            startActivity(intent)
        } else {
            thongBao("Nhận đơn thất bại")
        }
    }

    // MỞ MÀN HÌNH ĐƠN HÀNG
    private fun moManHinhDonHang() {
        val intent = Intent(
            this,
            QuanLyDonHangActivity::class.java
        )

        intent.putExtra(
            "TAB_DON_HANG",
            DonHang.CHO_XAC_NHAN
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
