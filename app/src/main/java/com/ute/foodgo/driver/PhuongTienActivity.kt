package com.ute.foodgo.driver

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTaiXePhuongTienBinding
import com.ute.foodgo.databinding.ItemTaiXeThongTinPhuongTienBinding

class PhuongTienActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val gd = ActivityTaiXePhuongTienBinding.inflate(layoutInflater)
        setContentView(gd.root)
        ViewCompat.setOnApplyWindowInsetsListener(gd.goc) { view, insets ->
            val vien = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(vien.left, vien.top, vien.right, 0)
            insets
        }
        ganThongTin(gd.loaiXe, R.string.tai_xe_loai_phuong_tien, R.string.tai_xe_xe_may)
        ganThongTin(gd.hangXe, R.string.tai_xe_hang_xe, R.string.tai_xe_honda)
        ganThongTin(gd.dongXe, R.string.tai_xe_dong_xe, R.string.tai_xe_wave_alpha)
        ganThongTin(gd.bienSo, R.string.tai_xe_nhan_bien_so, R.string.tai_xe_bien_so)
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

    private fun ganThongTin(hang: ItemTaiXeThongTinPhuongTienBinding, nhan: Int, giaTri: Int) {
        hang.nhan.setText(nhan)
        hang.giaTri.setText(giaTri)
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
