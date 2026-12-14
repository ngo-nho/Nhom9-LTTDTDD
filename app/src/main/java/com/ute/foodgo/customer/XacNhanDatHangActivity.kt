package com.ute.foodgo.customer

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.common.DonGhepHelper
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.common.ThongBaoRealtimeHelper
import com.ute.foodgo.data.model.ChiTietDonHang
import com.ute.foodgo.data.model.DonHang
import com.ute.foodgo.data.model.GioHang
import com.ute.foodgo.data.model.QuanAn
import com.ute.foodgo.data.repository.ChiTietDonHangRepository
import com.ute.foodgo.data.repository.DonHangRepository as DonHangSupabaseRepository
import com.ute.foodgo.data.repository.GioHangRepository
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.databinding.ActivityXacNhanDatHangBinding
import kotlinx.coroutines.launch

class XacNhanDatHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityXacNhanDatHangBinding
    private var phuongThucThanhToan = "Tiền mặt (COD)"
    private var chonUuTienHoaToc = false
    private var phiGiaoHienTai = 15000L
    private var tamTinhHienTai = 0L
    private var laDonHangXanh = false
    private var diemEco = 0
    private var dangLuuDon = false

    private var danhSachGio: List<GioHang> = emptyList()
    private var quanTheoId: Map<String, QuanAn> = emptyMap()
    private var tenKhachHienTai = "Khách hàng FoodGo"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityXacNhanDatHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        laDonHangXanh = intent.getBooleanExtra("DON_HANG_XANH", false)
        diemEco = if (laDonHangXanh) intent.getIntExtra("DIEM_ECO", 50) else 0

        val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this)
        tenKhachHienTai = taiKhoan?.hoTen?.takeIf { it.isNotBlank() } ?: "Khách hàng FoodGo"
        binding.tvDiaChiGiao.text = taiKhoan?.diaChi?.takeIf { it.isNotBlank() }
            ?: "45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng"

        binding.tvDiaChiGiao.setOnClickListener { moSuaDiaChi() }

        binding.cardGiaoGhepDon.setOnClickListener {
            chonUuTienHoaToc = false
            capNhatPhuongThucGiao()
        }

        binding.cardGiaoHoaToc.setOnClickListener {
            chonUuTienHoaToc = true
            capNhatPhuongThucGiao()
        }

        binding.optTienMat.setOnClickListener {
            phuongThucThanhToan = "Tiền mặt (COD)"
            capNhatTrangThaiThanhToan(chonTienMat = true)
        }

        binding.optViDienTu.setOnClickListener {
            phuongThucThanhToan = "Ví / Chuyển khoản"
            capNhatTrangThaiThanhToan(chonTienMat = false)
        }

        binding.btnBack.setOnClickListener { finish() }

        binding.btnDatHangNgay.setOnClickListener {
            if (dangLuuDon) return@setOnClickListener
            if (danhSachGio.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng trống, không thể đặt đơn.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            datHangLenSupabase()
        }

        taiDuLieuGioHang()
    }

    private fun moSuaDiaChi() {
        val input = EditText(this).apply {
            setText(binding.tvDiaChiGiao.text.toString())
            setSelection(text.length)
        }
        AlertDialog.Builder(this)
            .setTitle("Chỉnh sửa địa chỉ giao hàng")
            .setView(input)
            .setPositiveButton("Lưu") { _, _ ->
                val moi = input.text.toString().trim()
                if (moi.isNotBlank()) binding.tvDiaChiGiao.text = moi
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun taiDuLieuGioHang() {
        val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this)
        lifecycleScope.launch {
            runCatching {
                val mapQuan = QuanAnRepository.getAll().associateBy { it.id }
                val dsGio = if (taiKhoan != null) {
                    GioHangRepository.getByKhachHangId(taiKhoan.id)
                } else emptyList()
                dsGio to mapQuan
            }.onSuccess { (dsGio, mapQuan) ->
                quanTheoId = mapQuan
                danhSachGio = dsGio
                tamTinhHienTai = dsGio.sumOf { it.donGia.toLong() * it.soLuong.toLong() }
                hienThiTomTatMon()
                capNhatPhuongThucGiao()
            }.onFailure { e ->
                Toast.makeText(this@XacNhanDatHangActivity, "Lỗi tải giỏ hàng: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun hienThiTomTatMon() {
        val theoQuan = danhSachGio.groupBy { it.quanId }
        val moTaMon = theoQuan.entries.mapIndexed { idx, (quanId, cacMon) ->
            val tenQuan = quanTheoId[quanId]?.tenQuan ?: "Quán FoodGo"
            val tieuDe = if (theoQuan.size >= 2) "Quán ${idx + 1}: $tenQuan" else tenQuan
            val dongMon = cacMon.joinToString("\n") { m ->
                "  • ${m.soLuong}x ${m.tenMon} (${DonGhepHelper.dinhDangTien(m.donGia * m.soLuong)})"
            }
            "$tieuDe\n$dongMon"
        }.joinToString("\n\n")

        binding.tvMonDat.text = moTaMon.ifBlank { "Chưa có món nào trong giỏ" }
        binding.tvTamTinhXacNhan.text = "Tạm tính món: ${DonGhepHelper.dinhDangTien(tamTinhHienTai)}"
    }

    private fun capNhatPhuongThucGiao() {
        val soQuan = danhSachGio.map { it.quanId }.distinct().size.coerceAtLeast(1)
        val laGhepDaQuan = soQuan >= 2
        val phiTieuChuan = DonGhepHelper.tinhPhiGiao(soQuan, hoaToc = false)
        val phiUuTien = DonGhepHelper.tinhPhiGiao(soQuan, hoaToc = true)
        val tietKiem = DonGhepHelper.tinhTietKiemKhiGhep(soQuan)

        phiGiaoHienTai = if (chonUuTienHoaToc) phiUuTien.toLong() else phiTieuChuan.toLong()

        if (laGhepDaQuan) {
            binding.tvTieuDeGiaoGhep.text = "Giao ghép đa quán FoodGoMore ($soQuan quán)"
            binding.tvGiaGiaoGhep.text = DonGhepHelper.dinhDangTien(phiTieuChuan)
            binding.tvMoTaGiaoGhep.text =
                "1 tài xế lấy lần lượt $soQuan quán rồi giao cùng lúc • Tiết kiệm ${DonGhepHelper.dinhDangTien(tietKiem)}"

            binding.tvTieuDeGiaoHoaToc.text = "Giao ghép đa quán ưu tiên ($soQuan quán)"
            binding.tvGiaGiaoHoaToc.text = DonGhepHelper.dinhDangTien(phiUuTien)
            binding.tvMoTaGiaoHoaToc.text = "Ưu tiên tài xế nhận nhanh cả $soQuan quán • Dự kiến ~20 phút"
        } else {
            binding.tvTieuDeGiaoGhep.text = "Giao tiêu chuẩn"
            binding.tvGiaGiaoGhep.text = DonGhepHelper.dinhDangTien(phiTieuChuan)
            binding.tvMoTaGiaoGhep.text = "Quán làm xong giao ngay lập tức • Dự kiến ~20 phút"

            binding.tvTieuDeGiaoHoaToc.text = "Giao hỏa tốc"
            binding.tvGiaGiaoHoaToc.text = DonGhepHelper.dinhDangTien(phiUuTien)
            binding.tvMoTaGiaoHoaToc.text = "Ưu tiên giao thẳng nhanh nhất • Dự kiến ~15 phút"
        }

        val chonCard1 = !chonUuTienHoaToc
        val xanh = ContextCompat.getColor(this, R.color.primary_green)
        val phu = ContextCompat.getColor(this, R.color.text_secondary)

        binding.cardGiaoGhepDon.background = ContextCompat.getDrawable(
            this, if (chonCard1) R.drawable.bg_card_green_tint else R.drawable.bg_card_16dp
        )
        binding.tvTieuDeGiaoGhep.setTextColor(if (chonCard1) xanh else phu)
        binding.tvTieuDeGiaoGhep.setTypeface(null, if (chonCard1) Typeface.BOLD else Typeface.NORMAL)
        binding.tvGiaGiaoGhep.setTextColor(if (chonCard1) xanh else phu)
        binding.tvGiaGiaoGhep.setTypeface(null, if (chonCard1) Typeface.BOLD else Typeface.NORMAL)

        binding.cardGiaoHoaToc.background = ContextCompat.getDrawable(
            this, if (!chonCard1) R.drawable.bg_card_green_tint else R.drawable.bg_card_16dp
        )
        binding.tvTieuDeGiaoHoaToc.setTextColor(if (!chonCard1) xanh else phu)
        binding.tvTieuDeGiaoHoaToc.setTypeface(null, if (!chonCard1) Typeface.BOLD else Typeface.NORMAL)
        binding.tvGiaGiaoHoaToc.setTextColor(if (!chonCard1) xanh else phu)
        binding.tvGiaGiaoHoaToc.setTypeface(null, if (!chonCard1) Typeface.BOLD else Typeface.NORMAL)

        val nhanPhuongThuc = if (laGhepDaQuan) {
            if (chonUuTienHoaToc) "Ghép đa quán ưu tiên ($soQuan quán)" else "Ghép đa quán FoodGoMore ($soQuan quán)"
        } else {
            if (chonUuTienHoaToc) "Giao hỏa tốc" else "Giao tiêu chuẩn"
        }

        binding.tvDuKienGiao.text = "$tenKhachHienTai • $nhanPhuongThuc"
        val tongCong = tamTinhHienTai + phiGiaoHienTai
        binding.tvPhiGiaoXacNhan.text = "Phí giao hàng ($nhanPhuongThuc): ${DonGhepHelper.dinhDangTien(phiGiaoHienTai)}"
        binding.tvTongTienXacNhan.text = "Tổng thanh toán: ${DonGhepHelper.dinhDangTien(tongCong)}"
        binding.btnDatHangNgay.text = "Đặt hàng ngay • ${DonGhepHelper.dinhDangTien(tongCong)}"
    }

    private fun datHangLenSupabase() {
        dangLuuDon = true
        binding.btnDatHangNgay.isEnabled = false
        binding.btnDatHangNgay.text = "Đang gửi đơn..."

        lifecycleScope.launch {
            try {
                val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@XacNhanDatHangActivity)
                    ?: error("Phiên đăng nhập đã hết hạn.")
                val theoQuan = danhSachGio.groupBy { it.quanId }.entries.toList()
                val soQuan = theoQuan.size
                val laGhepDaQuan = soQuan >= 2
                val maNhomGhep = if (laGhepDaQuan) DonGhepHelper.taoMaNhomGhep() else null
                val danhSachPhiChia = DonGhepHelper.chiaPhiGiaoChoTungDon(phiGiaoHienTai.toInt(), soQuan)

                val phuongThucThanhToanDb = if (phuongThucThanhToan.contains("Tiền mặt", ignoreCase = true)) {
                    "TIEN_MAT"
                } else {
                    "CHUYEN_KHOAN"
                }
                val daThanhToanOnline = phuongThucThanhToanDb != "TIEN_MAT"
                val diaChiGiao = binding.tvDiaChiGiao.text.toString().trim()
                    .ifBlank { "45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng" }
                val baseTime = System.currentTimeMillis()
                val cacMaDonTao = mutableListOf<String>()
                val tenCacQuan = mutableListOf<String>()

                theoQuan.forEachIndexed { idx, (quanId, cacMonQuan) ->
                    val quan = quanTheoId[quanId]
                    val tenQuan = quan?.tenQuan ?: "Quán FoodGo"
                    tenCacQuan += tenQuan
                    val maDonMoi = "FG${((baseTime + idx) % 1_000_000L).toString().padStart(6, '0')}"
                    val tienMonQuan = cacMonQuan.sumOf { it.donGia * it.soLuong }
                    val phiDonNay = danhSachPhiChia[idx]
                    val chiTietTomTat = cacMonQuan.joinToString("\n") { m ->
                        "${m.soLuong}× ${m.tenMon} ${DonGhepHelper.dinhDangTien(m.donGia * m.soLuong)}"
                    }
                    val ghiChuKhach = cacMonQuan.mapNotNull { m ->
                        m.ghiChu.takeIf { it.isNotBlank() }?.let { "${m.tenMon}: $it" }
                    }.joinToString("; ")
                    val ghiChuDayDu = buildString {
                        if (ghiChuKhach.isNotBlank()) append(ghiChuKhach)
                        if (laDonHangXanh) {
                            if (isNotEmpty()) append(" | ")
                            append("Không lấy dụng cụ nhựa")
                        }
                    }
                    val ghiChuLuuDb = DonGhepHelper.ganMaNhomVaoGhiChu(maNhomGhep, ghiChuDayDu)

                    val donHangMoi = DonHang(
                        id = maDonMoi,
                        khachHangId = taiKhoan.id,
                        quanId = quanId,
                        thuTuGiao = idx + 1,
                        tenKhach = tenKhachHienTai,
                        soDienThoaiKhach = taiKhoan.soDienThoai,
                        diaChiGiao = diaChiGiao,
                        viDoGiao = 16.0609,
                        kinhDoGiao = 108.2188,
                        tienMon = tienMonQuan,
                        phiGiao = phiDonNay,
                        giamGia = 0,
                        thuNhapTaiXe = phiDonNay,
                        phuongThucGiao = if (laGhepDaQuan) "TIET_KIEM_GHEP" else "HOA_TOC",
                        phuongThucThanhToan = phuongThucThanhToanDb,
                        daThanhToan = daThanhToanOnline,
                        daThuTienMat = false,
                        khongLayNhua = laDonHangXanh,
                        diemEcoCong = diemEco,
                        ghiChu = ghiChuLuuDb,
                        chiTietMonTomTat = chiTietTomTat,
                        trangThai = "CHO_XAC_NHAN",
                    )

                    DonHangSupabaseRepository.insert(donHangMoi)
                    cacMonQuan.forEach { m ->
                        ChiTietDonHangRepository.insert(
                            ChiTietDonHang(
                                donHangId = maDonMoi,
                                monAnId = m.monAnId,
                                tenMon = m.tenMon,
                                soLuong = m.soLuong,
                                donGia = m.donGia,
                                ghiChu = m.ghiChu,
                            )
                        )
                    }
                    cacMaDonTao += maDonMoi

                    // Gui thong bao realtime cho Chu quan
                    val tieuDeQuan = if (laGhepDaQuan) {
                        "Đơn ghép đa quán mới #$maDonMoi ($tenQuan)"
                    } else {
                        "Đơn hàng mới #$maDonMoi ($tenQuan)"
                    }
                    ThongBaoRealtimeHelper.gui(
                        taiKhoanId = quan?.chuQuanId,
                        loai = "DE_NGHI",
                        tieuDe = tieuDeQuan,
                        noiDung = "Khách $tenKhachHienTai vừa đặt: ${cacMonQuan.joinToString(", ") { "${it.soLuong}x ${it.tenMon}" }}. Vui lòng xác nhận!",
                        maDich = maDonMoi,
                    )
                }

                // Xoa gio hang sau khi dat thanh cong
                runCatching { GioHangRepository.deleteByKhachHangId(taiKhoan.id) }

                // Gui thong bao realtime cho Khach hang
                val maDonDau = cacMaDonTao.first()
                if (laGhepDaQuan) {
                    ThongBaoRealtimeHelper.gui(
                        taiKhoanId = taiKhoan.id,
                        loai = "DANG_GIAO",
                        tieuDe = "Đã đặt đơn ghép $soQuan quán ($maNhomGhep)",
                        noiDung = "Đơn đã gửi tới ${tenCacQuan.joinToString(" + ")}. Cả $soQuan quán đang xác nhận món cho bạn!",
                        maDich = maDonDau,
                    )
                } else {
                    ThongBaoRealtimeHelper.gui(
                        taiKhoanId = taiKhoan.id,
                        loai = "DANG_GIAO",
                        tieuDe = "Đặt hàng thành công #$maDonDau",
                        noiDung = "Đơn hàng tại ${tenCacQuan.first()} đang chờ quán xác nhận.",
                        maDich = maDonDau,
                    )
                }

                Toast.makeText(
                    this@XacNhanDatHangActivity,
                    if (laGhepDaQuan) "Đã đặt đơn ghép $soQuan quán thành công!" else "Đã đặt đơn #$maDonDau thành công!",
                    Toast.LENGTH_SHORT
                ).show()

                startActivity(Intent(this@XacNhanDatHangActivity, TheoDoiDonHangActivity::class.java).apply {
                    putExtra("MA_DON", maDonDau)
                    if (!maNhomGhep.isNullOrBlank()) putExtra("MA_NHOM_GHEP", maNhomGhep)
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                })
                finish()
            } catch (e: Exception) {
                Toast.makeText(
                    this@XacNhanDatHangActivity,
                    "Lỗi đặt đơn lên Supabase: ${e.message ?: "Không xác định"}",
                    Toast.LENGTH_LONG
                ).show()
                dangLuuDon = false
                binding.btnDatHangNgay.isEnabled = true
                capNhatPhuongThucGiao()
            }
        }
    }

    private fun capNhatTrangThaiThanhToan(chonTienMat: Boolean) {
        val xanh = ContextCompat.getColor(this, R.color.primary_green)
        val phu = ContextCompat.getColor(this, R.color.text_secondary)
        if (chonTienMat) {
            binding.optTienMat.background = ContextCompat.getDrawable(this, R.drawable.bg_card_green_tint)
            binding.optTienMat.setTextColor(xanh)
            binding.optTienMat.setTypeface(null, Typeface.BOLD)
            binding.optViDienTu.background = ContextCompat.getDrawable(this, R.drawable.bg_card_16dp)
            binding.optViDienTu.setTextColor(phu)
            binding.optViDienTu.setTypeface(null, Typeface.NORMAL)
        } else {
            binding.optViDienTu.background = ContextCompat.getDrawable(this, R.drawable.bg_card_green_tint)
            binding.optViDienTu.setTextColor(xanh)
            binding.optViDienTu.setTypeface(null, Typeface.BOLD)
            binding.optTienMat.background = ContextCompat.getDrawable(this, R.drawable.bg_card_16dp)
            binding.optTienMat.setTextColor(phu)
            binding.optTienMat.setTypeface(null, Typeface.NORMAL)
        }
    }
}
