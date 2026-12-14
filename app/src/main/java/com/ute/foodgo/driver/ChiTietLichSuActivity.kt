package com.ute.foodgo.driver

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTaiXeChiTietLichSuBinding
import com.ute.foodgo.databinding.ItemTaiXeChiTietLichSuBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Read-only: opening a receipt must not update delivery or financial records. */
class ChiTietLichSuActivity : AppCompatActivity() {
    private lateinit var giaoDien: ActivityTaiXeChiTietLichSuBinding
    private lateinit var kho: KhoDuLieuTrangChuMau
    private var chiTietSupabase: ChiTietLichSuSupabase? = null
    private val dinhDangGio = DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm", Locale.forLanguageTag("vi-VN"))
        .withZone(ZoneId.of("Asia/Ho_Chi_Minh"))

    private val laSupabase get() = PhienTaiXe.laCheDoSupabase(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        giaoDien = ActivityTaiXeChiTietLichSuBinding.inflate(layoutInflater)
        setContentView(giaoDien.root)
        kho = KhoDuLieuTrangChuMau(this)
        ViewCompat.setOnApplyWindowInsetsListener(giaoDien.goc) { view, insets ->
            val vien = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(vien.left, vien.top, vien.right, 0)
            insets
        }
        giaoDien.quayLai.setOnClickListener { finish() }
        giaoDien.dauTrang.thongBao.setOnClickListener {
            if (intent.getBooleanExtra("tu_thong_bao", false)) finish()
            else ThongBaoActivity.moTu(this, giaoDien.dieuHuong.root.selectedItemId)
        }
        giaoDien.tiepTucChuyen.setOnClickListener {
            val maLuot = intent.getStringExtra("ma_luot_chuyen")
            val hopLe = if (laSupabase) {
                chiTietSupabase?.laChuyenDangChay == true && chiTietSupabase?.chuyen?.maLuot == maLuot
            } else {
                kho.coChuyen && kho.maLuotHienTai == maLuot
            }
            if (hopLe) {
                moMan(DonGiaoActivity::class.java)
            } else {
                Toast.makeText(this, R.string.tai_xe_du_lieu_khong_hop_le, Toast.LENGTH_SHORT).show()
                veNoiDung()
            }
        }
        val tabNguon = intent.getIntExtra("tab_nguon", R.id.tab_tai_khoan)
        giaoDien.dieuHuong.root.selectedItemId = if (tabNguon in listOf(R.id.tab_trang_chu, R.id.tab_don_giao, R.id.tab_thu_nhap, R.id.tab_tai_khoan))
            tabNguon else R.id.tab_tai_khoan
        giaoDien.dieuHuong.root.setOnItemSelectedListener { moTheoTab(it.itemId); false }
        giaoDien.dieuHuong.root.setOnItemReselectedListener { moTheoTab(it.itemId) }
    }

    override fun onResume() {
        super.onResume()
        if (laSupabase) {
            KhoDuLieuDriverSupabase.hoSoCache?.let { giaoDien.dauTrang.tenTaiXe.text = it.hoTen }
            val maLuot = intent.getStringExtra("ma_luot_chuyen").orEmpty()
            lifecycleScope.launch {
                runCatching { KhoDuLieuDriverSupabase.taiChiTietLichSu(maLuot) }
                    .onSuccess {
                        chiTietSupabase = it
                        veNoiDung()
                    }
                    .onFailure {
                        chiTietSupabase = null
                        veNoiDung()
                    }
            }
        } else {
            veNoiDung()
        }
    }

