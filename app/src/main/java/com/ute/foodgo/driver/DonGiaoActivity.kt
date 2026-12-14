package com.ute.foodgo.driver

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTaiXeDonGiaoBinding
import com.ute.foodgo.databinding.ItemTaiXeDiemGiaoBinding
import com.ute.foodgo.databinding.ItemTaiXeDonLayHangBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class DonGiaoActivity : AppCompatActivity() {
    private lateinit var giaoDien: ActivityTaiXeDonGiaoBinding
    private lateinit var kho: KhoDuLieuTrangChuMau
    private lateinit var gps: QuanLyGpsTaiXe
    private lateinit var banDoOsmCtrl: BoDieuKhienBanDoOsm

    private var hienHoanThanh = false
    private var lanXacNhanCuoi = 0L
    private var chuyenSupabase: ChuyenDangChay? = null
    private var dangXuLy = false
    private var viTriHienTai: ViTriTaiXe = QuanLyGpsTaiXe.VI_TRI_MAC_DINH
    private var tuyenJob: Job? = null
    private var daHoiQuyenGps = false

    private val laSupabase get() = PhienTaiXe.laCheDoSupabase(this)

    private val xinQuyenGps = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { ketQua ->
        val duocCap = ketQua[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            ketQua[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (duocCap) {
            batDauGps()
            thongBao(R.string.tai_xe_da_dinh_vi_gps)
        } else {
            thongBao(R.string.tai_xe_chua_cap_quyen_gps)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        giaoDien = ActivityTaiXeDonGiaoBinding.inflate(layoutInflater)
        setContentView(giaoDien.root)
        kho = KhoDuLieuTrangChuMau(this)
        gps = QuanLyGpsTaiXe(this)
        banDoOsmCtrl = BoDieuKhienBanDoOsm(this, giaoDien.banDoOsm).apply { khoiTao() }

        hienHoanThanh = savedInstanceState?.getBoolean("hien_hoan_thanh") ?: false
        daHoiQuyenGps = savedInstanceState?.getBoolean("da_hoi_quyen_gps") ?: false

        ViewCompat.setOnApplyWindowInsetsListener(giaoDien.goc) { view, insets ->
            val vien = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(vien.left, vien.top, vien.right, 0)
            insets
        }
        giaoDien.quayLai.setOnClickListener { veTrangChu() }
        giaoDien.trong.veTrangChu.setOnClickListener { veTrangChu() }
        giaoDien.dauTrang.thongBao.setOnClickListener { ThongBaoActivity.moTu(this, R.id.tab_don_giao) }
        giaoDien.dinhVi.setOnClickListener {
            if (laSupabase) {
                if (!gps.coQuyenViTri()) {
                    xinQuyenGps.launch(arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    ))
                } else {
                    viTriHienTai = gps.layViTriHienTai()
                    banDoOsmCtrl.canGiuaTaiXe()
                    capNhatBanDoOsm()
                    thongBao(if (viTriHienTai.laGpsThat) R.string.tai_xe_da_dinh_vi_gps else R.string.tai_xe_chua_cap_quyen_gps)
                }
            } else {
                giaoDien.banDo.invalidate()
                thongBao(R.string.tai_xe_vi_tri_mau)
            }
        }
        giaoDien.chiDuong.setOnClickListener { moChiDuongBanDoNgoai() }
        giaoDien.baoCaoChoXuLy.setOnClickListener { xemBaoCaoSuCoDaGui() }
        giaoDien.goiQuan.setOnClickListener {
            val so = (if (laSupabase) {
                chuyenSupabase?.donLayHangKeTiep?.soDienThoaiQuan?.takeIf { it.isNotBlank() }
                    ?: chuyenSupabase?.deNghi?.soDienThoaiQuan
            } else kho.chuyenVuaNhan?.soDienThoaiQuan)
                ?.replace(" ", "")?.ifBlank { "0236000000" } ?: "0236000000"
            moLienHe("tel", so)
        }
        giaoDien.goiKhach.setOnClickListener { lienHeKhach(false) }
        giaoDien.nhanTin.setOnClickListener { lienHeKhach(true) }
        giaoDien.suCo.setOnClickListener {
            if (laSupabase) {
                val chuyen = chuyenSupabase
                if (chuyen != null && chuyen.buocGiao != BuocGiaoHang.HOAN_THANH &&
                    supportFragmentManager.findFragmentByTag(HopThoaiBaoSuCo.THE) == null
                ) {
                    HopThoaiBaoSuCo.tao(chuyen.maLuot, chuyen.buocGiao).showNow(supportFragmentManager, HopThoaiBaoSuCo.THE)
                }
            } else {
                val chuyen = kho.chuyenVuaNhan
                if (kho.coChuyen && chuyen != null && supportFragmentManager.findFragmentByTag(HopThoaiBaoSuCo.THE) == null) {
                    HopThoaiBaoSuCo.tao(chuyen.ma, kho.buocGiao).showNow(supportFragmentManager, HopThoaiBaoSuCo.THE)
                }
            }
        }
        supportFragmentManager.setFragmentResultListener(HopThoaiBaoSuCo.KET_QUA, this) { _, _ ->
            if (laSupabase) taiChuyenSupabase() else veNoiDung()
        }
        supportFragmentManager.setFragmentResultListener(HopThoaiTongKetChuyen.VE_TRANG_CHU, this) { _, _ -> veTrangChu() }
        giaoDien.xacNhan.setOnClickListener { thucHienBuoc() }
        giaoDien.dieuHuong.root.selectedItemId = R.id.tab_don_giao
        giaoDien.dieuHuong.root.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.tab_don_giao -> true
                R.id.tab_trang_chu -> { veTrangChu(); false }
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
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = veTrangChu()
        })

        if (laSupabase && !gps.coQuyenViTri() && !daHoiQuyenGps) {
            daHoiQuyenGps = true
            xinQuyenGps.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ))
        }
    }

    override fun onStart() {
        super.onStart()
        if (laSupabase) batDauGps()
    }

    override fun onResume() {
        super.onResume()
        giaoDien.banDoOsm.onResume()
        if (laSupabase) {
            KhoDuLieuDriverSupabase.hoSoCache?.let { giaoDien.dauTrang.tenTaiXe.text = it.hoTen }
            taiChuyenSupabase()
        } else {
            veNoiDung()
        }
    }

    override fun onPause() {
        giaoDien.banDoOsm.onPause()
        super.onPause()
    }

    override fun onStop() {
        gps.dungTheoDoi()
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("hien_hoan_thanh", hienHoanThanh)
        outState.putBoolean("da_hoi_quyen_gps", daHoiQuyenGps)
        super.onSaveInstanceState(outState)
    }

    private fun batDauGps() {
        gps.batDauTheoDoi { viTri ->
            viTriHienTai = viTri
            capNhatBanDoOsm()
            if (viTri.laGpsThat) {
                lifecycleScope.launch {
                    KhoDuLieuDriverSupabase.capNhatViTriGps(
                        PhienTaiXe.layTaiXeId(this@DonGiaoActivity),
                        viTri.viDo,
                        viTri.kinhDo,
                    )
                }
            }
        }
    }

    private fun taiChuyenSupabase() {
        val taiXeId = PhienTaiXe.layTaiXeId(this)
        lifecycleScope.launch {
            runCatching {
                val dangChay = KhoDuLieuDriverSupabase.taiChuyenHienTai(taiXeId)
                if (dangChay != null) {
                    dangChay
                } else if (hienHoanThanh) {
                    KhoDuLieuDriverSupabase.chuyenVuaHoanThanhCache
                } else null
            }.onSuccess { ketQua ->
                chuyenSupabase = ketQua
                veNoiDung()
            }.onFailure {
                chuyenSupabase = KhoDuLieuDriverSupabase.chuyenHienTaiCache
                veNoiDung()
            }
        }
    }

    private fun veNoiDung() = with(giaoDien) {
        val dungSupabase = laSupabase
        val sb = chuyenSupabase
        val chuyen = if (dungSupabase) sb?.deNghi else kho.chuyenVuaNhan
        val buoc = if (dungSupabase) (sb?.buocGiao ?: BuocGiaoHang.DEN_QUAN) else kho.buocGiao
        val coChuyen = if (dungSupabase) (sb != null && sb.buocGiao != BuocGiaoHang.HOAN_THANH) else kho.coChuyen
        val hienChuyen = chuyen != null && (coChuyen || (hienHoanThanh && buoc == BuocGiaoHang.HOAN_THANH))

        dauTrang.root.isVisible = !hienChuyen
        trong.root.isVisible = !hienChuyen
        tieuDeChuyen.isVisible = hienChuyen
        noiDung.isVisible = hienChuyen
        hanhDong.isVisible = hienChuyen
        if (!hienChuyen || chuyen == null || chuyen.cacDon.isEmpty()) return@with

        banDoOsm.isVisible = dungSupabase
        banDo.isVisible = !dungSupabase
        chiDuong.isVisible = dungSupabase
        if (!dungSupabase) nhanBanDo.setText(R.string.tai_xe_ban_do_mau)

        val xong = buoc == BuocGiaoHang.HOAN_THANH
        val dangLay = buoc == BuocGiaoHang.LAY_HANG
        val dangGiao = buoc == BuocGiaoHang.GIAO_HANG
        baoCaoChoXuLy.isVisible = !xong && (if (dungSupabase) sb?.coBaoCaoChoXuLy == true else kho.coBaoCaoChoXuLy)
        val diem = if (xong) chuyen.cacDon.lastIndex else (if (dungSupabase) sb!!.diemDangGiao else kho.diemDangGiao)
        val don = chuyen.cacDon[diem]
        val soDonDaGiao = if (dungSupabase) sb!!.soDonDaGiao else kho.soDonDaGiao

        val giaoChungMotKhach = chuyen.laGhepDaQuan || chuyen.cungMotKhach
        val tongCanThuChuyen = chuyen.cacDon.sumOf { it.canThu }

        maChuyen.text = if (chuyen.ghep) getString(R.string.tai_xe_ma_chuyen, chuyen.maHienThi)
            else getString(R.string.tai_xe_ma_don, don.ma)
        trangThaiChuyen.setText(trangThaiTheoBuoc(buoc))
        loaiChuyen.text = when {
            chuyen.laGhepDaQuan -> "Chuyến ghép đa quán (${chuyen.cacDon.size} quán)"
            chuyen.ghep -> getString(R.string.tai_xe_ghep)
            else -> getString(R.string.tai_xe_hoa_toc)
        }
        huongDan.text = when {
            chuyen.laGhepDaQuan && buoc == BuocGiaoHang.DEN_QUAN ->
                "Đi lấy món lần lượt tại ${chuyen.tenCacQuanTomTat}, sau đó giao cùng lúc cho 1 khách."
            chuyen.laGhepDaQuan && dangLay ->
                "Tick xác nhận sau khi nhận đủ món ở từng quán (mỗi quán hoàn tất sẽ tự báo cho khách)."
            giaoChungMotKhach && dangGiao ->
                "Giao cùng lúc ${chuyen.cacDon.size} đơn (${chuyen.tenCacQuanTomTat}) cho khách ${don.tenKhach}."
            dangLay -> getString(R.string.tai_xe_huong_dan_lay)
            dangGiao && chuyen.ghep -> getString(R.string.tai_xe_huong_dan_giao)
            else -> getString(R.string.tai_xe_tom_tat_tien_do, getString(trangThaiTheoBuoc(buoc)), soDonDaGiao, chuyen.cacDon.size)
        }

        if (dungSupabase) {
            capNhatBanDoOsm()
        } else {
            banDo.hienThi(buoc, diem, chuyen.ghep)
            khoangCachQuan.setText(R.string.tai_xe_khoang_cach_quan)
        }

        veTienDo(buoc)
        cacDiemGiao.removeAllViews()
        cacDiemGiao.isVisible = chuyen.ghep && !giaoChungMotKhach && (dangGiao || xong)
        if (cacDiemGiao.isVisible) chuyen.cacDon.forEachIndexed { viTri, diemGiao ->
            val hang = ItemTaiXeDiemGiaoBinding.inflate(layoutInflater, cacDiemGiao, false)
            val daGiaoDiem = if (dungSupabase) diemGiao.daGiao else kho.daGiao(viTri)
            hang.tenKhach.text = getString(R.string.tai_xe_diem_va_khach, viTri + 1, diemGiao.tenKhach)
            hang.maDon.text = getString(R.string.tai_xe_ma_don, diemGiao.ma)
            hang.diaChi.text = diemGiao.diaChi
            hang.trangThai.setText(when {
                daGiaoDiem -> R.string.tai_xe_da_giao
                dangGiao && viTri == diem -> R.string.tai_xe_diem_hien_tai
                else -> R.string.tai_xe_cho_giao
            })
            hang.tienThu.text = if (diemGiao.daThanhToan) getString(R.string.tai_xe_da_tra_truoc) else
                getString(if (daGiaoDiem) R.string.tai_xe_da_thu_tien else R.string.tai_xe_tien_can_thu, tien(diemGiao.canThu))
            if (dangGiao && viTri == diem) hang.root.backgroundTintList = ColorStateList.valueOf(mau(R.color.tai_xe_xanh_nhat))
            cacDiemGiao.addView(hang.root)
        }

        thongTinQuan.isVisible = !dangGiao && !xong
        quanSanSang.isVisible = dangLay
        val quanTiepTheo = sb?.donLayHangKeTiep
        if (chuyen.laGhepDaQuan && quanTiepTheo != null) {
            val soDaLay = chuyen.cacDon.count { it.daLayHang }
            tenQuan.text = if (dangLay) {
                "Quán cần lấy ($soDaLay/${chuyen.cacDon.size}): ${quanTiepTheo.tenQuan}"
            } else {
                chuyen.tenCacQuanTomTat
            }
            diaChiQuan.text = if (dangLay) quanTiepTheo.diaChiQuan else chuyen.diaChiQuan
        } else {
            tenQuan.text = chuyen.tenQuan
            diaChiQuan.text = chuyen.diaChiQuan
        }

        cacDonLayHang.removeAllViews()
        cacDonLayHang.isVisible = dangLay
        if (dangLay) chuyen.cacDon.forEachIndexed { viTri, donLay ->
            val hang = ItemTaiXeDonLayHangBinding.inflate(layoutInflater, cacDonLayHang, false)
            hang.maDon.text = if (chuyen.laGhepDaQuan) {
                "Quán ${viTri + 1}: ${donLay.tenQuan.ifBlank { chuyen.tenQuan }} · #${donLay.ma}"
            } else {
                getString(R.string.tai_xe_ma_don, donLay.ma)
            }
            hang.monAn.text = buildString {
                if (chuyen.laGhepDaQuan && donLay.diaChiQuan.isNotBlank()) {
                    append("Địa chỉ: ${donLay.diaChiQuan}\n")
                }
                append(donLay.monAn)
            }
            hang.nhanXanh.isVisible = donLay.khongLayNhua
            hang.daNhanDu.text = if (chuyen.laGhepDaQuan) {
                "Đã lấy đủ món tại ${donLay.tenQuan.ifBlank { "Quán ${viTri + 1}" }}"
            } else {
                getString(R.string.tai_xe_xac_nhan_du_hang)
            }
            hang.daNhanDu.isChecked = if (dungSupabase) donLay.daLayHang else kho.daLay(viTri)
            hang.daNhanDu.setOnCheckedChangeListener { _, daNhan ->
                if (dungSupabase) {
                    capNhatDaLaySupabase(viTri, donLay.ma, daNhan)
                } else {
                    kho.danhDauLay(viTri, daNhan)
                    capNhatNut()
                }
            }
            cacDonLayHang.addView(hang.root)
        }

        thongTinKhach.isVisible = dangGiao
        tenKhach.text = don.tenKhach
        soDienThoai.text = don.soDienThoai
        diaChiKhach.text = don.diaChi
        tieuDeMon.isVisible = !dangLay && !xong
        monDonHienTai.isVisible = !dangLay && !xong
        monDonHienTai.text = if (dangGiao && !giaoChungMotKhach) {
            don.monAn
        } else {
            chuyen.cacDon.joinToString("\n\n") { itemDon ->
                val tieuDeItem = if (chuyen.laGhepDaQuan) {
                    "${itemDon.tenQuan.ifBlank { chuyen.tenQuan }} · #${itemDon.ma}"
                } else {
                    getString(R.string.tai_xe_ma_don, itemDon.ma)
                }
                "$tieuDeItem\n${itemDon.monAn}"
            }
        }
        val thuNhapHienThi = if (dangGiao && chuyen.ghep && !giaoChungMotKhach) don.thuNhapTaiXe else chuyen.thuNhapDuKien
        thuNhap.text = getString(when {
            xong -> R.string.tai_xe_thu_nhap_da_nhan
            dangGiao && !giaoChungMotKhach -> R.string.tai_xe_thu_nhap_don_hien_tai
            else -> R.string.tai_xe_du_kien_nhan
        }, tien(thuNhapHienThi))
        canThu.text = when {
            xong -> getString(R.string.tai_xe_da_thu_tien, tien(tongCanThuChuyen))
            dangGiao && giaoChungMotKhach && tongCanThuChuyen == 0 -> getString(R.string.tai_xe_da_tra_truoc)
            dangGiao && giaoChungMotKhach -> getString(R.string.tai_xe_tong_can_thu, tien(tongCanThuChuyen))
            dangGiao && don.daThanhToan -> getString(R.string.tai_xe_da_tra_truoc)
            dangGiao -> getString(R.string.tai_xe_tien_can_thu, tien(don.canThu))
            else -> getString(R.string.tai_xe_tong_can_thu, tien(tongCanThuChuyen))
        }

        xacNhanThuTien.setOnCheckedChangeListener(null)
        val tienCanThuHienTai = if (giaoChungMotKhach) tongCanThuChuyen else don.canThu
        xacNhanThuTien.isVisible = dangGiao && tienCanThuHienTai > 0
        xacNhanThuTien.text = getString(R.string.tai_xe_xac_nhan_da_thu, tien(tienCanThuHienTai))
        xacNhanThuTien.isChecked = if (dungSupabase) {
            if (giaoChungMotKhach) chuyen.cacDon.filter { it.canThu > 0 }.all { it.daThuTienMat } else don.daThuTienMat
        } else kho.daThu(diem)
        xacNhanThuTien.setOnCheckedChangeListener { _, daThu ->
            if (dungSupabase) {
                if (giaoChungMotKhach) {
                    capNhatDaThuTatCaSupabase(daThu)
                } else {
                    capNhatDaThuSupabase(diem, don.ma, daThu)
                }
            } else {
                kho.danhDauThu(diem, daThu)
                capNhatNut()
            }
        }
        ketQua.isVisible = xong
        ketQua.text = getString(R.string.tai_xe_hoan_tat_so_don, chuyen.cacDon.size)
        suCo.isVisible = !xong
        capNhatNut()
    }

    private fun capNhatBanDoOsm() {
        val sb = chuyenSupabase ?: return
        val chuyen = sb.deNghi
        val buoc = sb.buocGiao
        val diem = if (buoc == BuocGiaoHang.HOAN_THANH) chuyen.cacDon.lastIndex else sb.diemDangGiao
        val mocTuyen = buildList {
            add(GeoPoint(viTriHienTai.viDo, viTriHienTai.kinhDo))
            if (buoc == BuocGiaoHang.DEN_QUAN || buoc == BuocGiaoHang.LAY_HANG) {
                if (chuyen.laGhepDaQuan) {
                    val cacQuanChuaLay = chuyen.cacDon.filter { !it.daLayHang }.ifEmpty { listOf(chuyen.cacDon.last()) }
                    cacQuanChuaLay.forEach { add(GeoPoint(it.viDoQuan, it.kinhDoQuan)) }
                } else {
                    add(GeoPoint(chuyen.viDoQuan, chuyen.kinhDoQuan))
                }
            } else if (chuyen.laGhepDaQuan || chuyen.cungMotKhach) {
                val kh = chuyen.cacDon.first()
                add(GeoPoint(kh.viDo, kh.kinhDo))
            } else {
                val donChuaGiao = chuyen.cacDon.drop(diem).ifEmpty { listOf(chuyen.cacDon.last()) }
                donChuaGiao.forEach { add(GeoPoint(it.viDo, it.kinhDo)) }
            }
        }

        tuyenJob?.cancel()
        tuyenJob = lifecycleScope.launch {
            val ketQua = DichVuTuyenDuongOsrm.layTuyenDuong(mocTuyen)
            banDoOsmCtrl.hienThiTuyen(viTriHienTai, chuyen, buoc, diem, ketQua.cacDiem)
            val chuKc = QuanLyGpsTaiXe.dinhDangKhoangCach(ketQua.khoangCachKm)
            giaoDien.nhanBanDo.text = getString(
                if (viTriHienTai.laGpsThat) R.string.tai_xe_ban_do_osm_gps else R.string.tai_xe_ban_do_osm_cho_gps,
                chuKc,
                ketQua.thoiGianPhut,
            )
            if (buoc == BuocGiaoHang.DEN_QUAN || buoc == BuocGiaoHang.LAY_HANG) {
                giaoDien.khoangCachQuan.text = getString(R.string.tai_xe_khoang_cach_thuc_te, chuKc, ketQua.thoiGianPhut)
            }
        }
    }

    private fun capNhatDaLaySupabase(viTri: Int, donId: String, daLay: Boolean) {
        val sb = chuyenSupabase ?: return
        val donCu = sb.deNghi.cacDon.getOrNull(viTri)
        val dsMoi = sb.deNghi.cacDon.mapIndexed { idx, d -> if (idx == viTri) d.copy(daLayHang = daLay) else d }
        chuyenSupabase = sb.copy(deNghi = sb.deNghi.copy(cacDon = dsMoi))
        capNhatQuanLayKeTiep()
        capNhatNut()
        capNhatBanDoOsm()
        lifecycleScope.launch {
            runCatching { KhoDuLieuDriverSupabase.capNhatDaLayDon(donId, daLay, donCu) }
        }
    }

    private fun capNhatQuanLayKeTiep() {
        val chuyen = chuyenSupabase ?: return
        if (!chuyen.deNghi.laGhepDaQuan || chuyen.buocGiao != BuocGiaoHang.LAY_HANG) return
        val cacDon = chuyen.deNghi.cacDon
        val soDaLay = cacDon.count { it.daLayHang }
        val tiepTheo = chuyen.donLayHangKeTiep
        giaoDien.tenQuan.text = if (soDaLay == cacDon.size) {
            "Đã lấy đủ $soDaLay/${cacDon.size} quán"
        } else {
            "Quán cần lấy ($soDaLay/${cacDon.size}): ${tiepTheo?.tenQuan.orEmpty()}"
        }
        giaoDien.diaChiQuan.text = tiepTheo?.diaChiQuan ?: chuyen.deNghi.diaChiQuan
    }

    private fun capNhatDaThuTatCaSupabase(daThu: Boolean) {
        val sb = chuyenSupabase ?: return
        val dsMoi = sb.deNghi.cacDon.map { d -> if (d.canThu > 0) d.copy(daThuTienMat = daThu) else d }
        chuyenSupabase = sb.copy(deNghi = sb.deNghi.copy(cacDon = dsMoi))
        capNhatNut()
        lifecycleScope.launch {
            dsMoi.filter { it.canThu > 0 }.forEach { d ->
                runCatching { KhoDuLieuDriverSupabase.capNhatDaThuTien(d.ma, daThu) }
            }
        }
    }

    private fun capNhatDaThuSupabase(viTri: Int, donId: String, daThu: Boolean) {
        val sb = chuyenSupabase ?: return
        val dsMoi = sb.deNghi.cacDon.mapIndexed { idx, d -> if (idx == viTri) d.copy(daThuTienMat = daThu) else d }
        chuyenSupabase = sb.copy(deNghi = sb.deNghi.copy(cacDon = dsMoi))
        capNhatNut()
        lifecycleScope.launch {
            runCatching { KhoDuLieuDriverSupabase.capNhatDaThuTien(donId, daThu) }
        }
    }

    private fun capNhatNut() {
        val dungSupabase = laSupabase
        val sb = chuyenSupabase
        val chuyen = if (dungSupabase) sb?.deNghi else kho.chuyenVuaNhan
        if (chuyen == null) return
        val buoc = if (dungSupabase) sb!!.buocGiao else kho.buocGiao
        val diem = if (dungSupabase) sb!!.diemDangGiao else kho.diemDangGiao

        val giaoChungMotKhach = chuyen.laGhepDaQuan || chuyen.cungMotKhach
        giaoDien.xacNhan.text = when (buoc) {
            BuocGiaoHang.DEN_QUAN -> if (chuyen.laGhepDaQuan) "Đã đến quán · Bắt đầu lấy món" else getString(R.string.tai_xe_da_den_quan)
            BuocGiaoHang.LAY_HANG -> if (chuyen.laGhepDaQuan) "Đã lấy đủ ${chuyen.cacDon.size} quán · Bắt đầu giao" else getString(R.string.tai_xe_da_lay_hang)
            BuocGiaoHang.GIAO_HANG -> when {
                giaoChungMotKhach -> "Xác nhận giao thành công (${chuyen.cacDon.size} quán)"
                chuyen.ghep -> getString(R.string.tai_xe_xac_nhan_giao_diem, diem + 1)
                else -> getString(R.string.tai_xe_giao_thanh_cong)
            }
            BuocGiaoHang.HOAN_THANH -> getString(R.string.tai_xe_xem_tong_ket)
        }
        giaoDien.xacNhan.isEnabled = !dangXuLy && when (buoc) {
            BuocGiaoHang.LAY_HANG -> if (dungSupabase) chuyen.cacDon.all { it.daLayHang } else chuyen.cacDon.indices.all { kho.daLay(it) }
            BuocGiaoHang.GIAO_HANG -> {
                if (giaoChungMotKhach && dungSupabase) {
                    val donCod = chuyen.cacDon.filter { it.canThu > 0 }
                    donCod.isEmpty() || donCod.all { it.daThuTienMat }
                } else {
                    val don = chuyen.cacDon[diem]
                    don.canThu == 0 || (if (dungSupabase) don.daThuTienMat else kho.daThu(diem))
                }
            }
            else -> true
        }
    }

    private fun thucHienBuoc() {
        val bayGio = SystemClock.elapsedRealtime()
        if (bayGio - lanXacNhanCuoi < 600 || dangXuLy) return
        if (laSupabase) {
            thucHienBuocSupabase(bayGio)
        } else {
            thucHienBuocMock(bayGio)
        }
    }

    private fun thucHienBuocSupabase(bayGio: Long) {
        val sb = chuyenSupabase ?: return
        val buoc = sb.buocGiao
        if (buoc == BuocGiaoHang.HOAN_THANH) { moTongKetChuyen(); return }

        dangXuLy = true
        capNhatNut()
        val taiXeId = PhienTaiXe.layTaiXeId(this)
        lifecycleScope.launch {
            runCatching {
                when (buoc) {
                    BuocGiaoHang.DEN_QUAN -> KhoDuLieuDriverSupabase.xacNhanDenQuan(sb) to false
                    BuocGiaoHang.LAY_HANG -> KhoDuLieuDriverSupabase.xacNhanBatDauGiao(sb, taiXeId) to false
                    BuocGiaoHang.GIAO_HANG -> {
                        if (sb.deNghi.laGhepDaQuan || sb.deNghi.cungMotKhach) {
                            val daThu = sb.deNghi.cacDon.filter { it.canThu > 0 }.all { it.daThuTienMat }
                            KhoDuLieuDriverSupabase.xacNhanGiaoTatCaChoMotKhach(taiXeId, sb, daThu)
                        } else {
                            val don = sb.deNghi.cacDon[sb.diemDangGiao]
                            KhoDuLieuDriverSupabase.xacNhanGiaoDon(taiXeId, sb, don, don.daThuTienMat)
                        }
                    }
                    else -> sb to false
                }
            }.onSuccess { (chuyenMoi, xongCaChuyen) ->
                dangXuLy = false
                lanXacNhanCuoi = bayGio
                chuyenSupabase = chuyenMoi
                hienHoanThanh = xongCaChuyen || chuyenMoi.buocGiao == BuocGiaoHang.HOAN_THANH
                if (buoc == BuocGiaoHang.GIAO_HANG && !hienHoanThanh) {
                    thongBao(R.string.tai_xe_da_xac_nhan_diem)
                }
                veNoiDung()
                giaoDien.noiDung.scrollTo(0, 0)
                if (hienHoanThanh) moTongKetChuyen()
            }.onFailure {
                dangXuLy = false
                thongBao(R.string.tai_xe_du_lieu_khong_hop_le)
                taiChuyenSupabase()
            }
        }
    }

    private fun thucHienBuocMock(bayGio: Long) {
        val buoc = kho.buocGiao
        if (buoc == BuocGiaoHang.HOAN_THANH) { moTongKetChuyen(); return }
        val thanhCong = when (buoc) {
            BuocGiaoHang.DEN_QUAN -> kho.denQuan()
            BuocGiaoHang.LAY_HANG -> kho.batDauGiao()
            BuocGiaoHang.GIAO_HANG -> kho.giaoDiemHienTai()
            else -> false
        }
        if (thanhCong) {
            lanXacNhanCuoi = bayGio
            hienHoanThanh = kho.buocGiao == BuocGiaoHang.HOAN_THANH
            if (buoc == BuocGiaoHang.GIAO_HANG && !hienHoanThanh) thongBao(R.string.tai_xe_da_xac_nhan_diem)
            veNoiDung()
            giaoDien.noiDung.scrollTo(0, 0)
            if (hienHoanThanh) moTongKetChuyen()
        } else {
            thongBao(R.string.tai_xe_du_lieu_khong_hop_le)
            veNoiDung()
        }
    }

    private fun moTongKetChuyen() {
        val maChuyen = if (laSupabase) {
            val sb = chuyenSupabase ?: KhoDuLieuDriverSupabase.chuyenVuaHoanThanhCache ?: return
            if (sb.buocGiao != BuocGiaoHang.HOAN_THANH) return
            sb.maLuot
        } else {
            val chuyen = kho.chuyenVuaNhan ?: return
            if (kho.coChuyen || kho.buocGiao != BuocGiaoHang.HOAN_THANH ||
                !chuyen.cacDon.indices.all { kho.daGiao(it) }) return
            chuyen.ma
        }
        if (!supportFragmentManager.isStateSaved && supportFragmentManager.findFragmentByTag(HopThoaiTongKetChuyen.THE) == null) {
            HopThoaiTongKetChuyen.tao(maChuyen).showNow(supportFragmentManager, HopThoaiTongKetChuyen.THE)
        }
    }

    private fun veTienDo(buoc: BuocGiaoHang) = with(giaoDien.tienDo) {
        val cacBuoc = listOf(buoc1, buoc2, buoc3, buoc4)
        val cacNhan = listOf(nhan1, nhan2, nhan3, nhan4)
        cacBuoc.forEachIndexed { i, hinh ->
            val daQua = i < buoc.ordinal || buoc == BuocGiaoHang.HOAN_THANH
            val dangO = i <= buoc.ordinal
            hinh.text = if (daQua) "✓" else (i + 1).toString()
            hinh.backgroundTintList = ColorStateList.valueOf(mau(if (dangO) R.color.tai_xe_xanh else R.color.tai_xe_xam))
            hinh.setTextColor(mau(if (dangO) R.color.tai_xe_trang else R.color.tai_xe_chu_phu))
            cacNhan[i].setTextColor(mau(if (dangO) R.color.tai_xe_xanh else R.color.tai_xe_chu_phu))
        }
    }

    private fun lienHeKhach(nhanTin: Boolean) {
        val don = if (laSupabase) {
            val sb = chuyenSupabase ?: return
            if (sb.buocGiao != BuocGiaoHang.GIAO_HANG) return
            sb.deNghi.cacDon.getOrNull(sb.diemDangGiao) ?: return
        } else {
            if (!kho.coChuyen || kho.buocGiao != BuocGiaoHang.GIAO_HANG) return
            kho.chuyenVuaNhan?.cacDon?.getOrNull(kho.diemDangGiao) ?: return
        }
        moLienHe(if (nhanTin) "smsto" else "tel", don.soDienThoai.replace(" ", ""))
    }

    private fun moLienHe(kieu: String, so: String) {
        try {
            startActivity(Intent(if (kieu == "tel") Intent.ACTION_DIAL else Intent.ACTION_SENDTO, Uri.parse("$kieu:$so")))
        } catch (_: ActivityNotFoundException) { thongBao(R.string.tai_xe_khong_co_ung_dung) }
    }

    private fun moChiDuongBanDoNgoai() {
        val sb = chuyenSupabase ?: return
        val chuyen = sb.deNghi
        val (viDo, kinhDo, nhan) = if (sb.buocGiao == BuocGiaoHang.DEN_QUAN || sb.buocGiao == BuocGiaoHang.LAY_HANG) {
            val quanKe = sb.donLayHangKeTiep
            if (chuyen.laGhepDaQuan && quanKe != null) {
                Triple(quanKe.viDoQuan, quanKe.kinhDoQuan, quanKe.tenQuan.ifBlank { chuyen.tenQuan })
            } else {
                Triple(chuyen.viDoQuan, chuyen.kinhDoQuan, chuyen.tenQuan)
            }
        } else {
            val don = chuyen.cacDon.getOrNull(sb.diemDangGiao) ?: chuyen.cacDon.last()
            Triple(don.viDo, don.kinhDo, don.diaChi.ifBlank { don.tenKhach })
        }
        val uriChiDuong = Uri.parse("google.navigation:q=$viDo,$kinhDo")
        val uriBanDo = Uri.parse("geo:$viDo,$kinhDo?q=$viDo,$kinhDo(${Uri.encode(nhan)})")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uriChiDuong))
        } catch (_: ActivityNotFoundException) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uriBanDo))
            } catch (_: ActivityNotFoundException) {
                thongBao(R.string.tai_xe_khong_co_ung_dung)
            }
        }
    }

    private fun xemBaoCaoSuCoDaGui() {
        if (!laSupabase) return
        val chuyenId = chuyenSupabase?.maLuot ?: return
        lifecycleScope.launch {
            val danhSach = runCatching {
                KhoDuLieuDriverSupabase.taiBaoCaoSuCoTheoChuyen(chuyenId)
            }.getOrDefault(emptyList())
            if (danhSach.isEmpty() || isFinishing) return@launch
            val dinhDang = DateTimeFormatter.ofPattern("dd/MM · HH:mm", Locale.forLanguageTag("vi-VN"))
                .withZone(ZoneId.of("Asia/Ho_Chi_Minh"))
            val noiDung = danhSach.joinToString("\n\n") { bc ->
                val phamVi = if (bc.phamVi == "ca_chuyen") getString(R.string.tai_xe_ca_chuyen) else "#${bc.phamVi}"
                val trangThai = when (bc.trangThai) {
                    "DANG_XU_LY" -> getString(R.string.tai_xe_su_co_trang_thai_dang)
                    "DA_XU_LY" -> getString(R.string.tai_xe_su_co_trang_thai_xong)
                    else -> getString(R.string.tai_xe_su_co_trang_thai_cho)
                }
                val lyDo = when (bc.lyDo) {
                    "xe" -> getString(R.string.tai_xe_ly_do_xe)
                    "khach" -> getString(R.string.tai_xe_ly_do_khach)
                    "quan" -> getString(R.string.tai_xe_ly_do_quan)
                    else -> getString(R.string.tai_xe_ly_do_khac)
                }
                val gio = if (bc.taoLuc > 0) dinhDang.format(Instant.ofEpochMilli(bc.taoLuc)) else ""
                buildString {
                    append("$phamVi · $trangThai")
                    if (gio.isNotBlank()) append(" ($gio)")
                    append("\nLý do: $lyDo")
                    if (bc.ghiChu.isNotBlank()) append("\nGhi chú: ${bc.ghiChu}")
                }
            }
            AlertDialog.Builder(this@DonGiaoActivity)
                .setTitle(R.string.tai_xe_danh_sach_su_co_tieu_de)
                .setMessage(noiDung)
                .setPositiveButton(R.string.tai_xe_dong_bao_cao, null)
                .show()
        }
    }

    private fun veTrangChu() {
        startActivity(Intent(this, TrangChuActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        finish()
    }

    private fun trangThaiTheoBuoc(buoc: BuocGiaoHang) = when (buoc) {
        BuocGiaoHang.DEN_QUAN -> R.string.tai_xe_dang_den_quan
        BuocGiaoHang.LAY_HANG -> R.string.tai_xe_dang_lay_hang
        BuocGiaoHang.GIAO_HANG -> R.string.tai_xe_dang_giao_hang
        BuocGiaoHang.HOAN_THANH -> R.string.tai_xe_da_hoan_thanh
    }

    private fun tien(so: Int) = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(so) + "đ"
    private fun mau(id: Int) = ContextCompat.getColor(this, id)
    private fun dangPhatTrien() = thongBao(R.string.tai_xe_dang_phat_trien)
    private fun thongBao(id: Int) = Toast.makeText(this, id, Toast.LENGTH_SHORT).show()
}
