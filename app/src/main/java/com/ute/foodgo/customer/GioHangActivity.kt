package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityGioHangBinding
import java.text.NumberFormat
import java.util.Locale

class GioHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGioHangBinding
    private val phiGiaoHang = 15000L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGioHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val tenMon = intent.getStringExtra("TEN_MON") ?: "Cơm Tấm Sườn Nướng"
        val soLuong = intent.getIntExtra("SO_LUONG", 1).coerceAtLeast(1)
        val donGia = intent.getLongExtra("DON_GIA", 45000L)
        val ghiChu = intent.getStringExtra("GHI_CHU").orEmpty()

        val tamTinh = donGia * soLuong
        val tongCong = tamTinh + phiGiaoHang

        binding.imgMonGio.setImageResource(chonAnhTheoMon(tenMon))
        binding.tvTenMonGio.text = tenMon
        binding.tvSoLuongDonGia.text = "Số lượng: $soLuong x ${formatTien(donGia)}"
        binding.tvGhiChuGio.text = if (ghiChu.isBlank()) "Ghi chú: Không có" else "Ghi chú: $ghiChu"
        binding.tvThanhTienMon.text = formatTien(tamTinh)

        binding.tvTamTinh.text = "Tạm tính món: ${formatTien(tamTinh)}"
        binding.tvPhiGiao.text = "Phí giao hàng: ${formatTien(phiGiaoHang)}"
        binding.tvTongThanhToan.text = "Tổng cộng: ${formatTien(tongCong)}"

        capNhatHienThiDonXanh(false)

        binding.cbKhongLayDungCuNhua.setOnCheckedChangeListener { _, isChecked ->
            capNhatHienThiDonXanh(isChecked)
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnThemMon.setOnClickListener {
            startActivity(Intent(this, ChiTietQuanActivity::class.java))
        }

        binding.btnTiepTucDatHang.setOnClickListener {
            val laDonHangXanh = binding.cbKhongLayDungCuNhua.isChecked
            val diemEco = if (laDonHangXanh) 10 else 0
            val ghiChuTongHop = when {
                laDonHangXanh && ghiChu.isNotBlank() -> "$ghiChu | Không lấy dụng cụ nhựa"
                laDonHangXanh -> "Không lấy dụng cụ nhựa"
                else -> ghiChu
            }

            val nextIntent = Intent(this, XacNhanDatHangActivity::class.java).apply {
                putExtra("TEN_MON", tenMon)
                putExtra("SO_LUONG", soLuong)
                putExtra("GHI_CHU", ghiChuTongHop)
                putExtra("DON_HANG_XANH", laDonHangXanh)
                putExtra("KHONG_LAY_DUNG_CU_NHUA", laDonHangXanh)
                putExtra("DIEM_ECO", diemEco)
                putExtra("TAM_TINH", tamTinh)
                putExtra("PHI_GIAO", phiGiaoHang)
                putExtra("TONG_CONG", tongCong)
            }
            startActivity(nextIntent)
        }
    }

    private fun chonAnhTheoMon(tenMon: String): Int {
        return when {
            tenMon.contains("Phở", ignoreCase = true) -> R.drawable.img_pho_bo
            tenMon.contains("Trà", ignoreCase = true) -> R.drawable.img_tra_sua
            else -> R.drawable.img_com_tam
        }
    }

    private fun capNhatHienThiDonXanh(khongLayDungCuNhua: Boolean) {
        if (khongLayDungCuNhua) {
            binding.tvTrangThaiDonXanh.text = "Đã chọn không lấy dụng cụ nhựa — Đủ điều kiện Đơn hàng Xanh"
            binding.tvTrangThaiDonXanh.setTextColor(ContextCompat.getColor(this, R.color.primary_green))

            binding.tvDonHangXanh.text = "🌱 Đơn hàng Xanh: +10 điểm Eco sau khi giao xong"
            binding.tvDonHangXanh.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
        } else {
            binding.tvTrangThaiDonXanh.text = "Có lấy dụng cụ nhựa — Chưa kích hoạt Đơn hàng Xanh"
            binding.tvTrangThaiDonXanh.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))

            binding.tvDonHangXanh.text = "Đơn hàng thường (không nhận +10 điểm Eco)"
            binding.tvDonHangXanh.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }
    }

    private fun formatTien(soTien: Long): String {
        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
        return "${formatter.format(soTien)}đ"
    }
}