    private fun veNoiDung() {
        val dungSupabase = laSupabase
        val sb = chiTietSupabase
        val maLuot = intent.getStringExtra("ma_luot_chuyen")
        val chuyen = if (dungSupabase) sb?.chuyen else kho.lichSuGiaoHang().firstOrNull { it.maLuot == maLuot }

        giaoDien.noiDung.isVisible = chuyen != null
        giaoDien.trong.isVisible = chuyen == null
        giaoDien.tiepTucChuyen.isVisible = false
        giaoDien.cacDon.removeAllViews()
        if (chuyen == null) return

        val thongTinDayDu = if (dungSupabase) sb!!.cacDon else kho.chiTietDonLichSu(chuyen)
        val cacKhoan = if (dungSupabase) sb!!.cacKhoanThuNhap else kho.cacKhoanThuNhap.filter { it.maLuot == chuyen.maLuot }
        val buocHienTai = if (dungSupabase) sb!!.buocGiao else kho.buocGiao
        val tiepTucDuoc = if (dungSupabase) sb!!.laChuyenDangChay else (kho.maLuotHienTai == chuyen.maLuot && kho.coChuyen)
        val nhanLuc = if (dungSupabase) sb!!.nhanChuyenLuc else kho.nhanChuyenLuc

        giaoDien.tiepTucChuyen.isVisible = tiepTucDuoc
        giaoDien.loaiChuyen.setText(if (chuyen.soDon == 2) R.string.tai_xe_lich_su_chuyen_ghep else R.string.tai_xe_lich_su_don_le)
        giaoDien.trangThai.setText(when (chuyen.trangThai) {
            TrangThaiLichSu.HOAN_THANH -> R.string.tai_xe_lich_su_hoan_thanh
            TrangThaiLichSu.CHUA_HOAN_TAT -> R.string.tai_xe_lich_su_chua_hoan_tat
            TrangThaiLichSu.DANG_GIAO -> when (buocHienTai) {
                BuocGiaoHang.DEN_QUAN -> R.string.tai_xe_dang_den_quan
                BuocGiaoHang.LAY_HANG -> R.string.tai_xe_dang_lay_hang
                else -> R.string.tai_xe_dang_giao_hang
            }
        })
        giaoDien.maDon.text = chuyen.cacMaDon.joinToString(" + ") { "#$it" }
        giaoDien.tenQuan.text = chuyen.tenQuan
        val capNhatLuc = if (tiepTucDuoc && cacKhoan.isEmpty()) nhanLuc else chuyen.thoiDiem
        giaoDien.capNhat.text = getString(R.string.tai_xe_chi_tiet_cap_nhat, thoiGian(capNhatLuc))
        val hoanThanhLuc = cacKhoan.maxOfOrNull { it.hoanThanhLuc } ?: 0
        giaoDien.hoanThanhLuc.text = getString(
            R.string.tai_xe_chi_tiet_hoan_thanh_luc,
            if (hoanThanhLuc > 0) thoiGian(hoanThanhLuc) else getString(R.string.tai_xe_lich_su_chua_hoan_tat),
        )
        giaoDien.tienDo.text = getString(R.string.tai_xe_lich_su_da_giao, chuyen.soDonDaGiao, chuyen.soDon)
        giaoDien.thuNhap.text = getString(R.string.tai_xe_lich_su_thu_nhap, tien(chuyen.thuNhap))
        giaoDien.tienDaThu.text = getString(R.string.tai_xe_lich_su_tien_da_thu, tien(chuyen.tienDaThu))
        giaoDien.duLieuThieu.isVisible = thongTinDayDu.size < chuyen.soDon || chuyen.cacMaDon.size < chuyen.soDon

        val diemDangGiao = thongTinDayDu.indexOfFirst { !it.daGiao }.let { if (it >= 0) it else 0 }
        chuyen.cacMaDon.forEach { maDon ->
            val muc = cacKhoan.firstOrNull { it.maDon == maDon }
            val viTri = thongTinDayDu.indexOfFirst { it.ma == maDon }
            val don = thongTinDayDu.getOrNull(viTri)
            val hang = ItemTaiXeChiTietLichSuBinding.inflate(layoutInflater, giaoDien.cacDon, false)
            hang.maDon.text = getString(R.string.tai_xe_ma_don, maDon)
            val daLay = if (dungSupabase) don?.daLayHang == true else (viTri >= 0 && kho.daLay(viTri))
            val dangGiaoDiemNay = if (dungSupabase) viTri == diemDangGiao else viTri == kho.diemDangGiao
            hang.trangThai.setText(when {
                muc != null -> R.string.tai_xe_da_giao
                tiepTucDuoc && buocHienTai == BuocGiaoHang.GIAO_HANG && dangGiaoDiemNay -> R.string.tai_xe_dang_giao_hang
                tiepTucDuoc && daLay -> R.string.tai_xe_chi_tiet_da_lay
                tiepTucDuoc -> R.string.tai_xe_chi_tiet_cho_lay
                else -> R.string.tai_xe_chi_tiet_chua_co_ket_qua
            })
            val chuaCo = getString(R.string.tai_xe_chua_co_thong_tin)
            hang.tenKhach.text = getString(R.string.tai_xe_chi_tiet_khach, don?.tenKhach ?: chuaCo)
            hang.diaChi.text = getString(R.string.tai_xe_chi_tiet_dia_chi, don?.diaChi ?: chuaCo)
            hang.monAn.text = getString(R.string.tai_xe_chi_tiet_mon_an, don?.monAn?.ifBlank { chuaCo } ?: chuaCo)
            hang.giaoLuc.text = if (muc != null) getString(R.string.tai_xe_chi_tiet_giao_luc, thoiGian(muc.giaoLuc))
                else getString(R.string.tai_xe_chi_tiet_chua_co_ket_qua)
            hang.thuNhap.text = getString(R.string.tai_xe_lich_su_thu_nhap, tien(muc?.thuNhap ?: 0))
            val tienDaThu = if (tiepTucDuoc && don != null && viTri >= 0) {
                val daThu = if (dungSupabase) don.daThuTienMat else kho.daThu(viTri)
                if (daThu) don.canThu else 0
            } else muc?.tienThuHo ?: 0
            hang.tienDaThu.text = getString(R.string.tai_xe_lich_su_tien_da_thu, tien(tienDaThu))
            giaoDien.cacDon.addView(hang.root)
        }
    }

    private fun moTheoTab(id: Int) {
        when (id) {
            R.id.tab_trang_chu -> moMan(TrangChuActivity::class.java)
            R.id.tab_don_giao -> moMan(DonGiaoActivity::class.java)
            R.id.tab_thu_nhap -> moMan(ThuNhapActivity::class.java)
            R.id.tab_tai_khoan -> moMan(TaiKhoanActivity::class.java)
        }
    }
    private fun moMan(lop: Class<*>) {
        startActivity(Intent(this, lop).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
    }
    private fun tien(so: Int) = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(so) + "đ"
    private fun thoiGian(luc: Long) = if (luc > 0) dinhDangGio.format(Instant.ofEpochMilli(luc)) else getString(R.string.tai_xe_chua_co_thong_tin)
}
