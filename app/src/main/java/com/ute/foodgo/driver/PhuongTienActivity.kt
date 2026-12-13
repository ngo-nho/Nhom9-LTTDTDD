package com.ute.foodgo.driver

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTaiXePhuongTienBinding
import com.ute.foodgo.databinding.ItemTaiXeThongTinPhuongTienBinding
import kotlinx.coroutines.launch

class PhuongTienActivity : AppCompatActivity() {
    private lateinit var gd: ActivityTaiXePhuongTienBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        gd = ActivityTaiXePhuongTienBinding.inflate(layoutInflater)
        setContentView(gd.root)
        ViewCompat.setOnApplyWindowInsetsListener(gd.goc) { view, insets ->
            val vien = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(vien.left, vien.top, vien.right, 0)
            insets
        }
        ganThongTin(gd.loaiXe, R.string.tai_xe_loai_phuong_tien, getString(R.string.tai_xe_xe_may))
        ganThongTin(gd.hangXe, R.string.tai_xe_hang_xe, getString(R.string.tai_xe_honda))
        ganThongTin(gd.dongXe, R.string.tai_xe_dong_xe, getString(R.string.tai_xe_wave_alpha))
        ganThongTin(gd.bienSo, R.string.tai_xe_nhan_bien_so, getString(R.string.tai_xe_bien_so))
        gd.quayLai.setOnClickListener { finish() }
        gd.dauTrang.thongBao.setOnClickListener { ThongBaoActivity.moTu(this, R.id.tab_tai_khoan) }
        gd.lienHeQuanTri.setOnClickListener {
            if (supportFragmentManager.findFragmentByTag(HopThoaiLienHeQuanTri.THE) == null) {
                HopThoaiLienHeQuanTri().showNow(supportFragmentManager, HopThoaiLienHeQuanTri.THE)
            }
        }
        gd.dieuHuong.root.selectedItemId = R.id.tab_tai_khoan
        gd.dieuHuong.root.setOnItemSelectedListener { moTheoTab(it.itemId); false }
        gd.dieuHuong.root.setOnItemReselectedListener { moTheoTab(it.itemId) }
    }

    override fun onResume() {
        super.onResume()
        if (PhienTaiXe.laCheDoSupabase(this)) {
            KhoDuLieuDriverSupabase.hoSoCache?.let { hienThi(it) }
            lifecycleScope.launch {
                val taiXeId = PhienTaiXe.layTaiXeId(this@PhuongTienActivity)
                runCatching { KhoDuLieuDriverSupabase.taiHoSo(taiXeId) }
                    .onSuccess { hienThi(it) }
            }
        }
    }

    private fun hienThi(hoSo: HoSoTaiXe) {
        gd.dauTrang.tenTaiXe.text = hoSo.hoTen
        ganThongTin(gd.loaiXe, R.string.tai_xe_loai_phuong_tien, hoSo.loaiPhuongTien.ifBlank { getString(R.string.tai_xe_xe_may) })
        ganThongTin(gd.hangXe, R.string.tai_xe_hang_xe, hoSo.hangXe.ifBlank { getString(R.string.tai_xe_honda) })
        ganThongTin(gd.dongXe, R.string.tai_xe_dong_xe, hoSo.dongXe.ifBlank { getString(R.string.tai_xe_wave_alpha) })
        ganThongTin(gd.bienSo, R.string.tai_xe_nhan_bien_so, hoSo.bienSo.ifBlank { getString(R.string.tai_xe_bien_so) })
    }

    private fun ganThongTin(hang: ItemTaiXeThongTinPhuongTienBinding, nhan: Int, giaTri: String) {
        hang.nhan.setText(nhan)
        hang.giaTri.text = giaTri
    }

    private fun moTheoTab(id: Int) {
        val lop = when (id) {
            R.id.tab_trang_chu -> TrangChuActivity::class.java
            R.id.tab_don_giao -> DonGiaoActivity::class.java
            R.id.tab_thu_nhap -> ThuNhapActivity::class.java
            R.id.tab_tai_khoan -> TaiKhoanActivity::class.java
            else -> return
        }
        startActivity(Intent(this, lop).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        if (id == R.id.tab_trang_chu || id == R.id.tab_tai_khoan) finish()
    }
}
