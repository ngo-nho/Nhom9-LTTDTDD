package com.ute.foodgo.driver

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTaiXeThongBaoBinding
import com.ute.foodgo.databinding.ItemTaiXeThongBaoBinding
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class ThongBaoActivity : AppCompatActivity() {
    private lateinit var giaoDien: ActivityTaiXeThongBaoBinding
    private lateinit var kho: KhoThongBaoMau
    private lateinit var khoChuyen: KhoDuLieuTrangChuMau
    private var cacThongBao = emptyList<ThongBaoTaiXe>()
    private var danhSachSupabase = mutableListOf<ThongBaoSupabaseItem>()
    private val henGio = Handler(Looper.getMainLooper())
    private var dangHienThi = false
    private val nhipPolling = object : Runnable {
        override fun run() {
            if (dangHienThi && laSupabase) {
                taiThongBaoSupabase()
                henGio.postDelayed(this, 5_000L)
            }
        }
    }

    private val laSupabase get() = PhienTaiXe.laCheDoSupabase(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        giaoDien = ActivityTaiXeThongBaoBinding.inflate(layoutInflater)
        setContentView(giaoDien.root)
        kho = KhoThongBaoMau(this)
        khoChuyen = KhoDuLieuTrangChuMau(this)
        ViewCompat.setOnApplyWindowInsetsListener(giaoDien.goc) { view, insets ->
            val vien = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(vien.left, vien.top, vien.right, vien.bottom)
            insets
        }
        giaoDien.quayLai.setOnClickListener { finish() }
        giaoDien.docTatCa.setOnClickListener {
            if (laSupabase) {
                danhSachSupabase = danhSachSupabase.map { it.copy(daDoc = true) }.toMutableList()
                veDanhSach()
                val taiXeId = PhienTaiXe.layTaiXeId(this)
                lifecycleScope.launch {
                    runCatching { KhoDuLieuDriverSupabase.danhDauDocTatCaThongBao(taiXeId) }
                }
            } else {
                kho.docTatCa(cacThongBao)
                veDanhSach()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        dangHienThi = true
        if (laSupabase) {
            taiThongBaoSupabase()
            henGio.removeCallbacks(nhipPolling)
            henGio.postDelayed(nhipPolling, 5_000L)
        } else {
            veDanhSach()
        }
    }

    override fun onStop() {
        dangHienThi = false
        henGio.removeCallbacks(nhipPolling)
        super.onStop()
    }

    private fun taiThongBaoSupabase() {
        val taiXeId = PhienTaiXe.layTaiXeId(this)
        lifecycleScope.launch {
            runCatching { KhoDuLieuDriverSupabase.taiThongBao(taiXeId) }
                .onSuccess {
                    danhSachSupabase = it.toMutableList()
                    veDanhSach()
                }
                .onFailure { veDanhSach() }
        }
    }

    private fun veDanhSach(): Unit = with(giaoDien) {
        val dungSupabase = laSupabase
        cacThongBao = if (dungSupabase) danhSachSupabase.map { it.thongBao } else kho.danhSach()
        val daDocTheoMa = if (dungSupabase) danhSachSupabase.associate { it.thongBao.ma to it.daDoc } else emptyMap()

        danhSach.removeAllViews()
        trong.isVisible = cacThongBao.isEmpty()
        vungCuon.isVisible = cacThongBao.isNotEmpty()
        docTatCa.isEnabled = cacThongBao.any { tb ->
            if (dungSupabase) daDocTheoMa[tb.ma] != true else !kho.daDoc(tb.ma)
        }
        docTatCa.alpha = if (docTatCa.isEnabled) 1f else .45f

        cacThongBao.forEach { thongBao ->
            val hang = ItemTaiXeThongBaoBinding.inflate(layoutInflater, danhSach, false)
            val daDoc = if (dungSupabase) daDocTheoMa[thongBao.ma] == true else kho.daDoc(thongBao.ma)
            hang.noiDung.text = thongBao.noiDung
            hang.noiDung.typeface = if (daDoc) Typeface.DEFAULT else Typeface.DEFAULT_BOLD
            hang.thoiGian.text = thoiGian(thongBao.thoiDiem)
            hang.chamChuaDoc.isVisible = !daDoc
            hang.root.setBackgroundColor(mau(if (daDoc) R.color.tai_xe_trang else R.color.tai_xe_xanh_nhat))
            val icon = when (thongBao.loai) {
                LoaiThongBao.DE_NGHI -> R.drawable.tai_xe_ic_don
                LoaiThongBao.DANG_GIAO -> R.drawable.tai_xe_ic_xe
                LoaiThongBao.HOAN_THANH -> R.drawable.tai_xe_ic_thanh_cong
                LoaiThongBao.HUY -> R.drawable.tai_xe_ic_canh_bao
            }
            val nen = when (thongBao.loai) {
                LoaiThongBao.DE_NGHI -> Color.rgb(255, 251, 235)
                LoaiThongBao.HUY -> Color.rgb(255, 241, 242)
                else -> mau(R.color.tai_xe_xanh_nhat)
            }
            hang.bieuTuong.setImageResource(icon)
            hang.bieuTuong.backgroundTintList = ColorStateList.valueOf(nen)
            hang.bieuTuong.imageTintList = when (thongBao.loai) {
                LoaiThongBao.DE_NGHI -> ColorStateList.valueOf(Color.rgb(245, 158, 11))
                LoaiThongBao.DANG_GIAO -> ColorStateList.valueOf(mau(R.color.tai_xe_xanh))
                else -> null
            }
            hang.root.setOnClickListener {
                if (dungSupabase) {
                    danhSachSupabase = danhSachSupabase.map { item ->
                        if (item.thongBao.ma == thongBao.ma) item.copy(daDoc = true) else item
                    }.toMutableList()
                    veDanhSach()
                    lifecycleScope.launch {
                        runCatching { KhoDuLieuDriverSupabase.danhDauDaDocThongBao(thongBao.ma) }
                    }
                } else {
                    kho.danhDauDoc(thongBao.ma)
                    veDanhSach()
                }
                moThongBao(thongBao)
            }
            danhSach.addView(hang.root)
            danhSach.addView(View(this@ThongBaoActivity).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, resources.displayMetrics.density.toInt().coerceAtLeast(1))
                setBackgroundColor(mau(R.color.tai_xe_vien_xam))
            })
        }
    }

    private fun moThongBao(thongBao: ThongBaoTaiXe) {
        if (laSupabase) {
            when (thongBao.loai) {
                LoaiThongBao.DE_NGHI -> {
                    startActivity(Intent(this, TrangChuActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    finish()
                }
                LoaiThongBao.DANG_GIAO -> {
                    val dangChay = KhoDuLieuDriverSupabase.chuyenHienTaiCache
                    if (dangChay == null || (thongBao.maDich.isNotBlank() && dangChay.maLuot != thongBao.maDich)) {
                        hienThongBao(R.string.tai_xe_tb_chuyen_khong_con); return
                    }
                    startActivity(Intent(this, DonGiaoActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    finish()
                }
                LoaiThongBao.HOAN_THANH -> {
                    if (thongBao.maDich.isBlank()) { hienThongBao(R.string.tai_xe_tb_chua_co_lich_su); return }
                    startActivity(Intent(this, ChiTietLichSuActivity::class.java)
                        .putExtra("ma_luot_chuyen", thongBao.maDich)
                        .putExtra("tu_thong_bao", true)
                        .putExtra("tab_nguon", intent.getIntExtra("tab_nguon", R.id.tab_tai_khoan)))
                }
                LoaiThongBao.HUY -> hienThongBao(R.string.tai_xe_tb_huy_chua_co_chi_tiet)
            }
            return
        }

        when (thongBao.loai) {
            LoaiThongBao.DE_NGHI -> {
                val conHan = khoChuyen.nhanDon && !khoChuyen.coChuyen && khoChuyen.deNghi().any {
                    it.ma == thongBao.maDich && it.hetHanLuc == thongBao.hetHanLuc
                }
                if (!conHan) { hienThongBao(R.string.tai_xe_tb_de_nghi_khong_con); return }
                startActivity(Intent(this, TrangChuActivity::class.java)
                    .putExtra("ma_de_nghi_tu_thong_bao", thongBao.maDich)
                    .putExtra("han_de_nghi_tu_thong_bao", thongBao.hetHanLuc)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                finish()
            }
            LoaiThongBao.DANG_GIAO -> {
                if (!khoChuyen.coChuyen || khoChuyen.maLuotHienTai != thongBao.maDich) {
                    hienThongBao(R.string.tai_xe_tb_chuyen_khong_con); return
                }
                startActivity(Intent(this, DonGiaoActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                finish()
            }
            LoaiThongBao.HOAN_THANH -> {
                val coLichSu = thongBao.maDich.isNotBlank() && khoChuyen.lichSuGiaoHang().any {
                    it.maLuot == thongBao.maDich && it.trangThai == TrangThaiLichSu.HOAN_THANH
                }
                if (!coLichSu) { hienThongBao(R.string.tai_xe_tb_chua_co_lich_su); return }
                startActivity(Intent(this, ChiTietLichSuActivity::class.java)
                    .putExtra("ma_luot_chuyen", thongBao.maDich)
                    .putExtra("tu_thong_bao", true)
                    .putExtra("tab_nguon", intent.getIntExtra("tab_nguon", R.id.tab_tai_khoan)))
            }
            LoaiThongBao.HUY -> hienThongBao(R.string.tai_xe_tb_huy_chua_co_chi_tiet)
        }
    }

    private fun thoiGian(luc: Long): String {
        val cach = (System.currentTimeMillis() - luc).coerceAtLeast(0)
        return when {
            cach < 60000 -> getString(R.string.tai_xe_tb_vua_xong)
            cach < 3600000 -> getString(R.string.tai_xe_tb_phut_truoc, cach / 60000)
            cach < 86400000 -> getString(R.string.tai_xe_tb_gio_truoc, cach / 3600000)
            else -> DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm").withZone(ZoneId.of("Asia/Ho_Chi_Minh")).format(Instant.ofEpochMilli(luc))
        }
    }
    private fun mau(id: Int) = ContextCompat.getColor(this, id)
    private fun hienThongBao(id: Int) = Toast.makeText(this, id, Toast.LENGTH_SHORT).show()

    companion object {
        fun moTu(man: Activity, tabNguon: Int) {
            man.startActivity(Intent(man, ThongBaoActivity::class.java).putExtra("tab_nguon", tabNguon))
        }
    }
}
