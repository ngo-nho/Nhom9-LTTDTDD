package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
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

        binding.tvTenMonGio.text = tenMon
        binding.tvSoLuongDonGia.text = "Số lượng: $soLuong x ${formatTien(donGia)}"
        binding.tvGhiChuGio.text = if (ghiChu.isBlank()) "Ghi chú: Không có" else "Ghi chú: $ghiChu"
        binding.tvThanhTienMon.text = formatTien(tamTinh)

        binding.tvTamTinh.text = "Tạm tính món: ${formatTien(tamTinh)}"
        binding.tvPhiGiao.text = "Phí giao hàng: ${formatTien(phiGiaoHang)}"
        binding.tvTongThanhToan.text = "Tổng cộng: ${formatTien(tongCong)}"

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnThemMon.setOnClickListener {
            startActivity(Intent(this, ChiTietQuanActivity::class.java))
        }

        binding.btnTiepTucDatHang.setOnClickListener {
            val nextIntent = Intent(this, XacNhanDatHangActivity::class.java)
            nextIntent.putExtra("TEN_MON", tenMon)
            nextIntent.putExtra("SO_LUONG", soLuong)
            nextIntent.putExtra("TAM_TINH", tamTinh)
            nextIntent.putExtra("PHI_GIAO", phiGiaoHang)
            nextIntent.putExtra("TONG_CONG", tongCong)
            startActivity(nextIntent)
        }
    }

    private fun formatTien(soTien: Long): String {
        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
        return "${formatter.format(soTien)}đ"
    }
}