package com.ute.foodgo.customer

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityXacNhanDatHangBinding
import java.text.NumberFormat
import java.util.Locale

class XacNhanDatHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityXacNhanDatHangBinding
    private var phuongThucThanhToan = "Tiền mặt (COD)"
    private var phuongThucGiao = "Giao tiết kiệm / Ghép đơn"
    private var phiGiaoHienTai = 8000L
    private var tamTinhHienTai = 45000L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityXacNhanDatHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val tenMon = intent.getStringExtra("TEN_MON") ?: "Cơm Tấm Sườn Nướng"
        val soLuong = intent.getIntExtra("SO_LUONG", 1).coerceAtLeast(1)
        tamTinhHienTai = intent.getLongExtra("TAM_TINH", 45000L)

        binding.tvMonDat.text = "${soLuong}x $tenMon"
        binding.tvTamTinhXacNhan.text = "Tạm tính: ${formatTien(tamTinhHienTai)}"

        capNhatPhuongThucGiao(isGiaoGhep = true)

        binding.cardGiaoGhepDon.setOnClickListener {
            capNhatPhuongThucGiao(isGiaoGhep = true)
        }

        binding.cardGiaoHoaToc.setOnClickListener {
            capNhatPhuongThucGiao(isGiaoGhep = false)
        }

        binding.optTienMat.setOnClickListener {
            phuongThucThanhToan = "Tiền mặt (COD)"
            capNhatTrangThaiThanhToan(chonTienMat = true)
        }

        binding.optViDienTu.setOnClickListener {
            phuongThucThanhToan = "Ví / Chuyển khoản"
            capNhatTrangThaiThanhToan(chonTienMat = false)
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnDatHangNgay.setOnClickListener {
            val tongCong = tamTinhHienTai + phiGiaoHienTai
            val nextIntent = Intent(this, TheoDoiDonHangActivity::class.java)
            nextIntent.putExtra("TEN_MON", tenMon)
            nextIntent.putExtra("SO_LUONG", soLuong)
            nextIntent.putExtra("PHI_GIAO", phiGiaoHienTai)
            nextIntent.putExtra("PHUONG_THUC_GIAO", phuongThucGiao)
            nextIntent.putExtra("TONG_CONG", tongCong)
            nextIntent.putExtra("THANH_TOAN", phuongThucThanhToan)
            startActivity(nextIntent)
        }
    }

    private fun capNhatPhuongThucGiao(isGiaoGhep: Boolean) {
        if (isGiaoGhep) {
            phuongThucGiao = "Giao tiết kiệm / Ghép đơn"
            phiGiaoHienTai = 8000L
            binding.tvDuKienGiao.text = "Ngô Thị Nhớ • Giao ghép dự kiến ~25-30 phút"

            binding.cardGiaoGhepDon.background = ContextCompat.getDrawable(this, R.drawable.bg_card_green_tint)
            binding.tvTieuDeGiaoGhep.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
            binding.tvTieuDeGiaoGhep.setTypeface(binding.tvTieuDeGiaoGhep.typeface, Typeface.BOLD)
            binding.tvGiaGiaoGhep.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
            binding.tvGiaGiaoGhep.setTypeface(binding.tvGiaGiaoGhep.typeface, Typeface.BOLD)

            binding.cardGiaoHoaToc.background = ContextCompat.getDrawable(this, R.drawable.bg_card_16dp)
            binding.tvTieuDeGiaoHoaToc.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.tvTieuDeGiaoHoaToc.setTypeface(null, Typeface.NORMAL)
            binding.tvGiaGiaoHoaToc.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.tvGiaGiaoHoaToc.setTypeface(null, Typeface.NORMAL)
        } else {
            phuongThucGiao = "Giao hỏa tốc"
            phiGiaoHienTai = 20000L
            binding.tvDuKienGiao.text = "Ngô Thị Nhớ • Giao hỏa tốc dự kiến ~15 phút"

            binding.cardGiaoHoaToc.background = ContextCompat.getDrawable(this, R.drawable.bg_card_green_tint)
            binding.tvTieuDeGiaoHoaToc.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
            binding.tvTieuDeGiaoHoaToc.setTypeface(binding.tvTieuDeGiaoHoaToc.typeface, Typeface.BOLD)
            binding.tvGiaGiaoHoaToc.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
            binding.tvGiaGiaoHoaToc.setTypeface(binding.tvGiaGiaoHoaToc.typeface, Typeface.BOLD)

            binding.cardGiaoGhepDon.background = ContextCompat.getDrawable(this, R.drawable.bg_card_16dp)
            binding.tvTieuDeGiaoGhep.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.tvTieuDeGiaoGhep.setTypeface(null, Typeface.NORMAL)
            binding.tvGiaGiaoGhep.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.tvGiaGiaoGhep.setTypeface(null, Typeface.NORMAL)
        }

        val tongCong = tamTinhHienTai + phiGiaoHienTai
        binding.tvPhiGiaoXacNhan.text = "Phí giao hàng ($phuongThucGiao): ${formatTien(phiGiaoHienTai)}"
        binding.tvTongTienXacNhan.text = "Tổng thanh toán: ${formatTien(tongCong)}"
        binding.btnDatHangNgay.text = "Đặt hàng ngay • ${formatTien(tongCong)}"
    }

    private fun capNhatTrangThaiThanhToan(chonTienMat: Boolean) {
        if (chonTienMat) {
            binding.optTienMat.background = ContextCompat.getDrawable(this, R.drawable.bg_card_green_tint)
            binding.optTienMat.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
            binding.optTienMat.setTypeface(binding.optTienMat.typeface, Typeface.BOLD)

            binding.optViDienTu.background = ContextCompat.getDrawable(this, R.drawable.bg_card_16dp)
            binding.optViDienTu.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.optViDienTu.setTypeface(null, Typeface.NORMAL)
        } else {
            binding.optViDienTu.background = ContextCompat.getDrawable(this, R.drawable.bg_card_green_tint)
            binding.optViDienTu.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
            binding.optViDienTu.setTypeface(binding.optViDienTu.typeface, Typeface.BOLD)

            binding.optTienMat.background = ContextCompat.getDrawable(this, R.drawable.bg_card_16dp)
            binding.optTienMat.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.optTienMat.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun formatTien(soTien: Long): String {
        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
        return "${formatter.format(soTien)}đ"
    }
}