package com.ute.foodgo.customer

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.imageview.ShapeableImageView
import com.ute.foodgo.R
import com.ute.foodgo.common.DonGhepHelper
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.model.DonHang
import com.ute.foodgo.data.repository.ChiTietDonHangRepository
import com.ute.foodgo.data.repository.DonHangRepository as DonHangSupabaseRepository
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.databinding.ActivityLichSuDonHangBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class LichSuDonHangActivity : AppCompatActivity() {

    private data class DonLichSuItem(
        val donHang: DonHang,
        val tenQuan: String,
        val tenMon: String,
        val soLuong: Int,
        val tongCong: Long,
        val thanhToanText: String
    )

    private lateinit var binding: ActivityLichSuDonHangBinding
    private var tabHienTai = 0 // 0: Tất cả, 1: Đang giao, 2: Hoàn tất
    private var tatCaDon: List<DonLichSuItem> = emptyList()
    private var containerDanhSach: LinearLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLichSuDonHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        containerDanhSach = binding.cardDon1.parent as? LinearLayout
        binding.cardDon1.visibility = View.GONE
        binding.cardDon2.visibility = View.GONE

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.tabTatCa.setOnClickListener {
            chonTab(0)
            hienThiDanhSachTheoTab()
        }

        binding.tabDangGiao.setOnClickListener {
            chonTab(1)
            hienThiDanhSachTheoTab()
        }

        binding.tabHoanTat.setOnClickListener {
            chonTab(2)
            hienThiDanhSachTheoTab()
        }

        binding.navTrangChu.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }

        binding.navThongBao.setOnClickListener {
            startActivity(Intent(this, ThongBaoActivity::class.java))
        }

        binding.navCaNhan.setOnClickListener {
            startActivity(Intent(this, CaNhanActivity::class.java))
        }

        chonTab(tabHienTai)
    }

    override fun onResume() {
        super.onResume()
        taiLichSuDonHang()
    }

    private fun taiLichSuDonHang() {
        lifecycleScope.launch {
            try {
                val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@LichSuDonHangActivity)
                val danhSachQuanMap = QuanAnRepository.getAll().associateBy { it.id }

                val donDb = if (taiKhoan != null && taiKhoan.id.isNotBlank()) {
                    DonHangSupabaseRepository.getByKhachHangId(taiKhoan.id).ifEmpty {
                        DonHangSupabaseRepository.getAll().filter {
                            it.tenKhach.equals(taiKhoan.hoTen, ignoreCase = true) ||
                                    it.tenKhach.contains("Nhớ", ignoreCase = true)
                        }
                    }
                } else {
                    DonHangSupabaseRepository.getAll().filter {
                        it.tenKhach.contains("Nhớ", ignoreCase = true)
                    }
                }

                tatCaDon = donDb
                    .sortedByDescending { it.taoLuc ?: it.id }
                    .map { don ->
                        val chiTiet = try {
                            ChiTietDonHangRepository.getByDonHangId(don.id)
                        } catch (_: Exception) {
                            emptyList()
                        }

                        val monDau = chiTiet.firstOrNull()
                        val tenMon = monDau?.tenMon?.takeIf { it.isNotBlank() }
                            ?: don.chiTietMonTomTat.substringAfter("x ", don.chiTietMonTomTat)
                                .ifBlank { "Cơm Tấm Sườn Nướng" }
                        val soLuong = monDau?.soLuong?.coerceAtLeast(1)
                            ?: don.chiTietMonTomTat.substringBefore("x").trim().toIntOrNull()
                                ?.coerceAtLeast(1)
                            ?: 1

                        val tongCong = ((don.tienMon + don.phiGiao - don.giamGia).coerceAtLeast(0)).toLong()
                        val thanhToanText = when (don.phuongThucThanhToan) {
                            "CHUYEN_KHOAN", "VI_DIEN_TU" -> "Ví / Chuyển khoản"
                            else -> "Tiền mặt (COD)"
                        }
                        val tenQuan = danhSachQuanMap[don.quanId]?.tenQuan ?: "Quán Ăn Ngon"

                        DonLichSuItem(
                            donHang = don,
                            tenQuan = tenQuan,
                            tenMon = tenMon,
                            soLuong = soLuong,
                            tongCong = tongCong,
                            thanhToanText = thanhToanText
                        )
                    }

                hienThiDanhSachTheoTab()
            } catch (_: Exception) {
                hienThiDanhSachTheoTab()
            }
        }
    }

    private fun hienThiDanhSachTheoTab() {
        val container = containerDanhSach ?: return

        val viTriBatDau = container.indexOfChild(binding.cardDon1)
        if (viTriBatDau >= 0) {
            val viTriKetThuc = container.indexOfChild(binding.cardDon2)
            val xoaTu = if (viTriKetThuc >= viTriBatDau) viTriKetThuc + 1 else viTriBatDau + 1
            if (xoaTu < container.childCount) {
                container.removeViews(xoaTu, container.childCount - xoaTu)
            }
        }

        val danhSachLoc = when (tabHienTai) {
            1 -> tatCaDon.filter {
                it.donHang.trangThai !in setOf("HOAN_THANH", "DA_HUY")
            }
            2 -> tatCaDon.filter {
                it.donHang.trangThai == "HOAN_THANH"
            }
            else -> tatCaDon
        }

        if (danhSachLoc.isEmpty()) {
            val tvTrong = TextView(this).apply {
                text = "Chưa có đơn hàng nào trong mục này."
                textSize = 13f
                setTextColor(ContextCompat.getColor(this@LichSuDonHangActivity, R.color.text_secondary))
                gravity = Gravity.CENTER
                setPadding(0, dp(28), 0, dp(28))
            }
            container.addView(tvTrong)
            return
        }

        danhSachLoc.forEach { item ->
            container.addView(taoCardDonHang(item))
        }
    }

    private fun taoCardDonHang(item: DonLichSuItem): LinearLayout {
        val don = item.donHang
        val laHoanTat = don.trangThai == "HOAN_THANH"
        val laDaHuy = don.trangThai == "DA_HUY"

        val trangThaiText = when (don.trangThai) {
            "CHO_XAC_NHAN" -> "Chờ quán xác nhận"
            "DANG_CHUAN_BI", "CHO_TAI_XE", "DA_NHAN_CHUYEN", "DANG_LAY_HANG", "DANG_GIAO" ->
                "Đang chuẩn bị / giao"
            "HOAN_THANH" -> "Đã giao thành công"
            "DA_HUY" -> "Đã hủy"
            else -> don.trangThai
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = ContextCompat.getDrawable(this@LichSuDonHangActivity, R.drawable.bg_card_16dp)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(12)
            }
        }

        val imgMon = ShapeableImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(72), dp(72))
            scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
            background = ContextCompat.getDrawable(this@LichSuDonHangActivity, R.drawable.bg_card_green_tint)
            setImageResource(chonAnhTheoMon(item.tenMon))
        }

        val noiDung = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginStart = dp(12)
            }
        }

        val nhomGhep = DonGhepHelper.tachMaNhomTuGhiChu(don.ghiChu)
        val nhanGhep = if (nhomGhep != null) " • Ghép đa quán ($nhomGhep)" else ""
        val tvTrangThai = TextView(this).apply {
            text = "#${don.id} • $trangThaiText$nhanGhep"
            textSize = 12f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(
                when {
                    laDaHuy -> Color.parseColor("#EF4444")
                    laHoanTat -> ContextCompat.getColor(this@LichSuDonHangActivity, R.color.text_secondary)
                    else -> ContextCompat.getColor(this@LichSuDonHangActivity, R.color.primary_green)
                }
            )
        }

        val tvQuan = TextView(this).apply {
            text = item.tenQuan
            textSize = 16f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@LichSuDonHangActivity, R.color.text_primary))
            setPadding(0, dp(4), 0, 0)
        }

        val ecoSuffix = if (don.khongLayNhua && don.diemEcoCong > 0) {
            " • +${don.diemEcoCong} điểm Xanh"
        } else {
            ""
        }

        val tvTomTat = TextView(this).apply {
            text = "${item.soLuong}x ${item.tenMon} • Tổng: ${formatTien(item.tongCong)}$ecoSuffix"
            textSize = 13f
            setTextColor(ContextCompat.getColor(this@LichSuDonHangActivity, R.color.text_secondary))
            setPadding(0, dp(4), 0, 0)
        }

        val tvHanhDong = TextView(this).apply {
            text = "Bấm để theo dõi đơn →"
            textSize = 12f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@LichSuDonHangActivity, R.color.primary_green))
            setPadding(0, dp(6), 0, 0)
        }

        noiDung.addView(tvTrangThai)
        noiDung.addView(tvQuan)
        noiDung.addView(tvTomTat)
        noiDung.addView(tvHanhDong)

        card.addView(imgMon)
        card.addView(noiDung)

        card.setOnClickListener {
            val intent = Intent(this, TheoDoiDonHangActivity::class.java).apply {
                putExtra("MA_DON", don.id)
                if (nhomGhep != null) putExtra("MA_NHOM_GHEP", nhomGhep)
                putExtra("TEN_QUAN", item.tenQuan)
                putExtra("TEN_MON", item.tenMon)
                putExtra("SO_LUONG", item.soLuong)
                putExtra("TONG_CONG", item.tongCong)
                putExtra("THANH_TOAN", item.thanhToanText)
                putExtra("DON_HANG_XANH", don.khongLayNhua)
                putExtra("DIEM_ECO", don.diemEcoCong)
            }
            startActivity(intent)
        }

        return card
    }

    private fun chonAnhTheoMon(tenMon: String): Int {
        return when {
            tenMon.contains("Phở", ignoreCase = true) -> R.drawable.img_pho_bo
            tenMon.contains("Trà", ignoreCase = true) -> R.drawable.img_tra_sua
            else -> R.drawable.img_com_tam
        }
    }

    private fun chonTab(index: Int) {
        tabHienTai = index
        val tabs = listOf(binding.tabTatCa, binding.tabDangGiao, binding.tabHoanTat)
        tabs.forEachIndexed { i, tv ->
            setTabStyle(tv, selected = i == index)
        }
    }

    private fun setTabStyle(tv: TextView, selected: Boolean) {
        if (selected) {
            tv.background = ContextCompat.getDrawable(this, R.drawable.bg_card_green_tint)
            tv.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
            tv.setTypeface(tv.typeface, Typeface.BOLD)
        } else {
            tv.background = ContextCompat.getDrawable(this, R.drawable.bg_card_16dp)
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            tv.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun formatTien(soTien: Long): String {
        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
        return "${formatter.format(soTien)}đ"
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}