package com.ute.foodgo.customer

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.common.DonGhepHelper
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.model.DonHang
import com.ute.foodgo.data.model.QuanAn
import com.ute.foodgo.data.repository.DonHangRepository as DonHangSupabaseRepository
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.databinding.ActivityTheoDoiDonHangBinding
import kotlinx.coroutines.launch

class TheoDoiDonHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTheoDoiDonHangBinding
    private var maDonChinh: String = ""
    private var maNhomGhep: String? = null
    private var cacDonHienTai: List<DonHang> = emptyList()
    private var quanTheoId: Map<String, QuanAn> = emptyMap()

    private val henGio = Handler(Looper.getMainLooper())
    private var dangHienThi = false
    private val nhipPolling = object : Runnable {
        override fun run() {
            if (dangHienThi) {
                taiTrangThaiTuSupabase(imLang = true)
                henGio.postDelayed(this, 4_000L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTheoDoiDonHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        maDonChinh = intent.getStringExtra("MA_DON").orEmpty().removePrefix("#")
        maNhomGhep = intent.getStringExtra("MA_NHOM_GHEP")?.takeIf { it.isNotBlank() }

        binding.btnBack.setOnClickListener { finish() }

        binding.btnCapNhatTrangThai.setOnClickListener {
            taiTrangThaiTuSupabase(imLang = false)
        }

        binding.btnHuyDon.setOnClickListener {
            val donChoXacNhan = cacDonHienTai.firstOrNull { it.trangThai == "CHO_XAC_NHAN" }
            if (donChoXacNhan == null) {
                Toast.makeText(this, "Đơn đã được quán xác nhận, không thể hủy.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val tenQuan = quanTheoId[donChoXacNhan.quanId]?.tenQuan ?: "Quán FoodGo"
            val tongCong = cacDonHienTai
                .filter { it.trangThai == "CHO_XAC_NHAN" }
                .sumOf { (it.tienMon + it.phiGiao - it.giamGia).coerceAtLeast(0).toLong() }

            startActivity(Intent(this, HuyDonHangActivity::class.java).apply {
                putExtra("MA_DON", donChoXacNhan.id)
                if (!maNhomGhep.isNullOrBlank()) putExtra("MA_NHOM_GHEP", maNhomGhep)
                putExtra("TEN_QUAN", if (cacDonHienTai.size > 1) "Đơn ghép ${cacDonHienTai.size} quán" else tenQuan)
                putExtra("TEN_MON", donChoXacNhan.chiTietMonTomTat.ifBlank { "Đơn hàng FoodGo" })
                putExtra("SO_LUONG", 1)
                putExtra("TONG_CONG", tongCong)
            })
        }

        binding.btnXemLichSu.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        dangHienThi = true
        taiTrangThaiTuSupabase(imLang = true)
        henGio.removeCallbacks(nhipPolling)
        henGio.postDelayed(nhipPolling, 4_000L)
    }

    override fun onStop() {
        dangHienThi = false
        henGio.removeCallbacks(nhipPolling)
        super.onStop()
    }

    private fun taiTrangThaiTuSupabase(imLang: Boolean) {
        lifecycleScope.launch {
            runCatching {
                val mapQuan = QuanAnRepository.getAll().associateBy { it.id }
                val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@TheoDoiDonHangActivity)
                val dsDonKhach = if (taiKhoan != null && taiKhoan.id.isNotBlank()) {
                    DonHangSupabaseRepository.getByKhachHangId(taiKhoan.id)
                } else {
                    DonHangSupabaseRepository.getAll()
                }

                val donGoc = if (maDonChinh.isNotBlank()) {
                    dsDonKhach.firstOrNull { it.id == maDonChinh }
                        ?: DonHangSupabaseRepository.getById(maDonChinh)
                } else {
                    dsDonKhach.maxByOrNull { it.taoLuc ?: it.id }
                }

                val nhom = maNhomGhep ?: DonGhepHelper.tachMaNhomTuGhiChu(donGoc?.ghiChu)
                maNhomGhep = nhom

                val danhSachTheoDoi = when {
                    !nhom.isNullOrBlank() -> dsDonKhach
                        .filter { DonGhepHelper.tachMaNhomTuGhiChu(it.ghiChu) == nhom }
                        .sortedBy { it.thuTuGiao }
                        .ifEmpty { listOfNotNull(donGoc) }
                    donGoc != null -> listOf(donGoc)
                    else -> emptyList()
                }
                Triple(danhSachTheoDoi, mapQuan, nhom)
            }.onSuccess { (ds, mapQuan, nhom) ->
                quanTheoId = mapQuan
                cacDonHienTai = ds
                maNhomGhep = nhom
                veTrangThaiRealtime()
                if (!imLang) {
                    Toast.makeText(this@TheoDoiDonHangActivity, "Đã đồng bộ trạng thái mới nhất!", Toast.LENGTH_SHORT).show()
                }
            }.onFailure {
                if (!imLang) {
                    Toast.makeText(this@TheoDoiDonHangActivity, "Không thể làm mới trạng thái.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun veTrangThaiRealtime() {
        if (cacDonHienTai.isEmpty()) {
            binding.tvTrangThaiDon.text = "Không tìm thấy đơn hàng"
            binding.tvMoTaTrangThai.text = "Vui lòng kiểm tra trong Lịch sử đơn hàng."
            binding.btnHuyDon.visibility = View.GONE
            return
        }

        val laGhepDaQuan = cacDonHienTai.size > 1
        val tenCacQuan = cacDonHienTai.map { quanTheoId[it.quanId]?.tenQuan ?: "Quán FoodGo" }.distinct()
        val donHoatDong = cacDonHienTai.filter { it.trangThai != "DA_HUY" }

        binding.tvMaDon.text = if (laGhepDaQuan) {
            "Đơn ghép đa quán (${maNhomGhep ?: cacDonHienTai.first().id}) • ${tenCacQuan.joinToString(" + ")}"
        } else {
            "Mã đơn: #${cacDonHienTai.first().id} • ${tenCacQuan.first()}"
        }

        val (tieuDe, moTa) = tongHopTrangThai(donHoatDong, cacDonHienTai)
        binding.tvTrangThaiDon.text = tieuDe
        binding.tvMoTaTrangThai.text = moTa

        // Hien thi tien do tung quan neu la don ghep da quan
        binding.containerTrangThaiCacQuan.removeAllViews()
        binding.containerTrangThaiCacQuan.visibility = if (laGhepDaQuan) View.VISIBLE else View.GONE
        if (laGhepDaQuan) {
            cacDonHienTai.forEachIndexed { idx, don ->
                val tenQuan = quanTheoId[don.quanId]?.tenQuan ?: "Quán ${idx + 1}"
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = ContextCompat.getDrawable(this@TheoDoiDonHangActivity, R.drawable.bg_card_16dp)
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(8) }
                }
                val (nhanTrangThai, mauTrangThai) = moTaNganTrangThai(don)
                card.addView(TextView(this).apply {
                    text = "Quán ${idx + 1}: $tenQuan (#${don.id})"
                    textSize = 13f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(this@TheoDoiDonHangActivity, R.color.text_primary))
                })
                card.addView(TextView(this).apply {
                    text = nhanTrangThai
                    textSize = 12f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(mauTrangThai)
                    setPadding(0, dp(3), 0, 0)
                })
                binding.containerTrangThaiCacQuan.addView(card)
            }
        }

        // Chi cho huy khi con don CHO_XAC_NHAN
        val coTheHuy = cacDonHienTai.any { it.trangThai == "CHO_XAC_NHAN" }
        binding.btnHuyDon.visibility = if (coTheHuy) View.VISIBLE else View.GONE

        // Tom tat mon + thanh toan + dia chi
        binding.tvChiTietMonDon.text = cacDonHienTai.joinToString("\n\n") { don ->
            val tenQuan = quanTheoId[don.quanId]?.tenQuan ?: "Quán FoodGo"
            val huyTag = if (don.trangThai == "DA_HUY") " [Đã hủy]" else ""
            "$tenQuan (#${don.id})$huyTag:\n${don.chiTietMonTomTat.ifBlank { "Món đã đặt" }}"
        }

        val donTinhTien = donHoatDong.ifEmpty { cacDonHienTai }
        val tongCong = donTinhTien.sumOf { (it.tienMon + it.phiGiao - it.giamGia).coerceAtLeast(0).toLong() }
        val thanhToan = when (cacDonHienTai.first().phuongThucThanhToan) {
            "CHUYEN_KHOAN", "VI_DIEN_TU" -> "Ví / Chuyển khoản (Đã thanh toán)"
            else -> "Tiền mặt (COD)"
        }
        binding.tvThanhToanDon.text = "Tổng: ${DonGhepHelper.dinhDangTien(tongCong)} • $thanhToan"
        binding.tvDiaChiGiaoTheoDoi.text = "Giao tới: ${cacDonHienTai.first().diaChiGiao}"
    }

    private fun tongHopTrangThai(donHoatDong: List<DonHang>, tatCa: List<DonHang>): Pair<String, String> {
        if (donHoatDong.isEmpty()) {
            val lyDo = tatCa.firstOrNull { it.lyDoHuy.isNotBlank() }?.lyDoHuy ?: "Đơn đã bị hủy"
            return "Đơn hàng đã hủy" to "Lý do: $lyDo"
        }
        if (donHoatDong.all { it.trangThai == "HOAN_THANH" }) {
            val tongEco = donHoatDong.sumOf { it.diemEcoCong }
            val chuEco = if (tongEco > 0) " • Bạn nhận được +$tongEco điểm Đơn hàng Xanh!" else ""
            return "Đã giao thành công ✓" to "Cảm ơn bạn đã đặt món trên FoodGo$chuEco"
        }
        if (donHoatDong.any { it.trangThai == "DANG_GIAO" }) {
            return "Tài xế đang giao hàng tới bạn" to "Tài xế đã lấy đủ món và đang trên đường tới địa chỉ của bạn."
        }
        if (donHoatDong.any { it.trangThai == "DANG_LAY_HANG" }) {
            val daLay = donHoatDong.count { it.daLayHang }
            return "Tài xế đang lấy món tại quán" to if (donHoatDong.size > 1) {
                "Đã lấy $daLay/${donHoatDong.size} quán · Tài xế sẽ giao ngay sau khi lấy đủ món."
            } else {
                "Tài xế đã đến quán và đang kiểm tra món ăn."
            }
        }
        if (donHoatDong.any { it.trangThai == "DA_NHAN_CHUYEN" }) {
            return "Tài xế đã nhận chuyến" to if (donHoatDong.size > 1) {
                "1 tài xế đang đi lấy món lần lượt ở cả ${donHoatDong.size} quán cho bạn."
            } else {
                "Tài xế đang di chuyển đến quán lấy món."
            }
        }
        if (donHoatDong.all { it.trangThai == "CHO_TAI_XE" }) {
            return "Món đã sẵn sàng · Đang tìm tài xế" to if (donHoatDong.size > 1) {
                "Cả ${donHoatDong.size} quán đã làm xong! Hệ thống đang kết nối 1 tài xế nhận đơn ghép."
            } else {
                "Quán đã chuẩn bị xong món, đang chờ tài xế nhận chuyến."
            }
        }
        if (donHoatDong.any { it.trangThai == "DANG_CHUAN_BI" || it.trangThai == "CHO_TAI_XE" }) {
            val sanSang = donHoatDong.count { it.trangThai == "CHO_TAI_XE" }
            return "Quán đang chuẩn bị món" to if (donHoatDong.size > 1) {
                "$sanSang/${donHoatDong.size} quán đã sẵn sàng · Quán còn lại đang chuẩn bị."
            } else {
                "Quán đã xác nhận và đang làm món cho bạn."
            }
        }
        return "Đang chờ quán xác nhận" to if (donHoatDong.size > 1) {
            "Đơn ghép đã gửi đồng thời tới ${donHoatDong.size} quán."
        } else {
            "Đơn đã gửi tới quán, vui lòng chờ quán xác nhận."
        }
    }

    private fun moTaNganTrangThai(don: DonHang): Pair<String, Int> {
        val xanh = ContextCompat.getColor(this, R.color.primary_green)
        val cam = Color.parseColor("#D97706")
        val xanhDuong = Color.parseColor("#2563EB")
        val doMau = Color.parseColor("#DC2626")
        return when (don.trangThai) {
            "CHO_XAC_NHAN" -> "⏳ Chờ quán xác nhận" to cam
            "DANG_CHUAN_BI" -> "🍳 Quán đang chuẩn bị món" to xanhDuong
            "CHO_TAI_XE" -> "✅ Đã sẵn sàng · Chờ tài xế" to xanh
            "DA_NHAN_CHUYEN" -> "🛵 Tài xế đang đến lấy món" to xanhDuong
            "DANG_LAY_HANG" -> if (don.daLayHang) "📦 Tài xế đã lấy xong món tại quán này" to xanh
                else "📦 Tài xế đang tới lấy món tại quán này" to cam
            "DANG_GIAO" -> "🚀 Đang giao tới bạn" to xanh
            "HOAN_THANH" -> "✓ Đã giao thành công" to xanh
            "DA_HUY" -> "✕ Đã hủy (${don.lyDoHuy.ifBlank { "Quán từ chối" }})" to doMau
            else -> don.trangThai to xanhDuong
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
