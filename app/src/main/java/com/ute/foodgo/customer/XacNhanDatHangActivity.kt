package com.ute.foodgo.customer

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.model.ChiTietDonHang
import com.ute.foodgo.data.model.DonHang
import com.ute.foodgo.data.repository.ChiTietDonHangRepository
import com.ute.foodgo.data.repository.DonHangRepository as DonHangSupabaseRepository
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.databinding.ActivityXacNhanDatHangBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class XacNhanDatHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityXacNhanDatHangBinding
    private var phuongThucThanhToan = "Tiền mặt (COD)"
    private var phuongThucGiao = "Giao tiết kiệm / Ghép đơn"
    private var phiGiaoHienTai = 8000L
    private var tamTinhHienTai = 45000L
    private var laDonHangXanh = false
    private var diemEco = 0
    private var dangLuuDon = false
    private var tenQuanHienTai = "Quán Ăn Ngon"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityXacNhanDatHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tenQuanHienTai = intent.getStringExtra("TEN_QUAN")?.takeIf { it.isNotBlank() } ?: "Quán Ăn Ngon"
        val tenMon = intent.getStringExtra("TEN_MON") ?: "Cơm Tấm Sườn Nướng"
        val soLuong = intent.getIntExtra("SO_LUONG", 1).coerceAtLeast(1)
        val donGia = intent.getLongExtra("DON_GIA", 45000L)
        val ghiChu = intent.getStringExtra("GHI_CHU").orEmpty()
        tamTinhHienTai = intent.getLongExtra("TAM_TINH", donGia * soLuong)
        laDonHangXanh = intent.getBooleanExtra("DON_HANG_XANH", false)
        diemEco = if (laDonHangXanh) intent.getIntExtra("DIEM_ECO", 10) else 0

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
            if (dangLuuDon) return@setOnClickListener
            val tongCong = tamTinhHienTai + phiGiaoHienTai
            datHangLenSupabase(
                tenMon = tenMon,
                soLuong = soLuong,
                donGia = donGia,
                ghiChu = ghiChu,
                tongCong = tongCong
            )
        }
    }

    private fun datHangLenSupabase(
        tenMon: String,
        soLuong: Int,
        donGia: Long,
        ghiChu: String,
        tongCong: Long
    ) {
        dangLuuDon = true
        binding.btnDatHangNgay.isEnabled = false
        binding.btnDatHangNgay.text = "Đang gửi đơn..."

        lifecycleScope.launch {
            try {
                val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@XacNhanDatHangActivity)
                val danhSachQuan = QuanAnRepository.getAll()

                val quanDuocChon = intent.getStringExtra("QUAN_ID")
                    ?.takeIf { it.isNotBlank() }
                    ?.let { id -> danhSachQuan.firstOrNull { it.id == id } }
                    ?: danhSachQuan.firstOrNull {
                        it.tenQuan.equals(tenQuanHienTai, ignoreCase = true)
                    }
                    ?: danhSachQuan.firstOrNull()
                    ?: error("Không tìm thấy quán nào trên Supabase để lưu đơn.")

                tenQuanHienTai = quanDuocChon.tenQuan
                val quanId = quanDuocChon.id

                val maDonMoi = "FG${System.currentTimeMillis().toString().takeLast(6)}"
                val phuongThucGiaoDb = if (phiGiaoHienTai <= 8000L) "TIET_KIEM_GHEP" else "HOA_TOC"
                val phuongThucThanhToanDb = if (phuongThucThanhToan.contains("Tiền mặt", ignoreCase = true)) {
                    "TIEN_MAT"
                } else {
                    "CHUYEN_KHOAN"
                }

                val donHangMoi = DonHang(
                    id = maDonMoi,
                    khachHangId = taiKhoan?.id,
                    quanId = quanId,
                    tenKhach = taiKhoan?.hoTen?.takeIf { it.isNotBlank() } ?: "Ngô Thị Nhớ",
                    soDienThoaiKhach = taiKhoan?.soDienThoai.orEmpty(),
                    diaChiGiao = binding.tvDiaChiGiao.text.toString().trim()
                        .ifBlank { "123 Nguyễn Văn Linh, Hải Châu, Đà Nẵng" },
                    tienMon = tamTinhHienTai.toInt(),
                    phiGiao = phiGiaoHienTai.toInt(),
                    giamGia = 0,
                    thuNhapTaiXe = phiGiaoHienTai.toInt(),
                    phuongThucGiao = phuongThucGiaoDb,
                    phuongThucThanhToan = phuongThucThanhToanDb,
                    daThanhToan = (phuongThucThanhToanDb != "TIEN_MAT"),
                    daThuTienMat = false,
                    khongLayNhua = laDonHangXanh,
                    diemEcoCong = diemEco,
                    ghiChu = ghiChu,
                    chiTietMonTomTat = "${soLuong}x $tenMon",
                    trangThai = "CHO_XAC_NHAN"
                )

                DonHangSupabaseRepository.insert(donHangMoi)
                ChiTietDonHangRepository.insert(
                    ChiTietDonHang(
                        donHangId = maDonMoi,
                        tenMon = tenMon,
                        soLuong = soLuong,
                        donGia = donGia.toInt(),
                        ghiChu = ghiChu
                    )
                )

                Toast.makeText(
                    this@XacNhanDatHangActivity,
                    "Đã đặt đơn #$maDonMoi tại $tenQuanHienTai!",
                    Toast.LENGTH_SHORT
                ).show()

                val nextIntent = Intent(this@XacNhanDatHangActivity, TheoDoiDonHangActivity::class.java).apply {
                    putExtra("MA_DON", maDonMoi)
                    putExtra("TEN_QUAN", tenQuanHienTai)
                    putExtra("TEN_MON", tenMon)
                    putExtra("SO_LUONG", soLuong)
                    putExtra("PHI_GIAO", phiGiaoHienTai)
                    putExtra("PHUONG_THUC_GIAO", phuongThucGiao)
                    putExtra("TONG_CONG", tongCong)
                    putExtra("THANH_TOAN", phuongThucThanhToan)
                    putExtra("DON_HANG_XANH", laDonHangXanh)
                    putExtra("DIEM_ECO", diemEco)
                }
                startActivity(nextIntent)
            } catch (e: Exception) {
                Toast.makeText(
                    this@XacNhanDatHangActivity,
                    "Lỗi lưu đơn lên Supabase: ${e.message ?: "Không xác định"}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                dangLuuDon = false
                binding.btnDatHangNgay.isEnabled = true
                capNhatPhuongThucGiao(isGiaoGhep = phiGiaoHienTai <= 8000L)
            }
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