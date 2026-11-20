package com.ute.foodgo.driver

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTaiXeDonGiaoBinding
import com.ute.foodgo.databinding.ItemTaiXeDiemGiaoBinding
import com.ute.foodgo.databinding.ItemTaiXeDonLayHangBinding
import java.text.NumberFormat
import java.util.Locale

class DonGiaoActivity : AppCompatActivity() {
    private lateinit var giaoDien: ActivityTaiXeDonGiaoBinding
    private lateinit var kho: KhoDuLieuTrangChuMau
    private var hienHoanThanh = false
    private var lanXacNhanCuoi = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        giaoDien = ActivityTaiXeDonGiaoBinding.inflate(layoutInflater)
        setContentView(giaoDien.root)
        kho = KhoDuLieuTrangChuMau(this)
        hienHoanThanh = savedInstanceState?.getBoolean("hien_hoan_thanh") ?: false
        ViewCompat.setOnApplyWindowInsetsListener(giaoDien.goc) { view, insets ->
            val vien = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(vien.left, vien.top, vien.right, 0)
            insets // BottomNavigationView handles the bottom inset once.
        }
        giaoDien.quayLai.setOnClickListener { veTrangChu() }
        giaoDien.trong.veTrangChu.setOnClickListener { veTrangChu() }
        giaoDien.dauTrang.thongBao.setOnClickListener { startActivity(Intent(this, ThongBaoActivity::class.java)) }
        giaoDien.dinhVi.setOnClickListener {
            giaoDien.banDo.invalidate()
            thongBao(R.string.tai_xe_vi_tri_mau)
        }
        giaoDien.goiQuan.setOnClickListener { moLienHe("tel", "0236000000") }
        giaoDien.goiKhach.setOnClickListener { lienHeKhach(false) }
        giaoDien.nhanTin.setOnClickListener { lienHeKhach(true) }
        giaoDien.suCo.setOnClickListener {
            val chuyen = kho.chuyenVuaNhan
            if (kho.coChuyen && chuyen != null && supportFragmentManager.findFragmentByTag(HopThoaiBaoSuCo.THE) == null) {
                HopThoaiBaoSuCo.tao(chuyen.ma, kho.buocGiao).showNow(supportFragmentManager, HopThoaiBaoSuCo.THE)
            }
        }
        supportFragmentManager.setFragmentResultListener(HopThoaiBaoSuCo.KET_QUA, this) { _, _ -> veNoiDung() }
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
    }

    override fun onResume() {
        super.onResume()
        veNoiDung()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("hien_hoan_thanh", hienHoanThanh)
        super.onSaveInstanceState(outState)
    }

    private fun veNoiDung() = with(giaoDien) {
        val chuyen = kho.chuyenVuaNhan
        val hienChuyen = chuyen != null && (kho.coChuyen || (hienHoanThanh && kho.buocGiao == BuocGiaoHang.HOAN_THANH))
        dauTrang.root.isVisible = !hienChuyen
        trong.root.isVisible = !hienChuyen
        tieuDeChuyen.isVisible = hienChuyen
        noiDung.isVisible = hienChuyen
        hanhDong.isVisible = hienChuyen
        if (!hienChuyen || chuyen == null) return@with

        val buoc = kho.buocGiao
        val xong = buoc == BuocGiaoHang.HOAN_THANH
        val dangLay = buoc == BuocGiaoHang.LAY_HANG
        val dangGiao = buoc == BuocGiaoHang.GIAO_HANG
        baoCaoChoXuLy.isVisible = !xong && kho.coBaoCaoChoXuLy
        val diem = if (xong) chuyen.cacDon.lastIndex else kho.diemDangGiao
        val don = chuyen.cacDon[diem]
        maChuyen.text = if (chuyen.ghep) getString(R.string.tai_xe_ma_chuyen, "GHEP1020")
            else getString(R.string.tai_xe_ma_don, don.ma)
        trangThaiChuyen.setText(when (buoc) {
            BuocGiaoHang.DEN_QUAN -> R.string.tai_xe_dang_den_quan
            BuocGiaoHang.LAY_HANG -> R.string.tai_xe_dang_lay_hang
            BuocGiaoHang.GIAO_HANG -> R.string.tai_xe_dang_giao_hang
            BuocGiaoHang.HOAN_THANH -> R.string.tai_xe_da_hoan_thanh
        })
        loaiChuyen.setText(if (chuyen.ghep) R.string.tai_xe_ghep else R.string.tai_xe_hoa_toc)
        huongDan.text = when {
            dangLay -> getString(R.string.tai_xe_huong_dan_lay)
            dangGiao && chuyen.ghep -> getString(R.string.tai_xe_huong_dan_giao)
            else -> getString(R.string.tai_xe_tom_tat_tien_do, getString(trangThaiTheoBuoc(buoc)), kho.soDonDaGiao, chuyen.cacDon.size)
        }
        banDo.hienThi(buoc, diem, chuyen.ghep)
        veTienDo(buoc)
        cacDiemGiao.removeAllViews()
        cacDiemGiao.isVisible = chuyen.ghep && (dangGiao || xong)
        if (cacDiemGiao.isVisible) chuyen.cacDon.forEachIndexed { viTri, diemGiao ->
            val hang = ItemTaiXeDiemGiaoBinding.inflate(layoutInflater, cacDiemGiao, false)
            hang.tenKhach.text = getString(R.string.tai_xe_diem_va_khach, viTri + 1, diemGiao.tenKhach)
            hang.maDon.text = getString(R.string.tai_xe_ma_don, diemGiao.ma)
            hang.diaChi.text = diemGiao.diaChi
            hang.trangThai.setText(when {
                kho.daGiao(viTri) -> R.string.tai_xe_da_giao
                dangGiao && viTri == diem -> R.string.tai_xe_diem_hien_tai
                else -> R.string.tai_xe_cho_giao
            })
            hang.tienThu.text = if (diemGiao.daThanhToan) getString(R.string.tai_xe_da_tra_truoc) else
                getString(if (kho.daGiao(viTri)) R.string.tai_xe_da_thu_tien else R.string.tai_xe_tien_can_thu, tien(diemGiao.canThu))
            if (dangGiao && viTri == diem) hang.root.backgroundTintList = ColorStateList.valueOf(mau(R.color.tai_xe_xanh_nhat))
            cacDiemGiao.addView(hang.root)
        }
        thongTinQuan.isVisible = !dangGiao && !xong
        quanSanSang.isVisible = dangLay
        tenQuan.text = chuyen.tenQuan
        diaChiQuan.text = chuyen.diaChiQuan
        cacDonLayHang.removeAllViews()
        cacDonLayHang.isVisible = dangLay
        if (dangLay) chuyen.cacDon.forEachIndexed { viTri, donLay ->
            val hang = ItemTaiXeDonLayHangBinding.inflate(layoutInflater, cacDonLayHang, false)
            hang.maDon.text = getString(R.string.tai_xe_ma_don, donLay.ma)
            hang.monAn.text = donLay.monAn
            hang.nhanXanh.isVisible = donLay.khongLayNhua
            hang.daNhanDu.isChecked = kho.daLay(viTri)
            hang.daNhanDu.setOnCheckedChangeListener { _, daNhan ->
                kho.danhDauLay(viTri, daNhan)
                capNhatNut()
            }
            cacDonLayHang.addView(hang.root)
        }
        thongTinKhach.isVisible = dangGiao
        tenKhach.text = don.tenKhach
        soDienThoai.text = don.soDienThoai
        diaChiKhach.text = don.diaChi
        tieuDeMon.isVisible = !dangLay && !xong
        monDonHienTai.isVisible = !dangLay && !xong
        monDonHienTai.text = if (dangGiao) don.monAn else chuyen.cacDon.joinToString("\n\n") {
            getString(R.string.tai_xe_ma_don, it.ma) + "\n" + it.monAn
        }
        thuNhap.text = getString(when {
            xong -> R.string.tai_xe_thu_nhap_da_nhan
            dangGiao -> R.string.tai_xe_thu_nhap_don_hien_tai
            else -> R.string.tai_xe_du_kien_nhan
        }, tien(if (dangGiao && chuyen.ghep) 6000 else chuyen.thuNhapDuKien))
        canThu.text = when {
            xong -> getString(R.string.tai_xe_da_thu_tien, tien(chuyen.cacDon.sumOf { it.canThu }))
            dangGiao && don.daThanhToan -> getString(R.string.tai_xe_da_tra_truoc)
            dangGiao -> getString(R.string.tai_xe_tien_can_thu, tien(don.canThu))
            else -> getString(R.string.tai_xe_tong_can_thu, tien(chuyen.cacDon.sumOf { it.canThu }))
        }
        xacNhanThuTien.setOnCheckedChangeListener(null)
        xacNhanThuTien.isVisible = dangGiao && don.canThu > 0
        xacNhanThuTien.text = getString(R.string.tai_xe_xac_nhan_da_thu, tien(don.canThu))
        xacNhanThuTien.isChecked = kho.daThu(diem)
        xacNhanThuTien.setOnCheckedChangeListener { _, daThu ->
            kho.danhDauThu(diem, daThu)
            capNhatNut()
        }
        ketQua.isVisible = xong
        ketQua.text = getString(R.string.tai_xe_hoan_tat_so_don, chuyen.cacDon.size)
        suCo.isVisible = !xong
        capNhatNut()
    }

    private fun capNhatNut() {
        val chuyen = kho.chuyenVuaNhan ?: return
        val buoc = kho.buocGiao
        giaoDien.xacNhan.text = when (buoc) {
            BuocGiaoHang.DEN_QUAN -> getString(R.string.tai_xe_da_den_quan)
            BuocGiaoHang.LAY_HANG -> getString(R.string.tai_xe_da_lay_hang)
            BuocGiaoHang.GIAO_HANG -> if (chuyen.ghep) getString(R.string.tai_xe_xac_nhan_giao_diem, kho.diemDangGiao + 1)
                else getString(R.string.tai_xe_giao_thanh_cong)
            BuocGiaoHang.HOAN_THANH -> getString(R.string.tai_xe_xem_tong_ket)
        }
        giaoDien.xacNhan.isEnabled = when (buoc) {
            BuocGiaoHang.LAY_HANG -> chuyen.cacDon.indices.all { kho.daLay(it) }
            BuocGiaoHang.GIAO_HANG -> chuyen.cacDon[kho.diemDangGiao].canThu == 0 || kho.daThu(kho.diemDangGiao)
            else -> true
        }
    }

    private fun thucHienBuoc() {
        val bayGio = SystemClock.elapsedRealtime()
        if (bayGio - lanXacNhanCuoi < 600) return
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
        val chuyen = kho.chuyenVuaNhan ?: return
        if (kho.coChuyen || kho.buocGiao != BuocGiaoHang.HOAN_THANH ||
            !chuyen.cacDon.indices.all { kho.daGiao(it) }) return
        if (!supportFragmentManager.isStateSaved && supportFragmentManager.findFragmentByTag(HopThoaiTongKetChuyen.THE) == null) {
            HopThoaiTongKetChuyen.tao(chuyen.ma).showNow(supportFragmentManager, HopThoaiTongKetChuyen.THE)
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
        if (!kho.coChuyen || kho.buocGiao != BuocGiaoHang.GIAO_HANG) return
        val don = kho.chuyenVuaNhan?.cacDon?.getOrNull(kho.diemDangGiao) ?: return
        moLienHe(if (nhanTin) "smsto" else "tel", don.soDienThoai.replace(" ", ""))
    }
    private fun moLienHe(kieu: String, so: String) {
        try {
            startActivity(Intent(if (kieu == "tel") Intent.ACTION_DIAL else Intent.ACTION_SENDTO, Uri.parse("$kieu:$so")))
        } catch (_: ActivityNotFoundException) { thongBao(R.string.tai_xe_khong_co_ung_dung) }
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
