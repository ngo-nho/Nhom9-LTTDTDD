package com.ute.foodgo.driver

import android.content.Intent
import android.os.Bundle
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
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.BuildConfig
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTaiXeTrangChuBinding
import com.ute.foodgo.databinding.ItemTaiXeDeNghiChuyenBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil

class TrangChuActivity : AppCompatActivity() {
    private lateinit var giaoDien: ActivityTaiXeTrangChuBinding
    private lateinit var kho: KhoDuLieuTrangChuMau
    private lateinit var gps: QuanLyGpsTaiXe
    private val henGio = Handler(Looper.getMainLooper())
    private val cacCard = linkedMapOf<String, Pair<DeNghiChuyen, ItemTaiXeDeNghiChuyenBinding>>()

    private var trangThai = TrangThaiTrangChu.SAN_SANG
    private var loiLanDau = false
    private var giuDangTai = false
    private var dangHienThi = false
    private var maDeNghiTuThongBao: String? = null
    private var hanDeNghiTuThongBao = 0L

    // Trang thai che do Supabase that
    private var dangDongBoCongTac = false
    private var taiJob: Job? = null
    private var duLieuSupabase: DuLieuTrangChuSupabase? = null

    private val laSupabase get() = PhienTaiXe.laCheDoSupabase(this)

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

