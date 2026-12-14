package com.ute.foodgo.driver

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTaiXeLichSuGiaoHangBinding
import com.ute.foodgo.databinding.ItemTaiXeLichSuBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class LichSuGiaoHangActivity : AppCompatActivity() {
    private lateinit var giaoDien: ActivityTaiXeLichSuGiaoHangBinding
    private lateinit var kho: KhoDuLieuTrangChuMau
    private var boLoc = BoLocLichSu.TAT_CA
    private var gioiHan = 20
    private var cuonCanKhoiPhuc: Int? = null
    private var lichSuSupabase: List<ChuyenLichSu>? = null
    private val dinhDangGio = DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm", Locale.forLanguageTag("vi-VN"))
        .withZone(ZoneId.of("Asia/Ho_Chi_Minh"))

    private val laSupabase get() = PhienTaiXe.laCheDoSupabase(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        giaoDien = ActivityTaiXeLichSuGiaoHangBinding.inflate(layoutInflater)
        setContentView(giaoDien.root)
        kho = KhoDuLieuTrangChuMau(this)
        boLoc = BoLocLichSu.entries.firstOrNull { it.name == savedInstanceState?.getString("bo_loc") } ?: BoLocLichSu.TAT_CA
        gioiHan = savedInstanceState?.getInt("gioi_han", 20)?.coerceAtLeast(20) ?: 20
        cuonCanKhoiPhuc = savedInstanceState?.getInt("vi_tri_cuon")
        ViewCompat.setOnApplyWindowInsetsListener(giaoDien.goc) { view, insets ->
            val vien = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(vien.left, vien.top, vien.right, 0)
            insets
        }
        giaoDien.quayLai.setOnClickListener { finish() }
        giaoDien.dauTrang.thongBao.setOnClickListener { ThongBaoActivity.moTu(this, R.id.tab_tai_khoan) }
        giaoDien.tatCa.setOnClickListener { doiBoLoc(BoLocLichSu.TAT_CA) }
        giaoDien.hoanThanh.setOnClickListener { doiBoLoc(BoLocLichSu.HOAN_THANH) }
        giaoDien.dangGiao.setOnClickListener { doiBoLoc(BoLocLichSu.DANG_GIAO) }
        giaoDien.xemThem.setOnClickListener { gioiHan += 20; veDanhSach() }
        giaoDien.dieuHuong.root.selectedItemId = R.id.tab_tai_khoan
        giaoDien.dieuHuong.root.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.tab_trang_chu -> moMan(TrangChuActivity::class.java)
                R.id.tab_don_giao -> moMan(DonGiaoActivity::class.java)
                R.id.tab_thu_nhap -> moMan(ThuNhapActivity::class.java)
                R.id.tab_tai_khoan -> moMan(TaiKhoanActivity::class.java)
            }
            false
        }
        giaoDien.dieuHuong.root.setOnItemReselectedListener {
            if (it.itemId == R.id.tab_tai_khoan) moMan(TaiKhoanActivity::class.java)
        }
    }

    override fun onResume() {
        super.onResume()
        if (laSupabase) {
            KhoDuLieuDriverSupabase.hoSoCache?.let { giaoDien.dauTrang.tenTaiXe.text = it.hoTen }
            lifecycleScope.launch {
                val taiXeId = PhienTaiXe.layTaiXeId(this@LichSuGiaoHangActivity)
                runCatching { KhoDuLieuDriverSupabase.taiLichSuGiaoHang(taiXeId) }
                    .onSuccess {
                        lichSuSupabase = it
                        veDanhSach()
                    }
                    .onFailure {
                        if (lichSuSupabase == null) lichSuSupabase = emptyList()
                        veDanhSach()
                    }
            }
        } else {
            veDanhSach()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("bo_loc", boLoc.name)
        outState.putInt("gioi_han", gioiHan)
        outState.putInt("vi_tri_cuon", giaoDien.vungCuon.scrollY)
        super.onSaveInstanceState(outState)
    }

    private fun doiBoLoc(moi: BoLocLichSu) {
        if (boLoc == moi) return
        boLoc = moi
        gioiHan = 20
        veDanhSach(cuonVeDau = true)
    }

    private fun layLichSu() = if (laSupabase) lichSuSupabase.orEmpty() else kho.lichSuGiaoHang()

    private fun veDanhSach(cuonVeDau: Boolean = false) {
        val viTri = if (cuonVeDau) 0 else cuonCanKhoiPhuc ?: giaoDien.vungCuon.scrollY
        cuonCanKhoiPhuc = null
        val cacChuyen = layLichSu().filter {
            when (boLoc) {
                BoLocLichSu.TAT_CA -> true
                BoLocLichSu.HOAN_THANH -> it.trangThai == TrangThaiLichSu.HOAN_THANH
                BoLocLichSu.DANG_GIAO -> it.trangThai == TrangThaiLichSu.DANG_GIAO
            }
        }
        giaoDien.soLuong.text = getString(R.string.tai_xe_lich_su_so_luong, cacChuyen.size)
        listOf(giaoDien.tatCa, giaoDien.hoanThanh, giaoDien.dangGiao).forEachIndexed { i, nut ->
            val chon = boLoc.ordinal == i
            nut.isCheckable = false
            nut.isSelected = chon
            nut.setTextColor(mau(if (chon) R.color.tai_xe_xanh else R.color.tai_xe_chu_phu))
            nut.backgroundTintList = ColorStateList.valueOf(mau(if (chon) R.color.tai_xe_trang else R.color.tai_xe_xanh_nhat))
            nut.strokeColor = ColorStateList.valueOf(mau(R.color.tai_xe_xanh))
            nut.strokeWidth = if (chon) resources.displayMetrics.density.toInt().coerceAtLeast(1) else 0
        }
        val buocDangChay = if (laSupabase) {
            KhoDuLieuDriverSupabase.chuyenHienTaiCache?.buocGiao ?: BuocGiaoHang.GIAO_HANG
        } else kho.buocGiao
        giaoDien.danhSach.removeAllViews()
        giaoDien.trong.isVisible = cacChuyen.isEmpty()
        cacChuyen.take(gioiHan).forEach { chuyen ->
            val hang = ItemTaiXeLichSuBinding.inflate(layoutInflater, giaoDien.danhSach, false)
            hang.loaiChuyen.setText(if (chuyen.soDon == 2) R.string.tai_xe_lich_su_chuyen_ghep else R.string.tai_xe_lich_su_don_le)
            hang.maDon.text = chuyen.cacMaDon.joinToString(" + ") { "#$it" }
            hang.tenQuan.text = chuyen.tenQuan
            hang.thoiGian.text = dinhDangGio.format(Instant.ofEpochMilli(chuyen.thoiDiem))
            hang.tienDo.text = getString(R.string.tai_xe_lich_su_da_giao, chuyen.soDonDaGiao, chuyen.soDon)
            hang.thuNhap.text = getString(R.string.tai_xe_lich_su_thu_nhap, tien(chuyen.thuNhap))
            hang.tienDaThu.text = getString(R.string.tai_xe_lich_su_tien_da_thu, tien(chuyen.tienDaThu))
            hang.trangThai.setText(when (chuyen.trangThai) {
                TrangThaiLichSu.HOAN_THANH -> R.string.tai_xe_lich_su_hoan_thanh
                TrangThaiLichSu.CHUA_HOAN_TAT -> R.string.tai_xe_lich_su_chua_hoan_tat
                TrangThaiLichSu.DANG_GIAO -> when (buocDangChay) {
                    BuocGiaoHang.DEN_QUAN -> R.string.tai_xe_dang_den_quan
                    BuocGiaoHang.LAY_HANG -> R.string.tai_xe_dang_lay_hang
                    else -> R.string.tai_xe_dang_giao_hang
                }
            })
            hang.root.setOnClickListener {
                startActivity(Intent(this, ChiTietLichSuActivity::class.java)
                    .putExtra("ma_luot_chuyen", chuyen.maLuot).putExtra("tab_nguon", R.id.tab_tai_khoan))
            }
            giaoDien.danhSach.addView(hang.root)
        }
        val conLai = (cacChuyen.size - gioiHan).coerceAtLeast(0)
        giaoDien.xemThem.isVisible = conLai > 0
        giaoDien.xemThem.text = getString(R.string.tai_xe_lich_su_xem_them, conLai)
        giaoDien.vungCuon.post { giaoDien.vungCuon.scrollTo(0, viTri) }
    }

    private fun moMan(lop: Class<*>) {
        startActivity(Intent(this, lop).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        if (lop == TrangChuActivity::class.java || lop == TaiKhoanActivity::class.java) finish()
    }
    private fun tien(so: Int) = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(so) + "đ"
    private fun mau(id: Int) = ContextCompat.getColor(this, id)
}
