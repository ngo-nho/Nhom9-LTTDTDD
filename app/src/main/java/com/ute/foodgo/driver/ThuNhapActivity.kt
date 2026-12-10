package com.ute.foodgo.driver

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTaiXeThuNhapBinding
import com.ute.foodgo.databinding.ItemTaiXeThuNhapBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class ThuNhapActivity : AppCompatActivity() {
    private lateinit var giaoDien: ActivityTaiXeThuNhapBinding
    private lateinit var kho: KhoDuLieuTrangChuMau
    private var ky = KyThuNhap.HOM_NAY
    private var cacKhoanSupabase: List<MucThuNhap>? = null
    private val tuyChon by lazy { getSharedPreferences("tai_xe_tuy_chon_giao_dien", MODE_PRIVATE) }
    private val muiGio = ZoneId.of("Asia/Ho_Chi_Minh")
    private val dinhDangGio = DateTimeFormatter.ofPattern("dd/MM · HH:mm", Locale.forLanguageTag("vi-VN")).withZone(muiGio)

    private val laSupabase get() = PhienTaiXe.laCheDoSupabase(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        giaoDien = ActivityTaiXeThuNhapBinding.inflate(layoutInflater)
        setContentView(giaoDien.root)
        kho = KhoDuLieuTrangChuMau(this)
        val kyDaChon = savedInstanceState?.getString("ky_thu_nhap") ?: tuyChon.getString("ky_thu_nhap", null)
        ky = KyThuNhap.entries.firstOrNull { it.name == kyDaChon } ?: KyThuNhap.HOM_NAY
        ViewCompat.setOnApplyWindowInsetsListener(giaoDien.goc) { view, insets ->
            val vien = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(vien.left, vien.top, vien.right, 0)
            insets
        }
        giaoDien.homNay.setOnClickListener { doiKy(KyThuNhap.HOM_NAY) }
        giaoDien.tuanNay.setOnClickListener { doiKy(KyThuNhap.TUAN_NAY) }
        giaoDien.thangNay.setOnClickListener { doiKy(KyThuNhap.THANG_NAY) }
        giaoDien.dauTrang.thongBao.setOnClickListener { ThongBaoActivity.moTu(this, R.id.tab_thu_nhap) }
        giaoDien.dieuHuong.root.selectedItemId = R.id.tab_thu_nhap
        giaoDien.dieuHuong.root.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.tab_thu_nhap -> true
                R.id.tab_tai_khoan -> {
                    startActivity(Intent(this, TaiKhoanActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    false
                }
                R.id.tab_trang_chu -> { moTrangChu(); false }
                R.id.tab_don_giao -> {
                    startActivity(Intent(this, DonGiaoActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    false
                }
                else -> { dangPhatTrien(); false }
            }
        }
        giaoDien.dieuHuong.root.setOnItemReselectedListener { }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = moTrangChu()
        })
    }

    override fun onResume() {
        super.onResume()
        if (laSupabase) {
            KhoDuLieuDriverSupabase.hoSoCache?.let { giaoDien.dauTrang.tenTaiXe.text = it.hoTen }
            lifecycleScope.launch {
                val taiXeId = PhienTaiXe.layTaiXeId(this@ThuNhapActivity)
                runCatching { KhoDuLieuDriverSupabase.taiKhoanThuNhap(taiXeId) }
                    .onSuccess {
                        cacKhoanSupabase = it
                        veNoiDung()
                    }
                    .onFailure {
                        if (cacKhoanSupabase == null) cacKhoanSupabase = emptyList()
                        veNoiDung()
                    }
            }
        } else {
            veNoiDung()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("ky_thu_nhap", ky.name)
        super.onSaveInstanceState(outState)
    }

    private fun doiKy(kyMoi: KyThuNhap) {
        if (ky == kyMoi) return
        ky = kyMoi
        tuyChon.edit().putString("ky_thu_nhap", ky.name).apply()
        veNoiDung()
    }

    private fun veNoiDung() = with(giaoDien) {
        val homNay = LocalDate.now(muiGio)
        val dauKy = when (ky) {
            KyThuNhap.HOM_NAY -> homNay
            KyThuNhap.TUAN_NAY -> homNay.minusDays((homNay.dayOfWeek.value - 1).toLong())
            KyThuNhap.THANG_NAY -> homNay.withDayOfMonth(1)
        }.atStartOfDay(muiGio).toInstant().toEpochMilli()
        val cuoiKy = homNay.plusDays(1).atStartOfDay(muiGio).toInstant().toEpochMilli()
        val tatCa = if (laSupabase) cacKhoanSupabase.orEmpty() else kho.cacKhoanThuNhap
        val trongKy = tatCa.filter { it.giaoLuc >= dauKy && it.giaoLuc < cuoiKy }
        val cacChuyen = tatCa.groupBy { it.maLuot }.values
        val hoanThanh = cacChuyen.count { cacDon -> cacDon.any { it.hoanThanhLuc >= dauKy && it.hoanThanhLuc < cuoiKy } }
        tieuDeTong.setText(when (ky) {
            KyThuNhap.HOM_NAY -> R.string.tai_xe_tong_thu_nhap_hom_nay
            KyThuNhap.TUAN_NAY -> R.string.tai_xe_tong_thu_nhap_tuan_nay
            KyThuNhap.THANG_NAY -> R.string.tai_xe_tong_thu_nhap_thang_nay
        })
        tongThuNhap.text = tien(trongKy.sumOf { it.thuNhap })
        soChuyenVaDon.text = getString(R.string.tai_xe_thong_ke_don_chuyen, hoanThanh, trongKy.size)
        tongThuHo.text = getString(R.string.tai_xe_thu_ho_trong_ky, tien(trongKy.sumOf { it.tienThuHo }))
        listOf(this.homNay, tuanNay, thangNay).forEachIndexed { i, nut ->
            val chon = ky.ordinal == i
            nut.isCheckable = false
            nut.isSelected = chon
            nut.setTextColor(ContextCompat.getColor(this@ThuNhapActivity, if (chon) R.color.tai_xe_xanh else R.color.tai_xe_chu_phu))
            nut.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this@ThuNhapActivity, R.color.tai_xe_xanh_nhat))
            nut.strokeColor = ColorStateList.valueOf(ContextCompat.getColor(this@ThuNhapActivity, R.color.tai_xe_xanh))
            nut.strokeWidth = if (chon) resources.displayMetrics.density.toInt().coerceAtLeast(1) else 0
        }
        val ngayBieuDo = (6 downTo 0).map { homNay.minusDays(it.toLong()) }
        val tienTheoNgay = tatCa.groupBy { Instant.ofEpochMilli(it.giaoLuc).atZone(muiGio).toLocalDate() }
        bieuDo.hienThi(ngayBieuDo, ngayBieuDo.map { d -> tienTheoNgay[d]?.sumOf { it.thuNhap } ?: 0 })
        val chuyenTrongKy = cacChuyen.filter { cacDon -> cacDon.any { it.giaoLuc >= dauKy && it.giaoLuc < cuoiKy } }
            .sortedByDescending { cacDon -> cacDon.maxOf { it.giaoLuc } }
        danhSach.removeAllViews()
        trong.isVisible = chuyenTrongKy.isEmpty()
        chuyenTrongKy.take(10).forEach { cacDon ->
            val khoanTrongKy = cacDon.filter { it.giaoLuc >= dauKy && it.giaoLuc < cuoiKy }
            val hang = ItemTaiXeThuNhapBinding.inflate(layoutInflater, danhSach, false)
            hang.maChuyen.text = cacDon.joinToString(" + ") { "#${it.maDon}" }
            hang.tenQuan.text = cacDon.first().tenQuan
            hang.thuNhap.text = getString(R.string.tai_xe_thu_nhap_chuyen_trong_ky, tien(khoanTrongKy.sumOf { it.thuNhap }))
            hang.thoiGian.text = dinhDangGio.format(Instant.ofEpochMilli(cacDon.maxOf { it.giaoLuc }))
            hang.trangThai.text = if (cacDon.all { it.hoanThanhLuc > 0 })
                getString(R.string.tai_xe_so_don_trong_chuyen, cacDon.size)
            else getString(R.string.tai_xe_chuyen_chua_xong, cacDon.size, cacDon.first().soDonTrongChuyen)
            hang.thuHo.text = getString(R.string.tai_xe_thu_ho_hang, tien(khoanTrongKy.sumOf { it.tienThuHo }))
            hang.root.setOnClickListener {
                startActivity(Intent(this@ThuNhapActivity, ChiTietLichSuActivity::class.java)
                    .putExtra("ma_luot_chuyen", cacDon.first().maLuot).putExtra("tab_nguon", R.id.tab_thu_nhap))
            }
            danhSach.addView(hang.root)
        }
        gioiHanDanhSach.isVisible = chuyenTrongKy.size > 10
    }

    private fun moTrangChu() {
        startActivity(Intent(this, TrangChuActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        finish()
    }
    private fun tien(so: Int) = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(so) + "đ"
    private fun dangPhatTrien() = Toast.makeText(this, R.string.tai_xe_dang_phat_trien, Toast.LENGTH_SHORT).show()
}
