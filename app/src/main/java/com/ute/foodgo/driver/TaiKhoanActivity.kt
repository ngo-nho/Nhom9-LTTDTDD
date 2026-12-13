package com.ute.foodgo.driver

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.BuildConfig
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTaiXeTaiKhoanBinding
import com.ute.foodgo.databinding.ItemTaiXeMucTaiKhoanBinding
import kotlinx.coroutines.launch

class TaiKhoanActivity : AppCompatActivity() {
    private lateinit var giaoDien: ActivityTaiXeTaiKhoanBinding
    private lateinit var kho: KhoDuLieuTrangChuMau
    private val laSupabase get() = PhienTaiXe.laCheDoSupabase(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        giaoDien = ActivityTaiXeTaiKhoanBinding.inflate(layoutInflater)
        setContentView(giaoDien.root)
        kho = KhoDuLieuTrangChuMau(this)
        ViewCompat.setOnApplyWindowInsetsListener(giaoDien.goc) { view, insets ->
            val vien = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(vien.left, vien.top, vien.right, 0)
            insets
        }
        ganMuc(giaoDien.lichSu, R.string.tai_xe_lich_su_giao_hang, R.drawable.tai_xe_ic_lich_su)
        ganMuc(giaoDien.doiMatKhau, R.string.tai_xe_doi_mat_khau, R.drawable.tai_xe_ic_khoa)
        ganMuc(giaoDien.lienHeQuanTri, R.string.tai_xe_lien_he_quan_tri, R.drawable.tai_xe_ic_ho_tro)
        giaoDien.lichSu.root.setOnClickListener { startActivity(Intent(this, LichSuGiaoHangActivity::class.java)) }
        giaoDien.doiMatKhau.root.setOnClickListener {
            if (!laSupabase) {
                thongBao(R.string.tai_xe_mat_khau_chua_ket_noi)
            } else if (supportFragmentManager.findFragmentByTag(HopThoaiDoiMatKhau.THE) == null) {
                HopThoaiDoiMatKhau().showNow(supportFragmentManager, HopThoaiDoiMatKhau.THE)
            }
        }
        giaoDien.phuongTien.setOnClickListener { startActivity(Intent(this, PhuongTienActivity::class.java)) }
        giaoDien.lienHeQuanTri.root.setOnClickListener {
            if (supportFragmentManager.findFragmentByTag(HopThoaiLienHeQuanTri.THE) == null) {
                HopThoaiLienHeQuanTri().showNow(supportFragmentManager, HopThoaiLienHeQuanTri.THE)
            }
        }
        giaoDien.dauTrang.thongBao.setOnClickListener { ThongBaoActivity.moTu(this, R.id.tab_tai_khoan) }
        giaoDien.phienBan.text = getString(R.string.tai_xe_phien_ban, BuildConfig.VERSION_NAME)
        giaoDien.dangXuat.setOnClickListener {
            val dangCoChuyen = if (laSupabase) KhoDuLieuDriverSupabase.chuyenHienTaiCache != null else kho.coChuyen
            if (dangCoChuyen) {
                thongBao(R.string.tai_xe_chan_dang_xuat)
            } else if (supportFragmentManager.findFragmentByTag(HopThoaiDangXuat.THE) == null) {
                HopThoaiDangXuat().showNow(supportFragmentManager, HopThoaiDangXuat.THE)
            }
        }
        supportFragmentManager.setFragmentResultListener(HopThoaiDangXuat.KET_QUA, this) { _, _ ->
            if (laSupabase) {
                thongBao(R.string.tai_xe_da_dang_xuat_that)
                PhienTaiXe.dieuHuongSauDangXuat(this)
            } else {
                thongBao(R.string.tai_xe_da_mo_phong_dang_xuat)
                moMan(TrangChuActivity::class.java)
            }
        }
        giaoDien.dieuHuong.root.selectedItemId = R.id.tab_tai_khoan
        giaoDien.dieuHuong.root.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.tab_tai_khoan -> true
                R.id.tab_trang_chu -> { moMan(TrangChuActivity::class.java); false }
                R.id.tab_don_giao -> { moMan(DonGiaoActivity::class.java); false }
                R.id.tab_thu_nhap -> { moMan(ThuNhapActivity::class.java); false }
                else -> false
            }
        }
        giaoDien.dieuHuong.root.setOnItemReselectedListener { }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = moMan(TrangChuActivity::class.java)
        })
    }

    override fun onResume() {
        super.onResume()
        if (laSupabase) {
            giaoDien.nhanNguonDuLieu.setText(R.string.tai_xe_du_lieu_supabase)
            KhoDuLieuDriverSupabase.hoSoCache?.let { hienThiHoSo(it) }
            lifecycleScope.launch {
                val taiXeId = PhienTaiXe.layTaiXeId(this@TaiKhoanActivity)
                runCatching {
                    val hoSo = KhoDuLieuDriverSupabase.taiHoSo(taiXeId)
                    KhoDuLieuDriverSupabase.taiChuyenHienTai(taiXeId)
                    hoSo
                }.onSuccess { hienThiHoSo(it) }
            }
        } else {
            giaoDien.nhanNguonDuLieu.setText(R.string.tai_xe_du_lieu_mau)
            giaoDien.danhGia.text = SpannableString(getString(R.string.tai_xe_danh_gia_ho_so, kho.tongChuyenHoSo)).apply {
                setSpan(ForegroundColorSpan(Color.rgb(245, 158, 11)), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }

    private fun hienThiHoSo(hoSo: HoSoTaiXe) {
        giaoDien.dauTrang.tenTaiXe.text = hoSo.hoTen
        giaoDien.tenHoSo.text = hoSo.hoTen
        giaoDien.soDienThoaiHoSo.text = hoSo.soDienThoai.ifBlank { getString(R.string.tai_xe_so_dien_thoai_ho_so) }
        giaoDien.trangThaiXacMinh.isVisible = hoSo.daXacMinh
        giaoDien.tenPhuongTien.text = hoSo.tenPhuongTienDayDu
        giaoDien.bienSoXe.text = hoSo.bienSo.ifBlank { getString(R.string.tai_xe_bien_so) }
        val chuoiDanhGia = getString(R.string.tai_xe_danh_gia_ho_so_that, hoSo.danhGia, hoSo.tongChuyenHoanThanh)
        giaoDien.danhGia.text = SpannableString(chuoiDanhGia).apply {
            setSpan(ForegroundColorSpan(Color.rgb(245, 158, 11)), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    private fun ganMuc(muc: ItemTaiXeMucTaiKhoanBinding, tieuDe: Int, bieuTuong: Int) {
        muc.tieuDe.setText(tieuDe)
        muc.bieuTuong.setImageResource(bieuTuong)
        val thongDiep = when (tieuDe) {
            R.string.tai_xe_doi_mat_khau -> R.string.tai_xe_mat_khau_chua_ket_noi
            R.string.tai_xe_lien_he_quan_tri -> R.string.tai_xe_quan_tri_chua_cau_hinh
            else -> R.string.tai_xe_dang_phat_trien
        }
        muc.root.setOnClickListener { thongBao(thongDiep) }
    }
    private fun moMan(lop: Class<*>) {
        startActivity(Intent(this, lop).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        if (lop == TrangChuActivity::class.java) finish()
    }
    private fun thongBao(id: Int) = Toast.makeText(this, id, Toast.LENGTH_SHORT).show()
}
