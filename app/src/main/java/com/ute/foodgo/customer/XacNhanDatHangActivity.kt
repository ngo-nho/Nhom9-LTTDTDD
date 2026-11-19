package com.ute.foodgo.customer

import android.content.Intent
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityXacNhanDatHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val tenMon = intent.getStringExtra("TEN_MON") ?: "Cơm Tấm Sườn Nướng"
        val soLuong = intent.getIntExtra("SO_LUONG", 1).coerceAtLeast(1)
        val tamTinh = intent.getLongExtra("TAM_TINH", 45000L)
        val phiGiao = intent.getLongExtra("PHI_GIAO", 15000L)
        val tongCong = intent.getLongExtra("TONG_CONG", tamTinh + phiGiao)

        binding.tvMonDat.text = "${soLuong}x $tenMon"
        binding.tvTamTinhXacNhan.text = "Tạm tính: ${formatTien(tamTinh)}"
        binding.tvPhiGiaoXacNhan.text = "Phí giao hàng: ${formatTien(phiGiao)}"
        binding.tvTongTienXacNhan.text = "Tổng thanh toán: ${formatTien(tongCong)}"
        binding.btnDatHangNgay.text = "Đặt hàng ngay • ${formatTien(tongCong)}"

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
            val nextIntent = Intent(this, TheoDoiDonHangActivity::class.java)
            nextIntent.putExtra("TEN_MON", tenMon)
            nextIntent.putExtra("SO_LUONG", soLuong)
            nextIntent.putExtra("TONG_CONG", tongCong)
            nextIntent.putExtra("THANH_TOAN", phuongThucThanhToan)
            startActivity(nextIntent)
        }
    }

    private fun capNhatTrangThaiThanhToan(chonTienMat: Boolean) {
        if (chonTienMat) {
            binding.optTienMat.background = ContextCompat.getDrawable(this, R.drawable.bg_card_green_tint)
            binding.optTienMat.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
            binding.optTienMat.setTypeface(binding.optTienMat.typeface, android.graphics.Typeface.BOLD)

            binding.optViDienTu.background = ContextCompat.getDrawable(this, R.drawable.bg_card_16dp)
            binding.optViDienTu.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.optViDienTu.setTypeface(null, android.graphics.Typeface.NORMAL)
        } else {
            binding.optViDienTu.background = ContextCompat.getDrawable(this, R.drawable.bg_card_green_tint)
            binding.optViDienTu.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
            binding.optViDienTu.setTypeface(binding.optViDienTu.typeface, android.graphics.Typeface.BOLD)

            binding.optTienMat.background = ContextCompat.getDrawable(this, R.drawable.bg_card_16dp)
            binding.optTienMat.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.optTienMat.setTypeface(null, android.graphics.Typeface.NORMAL)
        }
    }

    private fun formatTien(soTien: Long): String {
        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
        return "${formatter.format(soTien)}đ"
    }
}