package com.ute.foodgo.driver

import android.os.Bundle
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.ute.foodgo.BuildConfig
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTaiXeTrangChuBinding
import com.ute.foodgo.databinding.ItemTaiXeDeNghiChuyenBinding
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil

class TrangChuActivity : AppCompatActivity() {
    private lateinit var giaoDien: ActivityTaiXeTrangChuBinding
    private lateinit var kho: KhoDuLieuTrangChuMau
    private val henGio = Handler(Looper.getMainLooper())
    private val cacCard = linkedMapOf<String, Pair<DeNghiChuyen, ItemTaiXeDeNghiChuyenBinding>>()
    private var trangThai = TrangThaiTrangChu.SAN_SANG
    private var loiLanDau = false
    private var giuDangTai = false
    private var dangHienThi = false
    private var maDeNghiTuThongBao: String? = null
    private var hanDeNghiTuThongBao = 0L
    private val xongTai = Runnable {
        trangThai = if (loiLanDau) TrangThaiTrangChu.LOI else TrangThaiTrangChu.SAN_SANG
        loiLanDau = false
        veNoiDung()
    }
    private val nhipDem = object : Runnable {
        override fun run() {
            capNhatDemNguoc()
            henGio.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        giaoDien = ActivityTaiXeTrangChuBinding.inflate(layoutInflater)
        setContentView(giaoDien.root)
        ViewCompat.setOnApplyWindowInsetsListener(giaoDien.goc) { view, insets ->
            val vien = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            // BottomNavigationView already applies the bottom system inset itself.
            // Applying it here too leaves a second empty strip below the tabs.
            view.setPadding(vien.left, vien.top, vien.right, 0)
            insets
        }
        kho = KhoDuLieuTrangChuMau(this)
        maDeNghiTuThongBao = if (savedInstanceState != null) savedInstanceState.getString("ma_tu_thong_bao")
            else intent.getStringExtra("ma_de_nghi_tu_thong_bao")
        hanDeNghiTuThongBao = savedInstanceState?.getLong("han_tu_thong_bao") ?: intent.getLongExtra("han_de_nghi_tu_thong_bao", 0)
        supportFragmentManager.setFragmentResultListener(HopThoaiNhanChuyen.KET_QUA, this) { _, ketQua ->
            val ma = ketQua.getString("ma") ?: return@setFragmentResultListener
            val han = ketQua.getLong("han")
            if (ketQua.getString("hanh_dong") == "nhan") {
                if (kho.nhanChuyen(ma, han)) {
                    henGio.removeCallbacks(xongTai)
                    trangThai = TrangThaiTrangChu.SAN_SANG
                    veNoiDung()
                    thongBao(R.string.tai_xe_da_nhan_chuyen_mau)
                } else {
                    veNoiDung()
                    HopThoaiNhanChuyen.khongConKhaDung().show(supportFragmentManager, HopThoaiNhanChuyen.THE)
                }
            } else if (ketQua.getString("hanh_dong") == "tu_choi") {
                kho.boQua(ma)
                veNoiDung()
                thongBao(R.string.tai_xe_da_bo_qua)
            }
        }
        val kichBan = if (BuildConfig.DEBUG) intent.getStringExtra("kich_ban") else null
        if (savedInstanceState == null && kichBan in KICH_BAN) kho.chonKichBan(kichBan!!)
        if (savedInstanceState == null && BuildConfig.DEBUG && intent.hasExtra("thong_bao_trong")) {
            KhoThongBaoMau(this).datCheDoTrong(intent.getBooleanExtra("thong_bao_trong", false))
        }
        trangThai = savedInstanceState?.getString("trang_thai")?.let { TrangThaiTrangChu.valueOf(it) }
            ?: if (kho.nhanDon && !kho.coChuyen) TrangThaiTrangChu.DANG_TAI else TrangThaiTrangChu.SAN_SANG
        loiLanDau = savedInstanceState?.getBoolean("loi_lan_dau") ?: (kichBan == "loi")
        giuDangTai = savedInstanceState?.getBoolean("giu_dang_tai") ?: (kichBan == "dang_tai")
        giaoDien.nhanDon.isChecked = kho.nhanDon
        giaoDien.nhanDon.setOnCheckedChangeListener { _, bat ->
            kho.nhanDon = bat
            henGio.removeCallbacks(xongTai)
            giuDangTai = false
            trangThai = if (bat && !kho.coChuyen) TrangThaiTrangChu.DANG_TAI else TrangThaiTrangChu.SAN_SANG
            veNoiDung()
            henTaiNeuCan()
        }
        giaoDien.thuLai.setOnClickListener {
            trangThai = TrangThaiTrangChu.DANG_TAI
            veNoiDung()
            henTaiNeuCan()
        }
        giaoDien.dauTrang.thongBao.setOnClickListener { startActivity(Intent(this, ThongBaoActivity::class.java)) }
        giaoDien.chuyenDangThucHien.tiepTuc.setOnClickListener { moDonGiao() }
        giaoDien.dieuHuong.root.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.tab_trang_chu -> true
                R.id.tab_don_giao -> { moDonGiao(); false }
                R.id.tab_tai_khoan -> {
                    startActivity(Intent(this, TaiKhoanActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    false
                }
                R.id.tab_thu_nhap -> {
                    startActivity(Intent(this, ThuNhapActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    false
                }
                else -> { dangPhatTrien(); false }
            }
        }
        giaoDien.dieuHuong.root.setOnItemReselectedListener { }
        veNoiDung()
    }

    override fun onStart() {
        super.onStart()
        dangHienThi = true
        veNoiDung()
        henTaiNeuCan()
        henGio.post(nhipDem)
    }
    override fun onStop() {
        dangHienThi = false
        henGio.removeCallbacksAndMessages(null)
        super.onStop()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("ma_tu_thong_bao", maDeNghiTuThongBao)
        outState.putLong("han_tu_thong_bao", hanDeNghiTuThongBao)
        outState.putString("trang_thai", trangThai.name)
        outState.putBoolean("loi_lan_dau", loiLanDau)
        outState.putBoolean("giu_dang_tai", giuDangTai)
        super.onSaveInstanceState(outState)
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        maDeNghiTuThongBao = intent.getStringExtra("ma_de_nghi_tu_thong_bao")
        hanDeNghiTuThongBao = intent.getLongExtra("han_de_nghi_tu_thong_bao", 0)
    }
    override fun onPostResume() {
        super.onPostResume()
        val ma = maDeNghiTuThongBao ?: return
        maDeNghiTuThongBao = null
        if (supportFragmentManager.findFragmentByTag(HopThoaiNhanChuyen.THE) != null) return
        val deNghi = if (kho.nhanDon && !kho.coChuyen) kho.deNghi().firstOrNull {
            it.ma == ma && it.hetHanLuc == hanDeNghiTuThongBao
        } else null
        if (deNghi == null) thongBao(R.string.tai_xe_tb_de_nghi_khong_con)
        else HopThoaiNhanChuyen.tao(deNghi).showNow(supportFragmentManager, HopThoaiNhanChuyen.THE)
    }
    private fun henTaiNeuCan() {
        henGio.removeCallbacks(xongTai)
        if (dangHienThi && kho.nhanDon && !kho.coChuyen && trangThai == TrangThaiTrangChu.DANG_TAI && !giuDangTai) {
            henGio.postDelayed(xongTai, 900)
        }
    }

    private fun veNoiDung() = with(giaoDien) {
        soChuyenHomNay.text = kho.chuyenHomNay.toString()
        thuNhapHomNay.text = getString(R.string.tai_xe_thu_nhap_rut_gon, kho.thuNhapHomNay / 1000)
        val bat = kho.nhanDon
        khungNhanDon.setBackgroundResource(if (bat) R.drawable.tai_xe_nen_truc_tuyen else R.drawable.tai_xe_nen_nghi)
        trangThaiNhanDon.setText(if (bat) R.string.tai_xe_truc_tuyen else R.string.tai_xe_dang_nghi)
        trangThaiNhanDon.setTextColor(mau(if (bat) R.color.tai_xe_trang else R.color.tai_xe_chu))
        moTaNhanDon.setText(when {
            kho.coChuyen && bat -> R.string.tai_xe_cho_het_chuyen
            kho.coChuyen -> R.string.tai_xe_ngung_nhan
            bat -> R.string.tai_xe_dang_nhan
            else -> R.string.tai_xe_goi_y_bat
        })
        moTaNhanDon.setTextColor(mau(if (bat) R.color.tai_xe_trang else R.color.tai_xe_chu_phu))
        chuyenDangThucHien.root.isVisible = kho.coChuyen
        val daNhan = kho.chuyenVuaNhan
        chuyenDangThucHien.loaiChuyenDangThucHien.setText(
            if (daNhan?.ghep == false) R.string.tai_xe_hoa_toc else R.string.tai_xe_ghep
        )
        chuyenDangThucHien.tienDoChuyen.text = if (daNhan != null)
            getString(R.string.tai_xe_tom_tat_tien_do, getString(when (kho.buocGiao) {
                BuocGiaoHang.DEN_QUAN -> R.string.tai_xe_dang_den_quan
                BuocGiaoHang.LAY_HANG -> R.string.tai_xe_dang_lay_hang
                BuocGiaoHang.GIAO_HANG -> R.string.tai_xe_dang_giao_hang
                BuocGiaoHang.HOAN_THANH -> R.string.tai_xe_da_hoan_thanh
            }), kho.soDonDaGiao, daNhan.cacDon.size)
        else getString(R.string.tai_xe_tien_do_mau)
        tieuDeDanhSach.isVisible = bat && !kho.coChuyen
        danhSach.removeAllViews()
        cacCard.clear()
        if (bat && !kho.coChuyen && trangThai == TrangThaiTrangChu.SAN_SANG) kho.deNghi().forEach { themCard(it) }
        danhSach.isVisible = cacCard.isNotEmpty()
        trangThaiNoiDung.isVisible = !kho.coChuyen && cacCard.isEmpty()
        dangTai.isVisible = bat && trangThai == TrangThaiTrangChu.DANG_TAI
        hinhTrangThai.isVisible = !dangTai.isVisible
        thuLai.isVisible = bat && trangThai == TrangThaiTrangChu.LOI
        tieuDeTrangThai.setText(when {
            !bat -> R.string.tai_xe_ban_dang_nghi
            trangThai == TrangThaiTrangChu.DANG_TAI -> R.string.tai_xe_dang_tai
            trangThai == TrangThaiTrangChu.LOI -> R.string.tai_xe_loi_tai
            else -> R.string.tai_xe_chua_co_chuyen
        })
        moTaTrangThai.isVisible = !dangTai.isVisible
        moTaTrangThai.setText(when {
            !bat -> R.string.tai_xe_moi_bat
            trangThai == TrangThaiTrangChu.LOI -> R.string.tai_xe_loi_goi_y
            else -> R.string.tai_xe_cho_chuyen
        })
        capNhatDemNguoc()
    }

    private fun themCard(deNghi: DeNghiChuyen) {
        val card = ItemTaiXeDeNghiChuyenBinding.inflate(layoutInflater, giaoDien.danhSach, false)
        card.loaiChuyen.setText(if (deNghi.ghep) R.string.tai_xe_ghep else R.string.tai_xe_hoa_toc)
        card.tenQuan.setText(if (deNghi.ghep) R.string.tai_xe_quan_ghep else R.string.tai_xe_quan_don)
        card.khoangCach.setText(if (deNghi.ghep) R.string.tai_xe_khoang_cach_ghep else R.string.tai_xe_khoang_cach_don)
        card.loTrinh.setText(if (deNghi.ghep) R.string.tai_xe_tuyen_ghep else R.string.tai_xe_tuyen_don)
        val tien = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"))
            .format(if (deNghi.ghep) 12000 else 15000) + "đ"
        card.thuNhap.text = getString(R.string.tai_xe_du_kien_nhan, tien)
        card.boQua.setOnClickListener {
            if (kiemTraDeNghi(deNghi)) {
                kho.boQua(deNghi.ma)
                veNoiDung()
                thongBao(R.string.tai_xe_da_bo_qua)
            }
        }
        val xem = View.OnClickListener {
            if (kiemTraDeNghi(deNghi) && supportFragmentManager.findFragmentByTag(HopThoaiNhanChuyen.THE) == null) {
                HopThoaiNhanChuyen.tao(deNghi).show(supportFragmentManager, HopThoaiNhanChuyen.THE)
            }
        }
        card.xemChuyen.setOnClickListener(xem)
        card.root.setOnClickListener(xem)
        giaoDien.danhSach.addView(card.root)
        cacCard[deNghi.ma] = deNghi to card
    }
    private fun kiemTraDeNghi(deNghi: DeNghiChuyen): Boolean = when {
        kho.coChuyen -> { thongBao(R.string.tai_xe_dang_co_chuyen); false }
        !kho.nhanDon -> false
        deNghi.hetHanLuc <= System.currentTimeMillis() -> {
            veNoiDung(); thongBao(R.string.tai_xe_het_han); false
        }
        else -> true
    }
    private fun capNhatDemNguoc() {
        (supportFragmentManager.findFragmentByTag(HopThoaiNhanChuyen.THE) as? HopThoaiNhanChuyen)?.capNhatThoiGian()
        val bayGio = System.currentTimeMillis()
        val hetHan = cacCard.values.filter { it.first.hetHanLuc <= bayGio }
        hetHan.forEach { (deNghi, card) ->
            giaoDien.danhSach.removeView(card.root)
            cacCard.remove(deNghi.ma)
        }
        cacCard.values.forEach { (deNghi, card) ->
            val giay = ceil((deNghi.hetHanLuc - bayGio) / 1000.0).toLong().coerceAtLeast(0)
            val chu = String.format(Locale.ROOT, "%02d:%02d", giay / 60, giay % 60)
            if (card.demNguoc.text.toString() != chu) {
                card.demNguoc.text = chu
                card.demNguoc.contentDescription = getString(R.string.tai_xe_con_thoi_gian, chu)
            }
        }
        if (hetHan.isNotEmpty() && cacCard.isEmpty()) {
            giaoDien.danhSach.isVisible = false
            giaoDien.trangThaiNoiDung.isVisible = true
            giaoDien.tieuDeTrangThai.setText(R.string.tai_xe_chua_co_chuyen)
            giaoDien.moTaTrangThai.setText(R.string.tai_xe_cho_chuyen)
        }
    }
    private fun mau(id: Int) = ContextCompat.getColor(this, id)
    private fun moDonGiao() { startActivity(Intent(this, DonGiaoActivity::class.java)) }
    private fun dangPhatTrien() = thongBao(R.string.tai_xe_dang_phat_trien)
    private fun thongBao(id: Int) = Toast.makeText(this, id, Toast.LENGTH_SHORT).show()

    companion object {
        private val KICH_BAN = setOf("dang_nghi", "co_don", "trong", "loi", "dang_tai", "dang_giao")
    }
}
