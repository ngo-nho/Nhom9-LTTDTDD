package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityTheoDoiDonHangBinding
import java.text.NumberFormat
import java.util.Locale

class TheoDoiDonHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTheoDoiDonHangBinding
    private var buocTrangThai = 0

    private val danhSachTrangThai = listOf(
        Triple("Quán đang chuẩn bị món", "Dự kiến giao tới trong khoảng 20 phút", "Cập nhật trạng thái tiếp theo →"),
        Triple("Tài xế đang giao hàng", "Tài xế đã lấy món và đang trên đường tới bạn", "Xác nhận đã nhận món →"),
        Triple("Đã giao thành công", "Cảm ơn bạn đã đặt món • +10 điểm Đơn hàng Xanh", "Đã hoàn tất đơn hàng ✓")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTheoDoiDonHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val tenMon = intent.getStringExtra("TEN_MON") ?: "Cơm Tấm Sườn Nướng"
        val soLuong = intent.getIntExtra("SO_LUONG", 1).coerceAtLeast(1)
        val tongCong = intent.getLongExtra("TONG_CONG", 60000L)
        val thanhToan = intent.getStringExtra("THANH_TOAN") ?: "Tiền mặt (COD)"

        binding.tvChiTietMonDon.text = "${soLuong}x $tenMon"
        binding.tvThanhToanDon.text = "Tổng: ${formatTien(tongCong)} • $thanhToan"
        hienThiTrangThai()

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnCapNhatTrangThai.setOnClickListener {
            if (buocTrangThai < danhSachTrangThai.lastIndex) {
                buocTrangThai++
                hienThiTrangThai()
            }
        }
        binding.btnHuyDon.setOnClickListener {
            startActivity(Intent(this, HuyDonHangActivity::class.java))
        }
        binding.btnXemLichSu.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }
    }

    private fun hienThiTrangThai() {
        val (tieuDe, moTa, nutText) = danhSachTrangThai[buocTrangThai]
        binding.tvTrangThaiDon.text = tieuDe
        binding.tvMoTaTrangThai.text = moTa
        binding.btnCapNhatTrangThai.text = nutText
    }

    private fun formatTien(soTien: Long): String {
        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
        return "${formatter.format(soTien)}đ"
    }
}