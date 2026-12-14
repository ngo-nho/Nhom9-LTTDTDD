package com.ute.foodgo.customer

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.common.DonGhepHelper
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.common.ThongBaoRealtimeHelper
import com.ute.foodgo.data.repository.DonHangRepository as DonHangSupabaseRepository
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.databinding.ActivityHuyDonHangBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class HuyDonHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHuyDonHangBinding
    private var lyDoChon = "Đổi ý / Đặt nhầm món"
    private var dangHuy = false
    private var maDonHienTai = ""
    private var maNhomGhep: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHuyDonHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        maDonHienTai = intent.getStringExtra("MA_DON").orEmpty()
        maNhomGhep = intent.getStringExtra("MA_NHOM_GHEP")?.takeIf { it.isNotBlank() }
        val tenQuanIntent = intent.getStringExtra("TEN_QUAN").orEmpty()
        val tenMonIntent = intent.getStringExtra("TEN_MON").orEmpty()
        val soLuongIntent = intent.getIntExtra("SO_LUONG", 0)
        val tongCongIntent = intent.getLongExtra("TONG_CONG", 0L)

        if (maDonHienTai.isNotBlank() || tenMonIntent.isNotBlank() || tongCongIntent > 0L) {
            capNhatCardDonHang(
                maDon = maDonHienTai.ifBlank { "FG33301" },
                tenQuan = tenQuanIntent.ifBlank { "Quán Ăn Ngon" },
                tenMon = tenMonIntent.ifBlank { "Cơm Tấm Sườn Nướng" },
                soLuong = soLuongIntent.coerceAtLeast(1),
                tongCong = tongCongIntent.coerceAtLeast(0L)
            )
        } else {
            taiDonHoatDongMoiNhat()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        val reasons = listOf(binding.lyDo1, binding.lyDo2, binding.lyDo3)
        reasons.forEachIndexed { idx, tv ->
            tv.setOnClickListener {
                lyDoChon = tv.text.toString()
                reasons.forEachIndexed { i, item ->
                    setSelectedReason(item, i == idx)
                }
            }
        }

        binding.btnXacNhanHuy.setOnClickListener {
            if (dangHuy) return@setOnClickListener
            val lyDoKhac = binding.etLyDoKhac.text.toString().trim()
            val lyDoCuoi = lyDoKhac.ifEmpty { lyDoChon }

            xacNhanHuyTrenSupabase(maDon = maDonHienTai, lyDoCuoi = lyDoCuoi)
        }
    }

    private fun taiDonHoatDongMoiNhat() {
        lifecycleScope.launch {
            try {
                val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@HuyDonHangActivity)
                val quanMap = QuanAnRepository.getAll().associateBy { it.id }
                val dsDon = if (taiKhoan != null && taiKhoan.id.isNotBlank()) {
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

                val don = dsDon
                    .filter { it.trangThai !in setOf("HOAN_THANH", "DA_HUY") }
                    .maxByOrNull { it.taoLuc ?: it.id }
                    ?: dsDon.maxByOrNull { it.taoLuc ?: it.id }

                if (don != null) {
                    maDonHienTai = don.id
                    val tenQuan = quanMap[don.quanId]?.tenQuan ?: "Quán Ăn Ngon"
                    val tenMon = don.chiTietMonTomTat.substringAfter("x ", don.chiTietMonTomTat)
                        .ifBlank { "Cơm Tấm Sườn Nướng" }
                    val soLuong = don.chiTietMonTomTat.substringBefore("x").trim().toIntOrNull()
                        ?.coerceAtLeast(1) ?: 1
                    val tongCong = ((don.tienMon + don.phiGiao - don.giamGia).coerceAtLeast(0)).toLong()

                    capNhatCardDonHang(
                        maDon = don.id,
                        tenQuan = tenQuan,
                        tenMon = tenMon,
                        soLuong = soLuong,
                        tongCong = tongCong
                    )
                }
            } catch (_: Exception) {
                // Giữ nội dung hiện tại nếu mất kết nối
            }
        }
    }

    private fun capNhatCardDonHang(
        maDon: String,
        tenQuan: String,
        tenMon: String,
        soLuong: Int,
        tongCong: Long
    ) {
        binding.tvMaDonHuy.text = "Đơn #$maDon • $tenQuan"
        binding.tvChiTietDonHuy.text = "${soLuong}x $tenMon • Tổng: ${formatTien(tongCong)}"
    }

    private fun xacNhanHuyTrenSupabase(maDon: String, lyDoCuoi: String) {
        dangHuy = true
        binding.btnXacNhanHuy.isEnabled = false

        lifecycleScope.launch {
            try {
                val idCanHuy = maDon.ifBlank {
                    val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@HuyDonHangActivity)
                    val dsDon = if (taiKhoan != null && taiKhoan.id.isNotBlank()) {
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
                    dsDon
                        .filter { it.trangThai !in setOf("HOAN_THANH", "DA_HUY") }
                        .maxByOrNull { it.taoLuc ?: it.id }
                        ?.id
                        .orEmpty()
                }

                val quanMap = runCatching { QuanAnRepository.getAll().associateBy { it.id } }.getOrDefault(emptyMap())
                val cacDonCanHuy = if (!maNhomGhep.isNullOrBlank()) {
                    val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@HuyDonHangActivity)
                    val dsKhach = if (taiKhoan != null) DonHangSupabaseRepository.getByKhachHangId(taiKhoan.id)
                    else DonHangSupabaseRepository.getAll()
                    dsKhach.filter {
                        DonGhepHelper.tachMaNhomTuGhiChu(it.ghiChu) == maNhomGhep && it.trangThai == "CHO_XAC_NHAN"
                    }.ifEmpty { listOfNotNull(idCanHuy.takeIf { it.isNotBlank() }?.let { DonHangSupabaseRepository.getById(it) }) }
                } else {
                    listOfNotNull(idCanHuy.takeIf { it.isNotBlank() }?.let { DonHangSupabaseRepository.getById(it) })
                }

                cacDonCanHuy.forEach { don ->
                    DonHangSupabaseRepository.huyDonHang(
                        id = don.id,
                        lyDoHuy = lyDoCuoi,
                        nguoiHuy = "KHACH_HANG"
                    )
                    val quan = quanMap[don.quanId]
                    ThongBaoRealtimeHelper.gui(
                        taiKhoanId = quan?.chuQuanId,
                        loai = "HUY",
                        tieuDe = "Khách đã hủy đơn #${don.id}",
                        noiDung = "Khách ${don.tenKhach} đã hủy đơn #${don.id}. Lý do: $lyDoCuoi",
                        maDich = don.id,
                    )
                }

                if (cacDonCanHuy.isEmpty() && idCanHuy.isNotBlank()) {
                    DonHangSupabaseRepository.huyDonHang(
                        id = idCanHuy,
                        lyDoHuy = lyDoCuoi,
                        nguoiHuy = "KHACH_HANG"
                    )
                }

                Toast.makeText(
                    this@HuyDonHangActivity,
                    if (idCanHuy.isNotBlank()) "Đã hủy đơn #$idCanHuy" else "Đã ghi nhận lý do hủy",
                    Toast.LENGTH_SHORT
                ).show()

                val intent = Intent(this@HuyDonHangActivity, LichSuDonHangDaHuyActivity::class.java).apply {
                    putExtra("MA_DON", idCanHuy)
                    putExtra("LY_DO_HUY", lyDoCuoi)
                }
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                Toast.makeText(
                    this@HuyDonHangActivity,
                    "Không thể hủy đơn: ${e.message ?: "Lỗi kết nối"}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                dangHuy = false
                binding.btnXacNhanHuy.isEnabled = true
            }
        }
    }

    private fun setSelectedReason(tv: TextView, selected: Boolean) {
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
}