    // Polling 0 dong: tu dong kiem tra don moi moi 7 giay khi truc tuyen va chua co chuyen
    private val nhipPollingSupabase = object : Runnable {
        override fun run() {
            if (dangHienThi && laSupabase) {
                val duLieu = duLieuSupabase
                if (duLieu == null || (duLieu.hoSo.dangTrucTuyen && duLieu.chuyenHienTai == null)) {
                    taiDuLieuSupabase(imLang = true)
                }
                henGio.postDelayed(this, CHU_KY_POLLING_MS)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        giaoDien = ActivityTaiXeTrangChuBinding.inflate(layoutInflater)
        setContentView(giaoDien.root)
        ViewCompat.setOnApplyWindowInsetsListener(giaoDien.goc) { view, insets ->
            val vien = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(vien.left, vien.top, vien.right, 0)
            insets
        }
        kho = KhoDuLieuTrangChuMau(this)
        gps = QuanLyGpsTaiXe(this)

        val kichBan = if (BuildConfig.DEBUG) intent.getStringExtra("kich_ban") else null
        if (savedInstanceState == null) {
            if (kichBan in KICH_BAN) {
                PhienTaiXe.datCheDoKichBanDebug(this, true)
                kho.chonKichBan(kichBan!!)
            } else if (intent.hasExtra("kich_ban") || intent.action == Intent.ACTION_MAIN) {
                PhienTaiXe.datCheDoKichBanDebug(this, false)
            } else if (PhienTaiXe.laCheDoSupabase(this).not() && BuildConfig.SUPABASE_URL.startsWith("https://") && kichBan == null) {
                // Neu mo lai app binh thuong khong truyen kich_ban, quay ve Supabase that
                PhienTaiXe.datCheDoKichBanDebug(this, false)
            }
        }
        if (savedInstanceState == null && BuildConfig.DEBUG && intent.hasExtra("thong_bao_trong")) {
            KhoThongBaoMau(this).datCheDoTrong(intent.getBooleanExtra("thong_bao_trong", false))
        }

        maDeNghiTuThongBao = if (savedInstanceState != null) savedInstanceState.getString("ma_tu_thong_bao")
            else intent.getStringExtra("ma_de_nghi_tu_thong_bao")
        hanDeNghiTuThongBao = savedInstanceState?.getLong("han_tu_thong_bao")
            ?: intent.getLongExtra("han_de_nghi_tu_thong_bao", 0)

        supportFragmentManager.setFragmentResultListener(HopThoaiNhanChuyen.KET_QUA, this) { _, ketQua ->
            val ma = ketQua.getString("ma") ?: return@setFragmentResultListener
            val han = ketQua.getLong("han")
            val hanhDong = ketQua.getString("hanh_dong")
            if (laSupabase) {
                xuLyKetQuaDeNghiSupabase(ma, hanhDong)
            } else {
                xuLyKetQuaDeNghiMock(ma, han, hanhDong)
            }
        }

        trangThai = savedInstanceState?.getString("trang_thai")?.let { TrangThaiTrangChu.valueOf(it) }
            ?: if (laSupabase || (kho.nhanDon && !kho.coChuyen)) TrangThaiTrangChu.DANG_TAI else TrangThaiTrangChu.SAN_SANG
        loiLanDau = savedInstanceState?.getBoolean("loi_lan_dau") ?: (kichBan == "loi")
        giuDangTai = savedInstanceState?.getBoolean("giu_dang_tai") ?: (kichBan == "dang_tai")

        if (!laSupabase) {
            giaoDien.nhanDon.isChecked = kho.nhanDon
        }

        giaoDien.nhanDon.setOnCheckedChangeListener { _, bat ->
            if (dangDongBoCongTac) return@setOnCheckedChangeListener
            if (laSupabase) {
                doiTrangThaiTrucTuyenSupabase(bat)
            } else {
                kho.nhanDon = bat
                henGio.removeCallbacks(xongTai)
                giuDangTai = false
                trangThai = if (bat && !kho.coChuyen) TrangThaiTrangChu.DANG_TAI else TrangThaiTrangChu.SAN_SANG
                veNoiDung()
                henTaiNeuCan()
            }
        }

        giaoDien.thuLai.setOnClickListener {
            if (laSupabase) {
                KhoDuLieuDriverSupabase.xoaBoQuaVaHanDeNghi()
                taiDuLieuSupabase(imLang = false)
            } else {
                trangThai = TrangThaiTrangChu.DANG_TAI
                veNoiDung()
                henTaiNeuCan()
            }
        }

        giaoDien.nhanNguonDuLieu.setOnClickListener {
            if (laSupabase) {
                KhoDuLieuDriverSupabase.xoaBoQuaVaHanDeNghi()
                taiDuLieuSupabase(imLang = false)
            }
        }

        giaoDien.dauTrang.thongBao.setOnClickListener { ThongBaoActivity.moTu(this, R.id.tab_trang_chu) }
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
        if (laSupabase) {
            gps.batDauTheoDoi { viTri ->
                if (viTri.laGpsThat && duLieuSupabase?.hoSo?.dangTrucTuyen == true) {
                    lifecycleScope.launch {
                        KhoDuLieuDriverSupabase.capNhatViTriGps(
                            PhienTaiXe.layTaiXeId(this@TrangChuActivity),
                            viTri.viDo,
                            viTri.kinhDo,
                        )
                    }
                }
            }
            taiDuLieuSupabase(imLang = duLieuSupabase != null)
            henGio.removeCallbacks(nhipPollingSupabase)
            henGio.postDelayed(nhipPollingSupabase, CHU_KY_POLLING_MS)
        } else {
            veNoiDung()
            henTaiNeuCan()
        }
        henGio.post(nhipDem)
    }

    override fun onStop() {
        dangHienThi = false
        gps.dungTheoDoi()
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
        val deNghi = if (laSupabase) {
            val dl = duLieuSupabase
            if (dl != null && dl.hoSo.dangTrucTuyen && dl.chuyenHienTai == null) {
                dl.cacDeNghi.firstOrNull { it.ma == ma }
            } else null
        } else {
            if (kho.nhanDon && !kho.coChuyen) kho.deNghi().firstOrNull {
                it.ma == ma && it.hetHanLuc == hanDeNghiTuThongBao
            } else null
        }
        if (deNghi == null) thongBao(R.string.tai_xe_tb_de_nghi_khong_con)
        else HopThoaiNhanChuyen.tao(deNghi).showNow(supportFragmentManager, HopThoaiNhanChuyen.THE)
    }

    private fun taiDuLieuSupabase(imLang: Boolean) {
        if (!laSupabase) return
        if (!imLang) {
            trangThai = TrangThaiTrangChu.DANG_TAI
            veNoiDung()
        }
        taiJob?.cancel()
        taiJob = lifecycleScope.launch {
            val taiXeId = PhienTaiXe.layTaiXeId(this@TrangChuActivity)
            val viTri = gps.layViTriHienTai()
            runCatching {
                KhoDuLieuDriverSupabase.taiTrangChu(taiXeId, viTri)
            }.onSuccess { ketQua ->
                duLieuSupabase = ketQua
                trangThai = TrangThaiTrangChu.SAN_SANG
                dongBoCongTac(ketQua.hoSo.dangTrucTuyen)
                veNoiDung()
            }.onFailure {
                if (!imLang || duLieuSupabase == null) {
                    trangThai = TrangThaiTrangChu.LOI
                    veNoiDung()
                }
            }
        }
    }

    private fun doiTrangThaiTrucTuyenSupabase(bat: Boolean) {
        val taiXeId = PhienTaiXe.layTaiXeId(this)
        giaoDien.nhanDon.isEnabled = false
        if (bat && duLieuSupabase?.chuyenHienTai == null) {
            trangThai = TrangThaiTrangChu.DANG_TAI
        }
        lifecycleScope.launch {
            runCatching {
                KhoDuLieuDriverSupabase.capNhatTrucTuyen(taiXeId, bat)
                KhoDuLieuDriverSupabase.taiTrangChu(taiXeId, gps.layViTriHienTai())
            }.onSuccess { ketQua ->
                duLieuSupabase = ketQua
                trangThai = TrangThaiTrangChu.SAN_SANG
                dongBoCongTac(ketQua.hoSo.dangTrucTuyen)
                giaoDien.nhanDon.isEnabled = true
                veNoiDung()
            }.onFailure {
                dongBoCongTac(!bat)
                giaoDien.nhanDon.isEnabled = true
                trangThai = TrangThaiTrangChu.LOI
                veNoiDung()
            }
        }
    }

    private fun dongBoCongTac(bat: Boolean) {
        if (giaoDien.nhanDon.isChecked == bat) return
        dangDongBoCongTac = true
        giaoDien.nhanDon.isChecked = bat
        dangDongBoCongTac = false
    }

    private fun xuLyKetQuaDeNghiSupabase(ma: String, hanhDong: String?) {
        val deNghi = duLieuSupabase?.cacDeNghi?.firstOrNull { it.ma == ma }
            ?: KhoDuLieuDriverSupabase.layDeNghiTrongCache(ma)
        if (hanhDong == "tu_choi") {
            KhoDuLieuDriverSupabase.boQuaDeNghi(ma)
            duLieuSupabase = duLieuSupabase?.let { dl ->
                dl.copy(cacDeNghi = dl.cacDeNghi.filterNot { it.ma == ma })
            }
            veNoiDung()
            thongBao(R.string.tai_xe_da_bo_qua)
            return
        }
        if (hanhDong != "nhan") return
        if (deNghi == null) {
            HopThoaiNhanChuyen.khongConKhaDung().show(supportFragmentManager, HopThoaiNhanChuyen.THE)
            taiDuLieuSupabase(imLang = true)
            return
        }
        val taiXeId = PhienTaiXe.layTaiXeId(this)
        lifecycleScope.launch {
            runCatching {
                KhoDuLieuDriverSupabase.nhanChuyen(taiXeId, deNghi)
                KhoDuLieuDriverSupabase.taiTrangChu(taiXeId, gps.layViTriHienTai())
            }.onSuccess { ketQua ->
                duLieuSupabase = ketQua
                trangThai = TrangThaiTrangChu.SAN_SANG
                veNoiDung()
                thongBao(R.string.tai_xe_da_nhan_chuyen_that)
            }.onFailure {
                taiDuLieuSupabase(imLang = true)
                if (!supportFragmentManager.isStateSaved) {
                    HopThoaiNhanChuyen.khongConKhaDung().show(supportFragmentManager, HopThoaiNhanChuyen.THE)
                }
            }
        }
    }

    private fun xuLyKetQuaDeNghiMock(ma: String, han: Long, hanhDong: String?) {
        if (hanhDong == "nhan") {
            if (kho.nhanChuyen(ma, han)) {
                henGio.removeCallbacks(xongTai)
                trangThai = TrangThaiTrangChu.SAN_SANG
                veNoiDung()
                thongBao(R.string.tai_xe_da_nhan_chuyen_mau)
            } else {
                veNoiDung()
                HopThoaiNhanChuyen.khongConKhaDung().show(supportFragmentManager, HopThoaiNhanChuyen.THE)
            }
        } else if (hanhDong == "tu_choi") {
            kho.boQua(ma)
            veNoiDung()
            thongBao(R.string.tai_xe_da_bo_qua)
        }
    }

    private fun henTaiNeuCan() {
        henGio.removeCallbacks(xongTai)
        if (dangHienThi && kho.nhanDon && !kho.coChuyen && trangThai == TrangThaiTrangChu.DANG_TAI && !giuDangTai) {
            henGio.postDelayed(xongTai, 900)
        }
    }

    private fun veNoiDung() = with(giaoDien) {
        val dungSupabase = laSupabase
        val dl = duLieuSupabase

        if (dungSupabase && dl != null) {
            dauTrang.tenTaiXe.text = dl.hoSo.hoTen
            loiChao.text = getString(R.string.tai_xe_xin_chao_ten, dl.hoSo.hoTen)
            danhGiaTrangChu.text = getString(R.string.tai_xe_danh_gia_gia_tri, dl.hoSo.danhGia)
            nhanNguonDuLieu.setText(R.string.tai_xe_du_lieu_truc_tuyen)
        } else {
            dauTrang.tenTaiXe.setText(R.string.tai_xe_ten)
            loiChao.setText(R.string.tai_xe_xin_chao)
            danhGiaTrangChu.setText(R.string.tai_xe_so_danh_gia_mau)
            nhanNguonDuLieu.setText(if (dungSupabase) R.string.tai_xe_du_lieu_truc_tuyen else R.string.tai_xe_du_lieu_mau)
        }

        val chuyenHomNayGiaTri = if (dungSupabase) dl?.chuyenHomNay ?: 0 else kho.chuyenHomNay
        val thuNhapHomNayGiaTri = if (dungSupabase) dl?.thuNhapHomNay ?: 0 else kho.thuNhapHomNay
        soChuyenHomNay.text = chuyenHomNayGiaTri.toString()
        thuNhapHomNay.text = getString(R.string.tai_xe_thu_nhap_rut_gon, thuNhapHomNayGiaTri / 1000)

        val bat = if (dungSupabase) (dl?.hoSo?.dangTrucTuyen ?: nhanDon.isChecked) else kho.nhanDon
        val coChuyen = if (dungSupabase) dl?.chuyenHienTai != null else kho.coChuyen
        val chuyenHienTaiSb = dl?.chuyenHienTai
        val daNhan = if (dungSupabase) chuyenHienTaiSb?.deNghi else kho.chuyenVuaNhan
        val buocHienTai = if (dungSupabase) (chuyenHienTaiSb?.buocGiao ?: BuocGiaoHang.DEN_QUAN) else kho.buocGiao
        val soDonDaGiao = if (dungSupabase) (chuyenHienTaiSb?.soDonDaGiao ?: 0) else kho.soDonDaGiao

        khungNhanDon.setBackgroundResource(if (bat) R.drawable.tai_xe_nen_truc_tuyen else R.drawable.tai_xe_nen_nghi)
        trangThaiNhanDon.setText(if (bat) R.string.tai_xe_truc_tuyen else R.string.tai_xe_dang_nghi)
        trangThaiNhanDon.setTextColor(mau(if (bat) R.color.tai_xe_trang else R.color.tai_xe_chu))
        moTaNhanDon.setText(when {
            coChuyen && bat -> R.string.tai_xe_cho_het_chuyen
            coChuyen -> R.string.tai_xe_ngung_nhan
            bat -> R.string.tai_xe_dang_nhan
            else -> R.string.tai_xe_goi_y_bat
        })
        moTaNhanDon.setTextColor(mau(if (bat) R.color.tai_xe_trang else R.color.tai_xe_chu_phu))

        chuyenDangThucHien.root.isVisible = coChuyen
        chuyenDangThucHien.loaiChuyenDangThucHien.text = when {
            daNhan?.laGhepDaQuan == true -> "Chuyến ghép đa quán (${daNhan.cacDon.size} quán)"
            daNhan?.ghep == true -> getString(R.string.tai_xe_ghep)
            else -> getString(R.string.tai_xe_hoa_toc)
        }
        chuyenDangThucHien.tienDoChuyen.text = if (daNhan != null)
            getString(R.string.tai_xe_tom_tat_tien_do, getString(when (buocHienTai) {
                BuocGiaoHang.DEN_QUAN -> R.string.tai_xe_dang_den_quan
                BuocGiaoHang.LAY_HANG -> R.string.tai_xe_dang_lay_hang
                BuocGiaoHang.GIAO_HANG -> R.string.tai_xe_dang_giao_hang
                BuocGiaoHang.HOAN_THANH -> R.string.tai_xe_da_hoan_thanh
            }), soDonDaGiao, daNhan.cacDon.size)
        else getString(R.string.tai_xe_tien_do_mau)

        tieuDeDanhSach.isVisible = bat && !coChuyen
        danhSach.removeAllViews()
        cacCard.clear()
        val danhSachDeNghi = if (bat && !coChuyen && trangThai == TrangThaiTrangChu.SAN_SANG) {
            if (dungSupabase) dl?.cacDeNghi.orEmpty() else kho.deNghi()
        } else emptyList()
        danhSachDeNghi.forEach { themCard(it) }

        danhSach.isVisible = cacCard.isNotEmpty()
        trangThaiNoiDung.isVisible = !coChuyen && cacCard.isEmpty()
        dangTai.isVisible = (bat || (dungSupabase && dl == null)) && trangThai == TrangThaiTrangChu.DANG_TAI
        hinhTrangThai.isVisible = !dangTai.isVisible
        thuLai.isVisible = (bat || dungSupabase) && trangThai == TrangThaiTrangChu.LOI
        tieuDeTrangThai.setText(when {
            trangThai == TrangThaiTrangChu.DANG_TAI -> R.string.tai_xe_dang_tai
            trangThai == TrangThaiTrangChu.LOI -> R.string.tai_xe_loi_tai
            !bat -> R.string.tai_xe_ban_dang_nghi
            else -> R.string.tai_xe_chua_co_chuyen
        })
        moTaTrangThai.isVisible = !dangTai.isVisible
        moTaTrangThai.setText(when {
            trangThai == TrangThaiTrangChu.LOI -> R.string.tai_xe_loi_goi_y
            !bat -> R.string.tai_xe_moi_bat
            else -> R.string.tai_xe_cho_chuyen
        })
        capNhatDemNguoc()
    }

    private fun themCard(deNghi: DeNghiChuyen) {
        val card = ItemTaiXeDeNghiChuyenBinding.inflate(layoutInflater, giaoDien.danhSach, false)
        val nhanLoai = when {
            deNghi.laGhepDaQuan -> "Ghép đa quán (${deNghi.cacDon.size} quán)"
            deNghi.ghep -> getString(R.string.tai_xe_ghep)
            else -> getString(R.string.tai_xe_hoa_toc)
        }
        card.loaiChuyen.text = if (deNghi.duocAdminDieuPhoi) {
            getString(R.string.tai_xe_dieu_phoi_nhan, nhanLoai)
        } else nhanLoai
        card.tenQuan.text = deNghi.tenCacQuanTomTat
        if (laSupabase) {
            card.khoangCach.text = getString(
                R.string.tai_xe_khoang_cach_thuc_te_card,
                QuanLyGpsTaiXe.dinhDangKhoangCach(deNghi.khoangCachDenQuanKm),
                QuanLyGpsTaiXe.dinhDangKhoangCach(deNghi.khoangCachGiaoKm),
            )
        } else {
            card.khoangCach.setText(if (deNghi.ghep) R.string.tai_xe_khoang_cach_ghep else R.string.tai_xe_khoang_cach_don)
        }
        card.loTrinh.text = when {
            deNghi.laGhepDaQuan -> "Lấy ${deNghi.cacDon.size} quán → Giao 1 khách (${deNghi.cacDon.first().tenKhach})"
            deNghi.ghep -> getString(R.string.tai_xe_tuyen_ghep)
            else -> getString(R.string.tai_xe_tuyen_don)
        }
        val tien = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"))
            .format(deNghi.thuNhapDuKien) + "đ"
        card.thuNhap.text = getString(R.string.tai_xe_du_kien_nhan, tien)
        card.boQua.setOnClickListener {
            if (kiemTraDeNghi(deNghi)) {
                if (laSupabase) {
                    KhoDuLieuDriverSupabase.boQuaDeNghi(deNghi.ma)
                    duLieuSupabase = duLieuSupabase?.let { dl ->
                        dl.copy(cacDeNghi = dl.cacDeNghi.filterNot { it.ma == deNghi.ma })
                    }
                } else {
                    kho.boQua(deNghi.ma)
                }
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

    private fun kiemTraDeNghi(deNghi: DeNghiChuyen): Boolean {
        val coChuyen = if (laSupabase) duLieuSupabase?.chuyenHienTai != null else kho.coChuyen
        val dangBat = if (laSupabase) duLieuSupabase?.hoSo?.dangTrucTuyen == true else kho.nhanDon
        return when {
            coChuyen -> { thongBao(R.string.tai_xe_dang_co_chuyen); false }
            !dangBat -> false
            deNghi.hetHanLuc <= System.currentTimeMillis() -> {
                veNoiDung(); thongBao(R.string.tai_xe_het_han); false
            }
            else -> true
        }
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
        private const val CHU_KY_POLLING_MS = 7_000L
    }
}
