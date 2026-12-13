
package com.ute.foodgo.chuquan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.CompoundButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityDanhSachMonAnBinding
import com.ute.foodgo.databinding.ItemMonAnBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class DanhSachMonAnActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDanhSachMonAnBinding

    private var danhMucDangChon = "Tất cả"
    private var danhSachMon = mutableListOf<MonAn>()

    private lateinit var danhSachDanhMuc: List<Pair<TextView, String>>

    private var taiDanhSachJob: Job? = null
    private var dangTaiDanhSach = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        binding = ActivityDanhSachMonAnBinding.inflate(layoutInflater)
        setContentView(binding.root)

        khoiTaoDanhMuc()
        xuLyTimKiem()
        xuLyLocDanhMuc()
        xuLyDieuHuong()
        xuLyNutThemMon()

        taiDanhSachMon()
    }

    override fun onResume() {
        super.onResume()

        if (::binding.isInitialized && !dangTaiDanhSach) {
            taiDanhSachMon()
        }
    }

    private fun xuLyNutThemMon() {
        binding.btnThemMon.setOnClickListener {
            moManHinhForm(null)
        }
    }

    private fun moManHinhForm(maMon: String?) {
        val intent = Intent(
            this,
            FormMonAnActivity::class.java
        )

        if (maMon != null) {
            intent.putExtra("MA_MON", maMon)
        }

        startActivity(intent)
    }

    private fun khoiTaoDanhMuc() {
        danhSachDanhMuc = listOf(
            binding.btnTatCa to "Tất cả",
            binding.btnCom to "Cơm",
            binding.btnBun to "Bún",
            binding.btnPho to "Phở",
            binding.btnPizza to "Pizza",
            binding.btnDoUong to "Đồ uống"
        )

        capNhatTrangThaiDanhMuc()
    }

    private fun taiDanhSachMon() {

        if (dangTaiDanhSach) return

        taiDanhSachJob?.cancel()

        taiDanhSachJob = lifecycleScope.launch {

            dangTaiDanhSach = true

            try {

                val danhSachMoi = MonAnRepository.layDanhSach(
                    this@DanhSachMonAnActivity
                )

                danhSachMon = danhSachMoi

                capNhatDanhSachMon()

            } catch (e: Exception) {

                thongBao(
                    "Không thể tải món ăn: ${e.message ?: "Lỗi kết nối"}"
                )

            } finally {
                dangTaiDanhSach = false
            }
        }
    }

    private fun xuLyTimKiem() {
        binding.edtTimMon.addTextChangedListener(
            object : android.text.TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    capNhatDanhSachMon()
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) {}
            }
        )
    }

    private fun xuLyLocDanhMuc() {
        danhSachDanhMuc.forEach { (nut, danhMuc) ->

            nut.setOnClickListener {

                danhMucDangChon = danhMuc

                capNhatTrangThaiDanhMuc()
                capNhatDanhSachMon()
            }
        }
    }

    private fun capNhatTrangThaiDanhMuc() {
        danhSachDanhMuc.forEach { (nut, danhMuc) ->

            val dangChon = danhMuc == danhMucDangChon

            nut.setBackgroundResource(
                if (dangChon) {
                    R.drawable.bg_nut_dang_ky
                } else {
                    R.drawable.bg_vai_tro_chon
                }
            )

            nut.setTextColor(
                getColor(
                    if (dangChon) {
                        android.R.color.white
                    } else {
                        R.color.green_foodgo
                    }
                )
            )

            nut.setTypeface(
                null,
                if (dangChon) {
                    android.graphics.Typeface.BOLD
                } else {
                    android.graphics.Typeface.NORMAL
                }
            )
        }
    }

    private fun capNhatDanhSachMon() {

        binding.layoutDanhSachMon.removeAllViews()

        val tuKhoa = binding.edtTimMon.text.toString().trim()

        val ketQua = danhSachMon.filter { mon ->

            val dungTuKhoa = mon.tenMon.contains(
                tuKhoa,
                ignoreCase = true
            )

            val dungDanhMuc = when (danhMucDangChon) {

                "Tất cả" -> true

                "Cơm" ->
                    mon.danhMuc == "Cơm" ||
                            mon.tenMon.contains("Cơm", true)

                "Bún" ->
                    mon.danhMuc == "Bún" ||
                            mon.tenMon.contains("Bún", true)

                "Phở" ->
                    mon.danhMuc == "Phở" ||
                            mon.tenMon.contains("Phở", true)

                "Pizza" ->
                    mon.danhMuc == "Pizza" ||
                            mon.tenMon.contains("Pizza", true)

                "Đồ uống" ->
                    mon.danhMuc == "Đồ uống" ||
                            listOf("trà", "nước", "cà phê", "sinh tố")
                                .any {
                                    mon.tenMon.contains(it, true)
                                }

                else -> mon.danhMuc == danhMucDangChon
            }

            dungTuKhoa && dungDanhMuc
        }

        ketQua.forEach { mon ->
            themTheMon(mon)
        }

        binding.tvKhongTimThay.visibility =
            if (ketQua.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun themTheMon(mon: MonAn) {

        val itemBinding = ItemMonAnBinding.inflate(
            LayoutInflater.from(this),
            binding.layoutDanhSachMon,
            false
        )

        with(itemBinding) {

            tvTenMon.text = mon.tenMon
            tvGiaMon.text = dinhDangTien(mon.gia)

            // Hiển thị ảnh mặc định trong lúc chờ tải ảnh Supabase.
            hienThiAnhMacDinh(mon, imgAnhMon)

            // Tải ảnh thật từ Supabase Storage.
            val anhUrl = mon.anhUri.trim()

            if (anhUrl.startsWith("https://") ||
                anhUrl.startsWith("http://")
            ) {
                lifecycleScope.launch {
                    MonAnImageLoader.hienThi(
                        imgAnhMon,
                        anhUrl
                    )
                }
            }

            swConMon.setOnCheckedChangeListener(null)
            swConMon.isChecked = mon.conMon

            tvTrangThai.text =
                if (mon.conMon) "Còn món" else "Hết món"

            tvTrangThai.setTextColor(
                getColor(
                    if (mon.conMon) {
                        R.color.green_foodgo
                    } else {
                        R.color.gray_foodgo
                    }
                )
            )

            swConMon.setOnCheckedChangeListener { _, checked ->

                capNhatTrangThaiMon(
                    mon,
                    checked,
                    swConMon,
                    tvTrangThai
                )
            }

            btnSua.setOnClickListener {
                moManHinhForm(mon.maMon)
            }

            btnXoa.setOnClickListener {
                hienThiXacNhanXoa(mon)
            }
        }

        binding.layoutDanhSachMon.addView(itemBinding.root)
    }

    private fun capNhatTrangThaiMon(
        mon: MonAn,
        checked: Boolean,
        switch: CompoundButton,
        label: TextView
    ) {

        switch.isEnabled = false

        lifecycleScope.launch {

            try {

                MonAnRepository.capNhatTrangThai(
                    this@DanhSachMonAnActivity,
                    mon.maMon,
                    checked
                )

                mon.conMon = checked

                label.text =
                    if (checked) "Còn món" else "Hết món"

                label.setTextColor(
                    getColor(
                        if (checked) {
                            R.color.green_foodgo
                        } else {
                            R.color.gray_foodgo
                        }
                    )
                )

            } catch (e: Exception) {

                switch.setOnCheckedChangeListener(null)
                switch.isChecked = !checked

                switch.setOnCheckedChangeListener { _, value ->
                    capNhatTrangThaiMon(
                        mon,
                        value,
                        switch,
                        label
                    )
                }

                thongBao(
                    "Không thể cập nhật trạng thái: ${e.message}"
                )

            } finally {
                switch.isEnabled = true
            }
        }
    }

    private fun hienThiAnhMacDinh(
        mon: MonAn,
        imgAnhMon: ImageView
    ) {

        val anh = when (mon.tenMon) {

            "Cơm Tấm Sườn Nướng" -> R.drawable.com_tam

            "Phở Bò Gân" -> R.drawable.pho_bo

            "Bún Chả" -> R.drawable.bun_cha

            "Trà Đào" -> R.drawable.tra_dao

            else -> android.R.drawable.ic_menu_gallery
        }

        imgAnhMon.setImageResource(anh)
    }

    private fun hienThiXacNhanXoa(mon: MonAn) {

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Xóa món ăn")
            .setMessage(
                "Bạn có chắc chắn muốn xóa món \"${mon.tenMon}\" không? " +
                        "Hành động này không thể hoàn tác."
            )
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Xóa", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(getColor(android.R.color.holo_red_dark))

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(getColor(R.color.green_foodgo))

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    dialog.getButton(
                        AlertDialog.BUTTON_POSITIVE
                    ).isEnabled = false

                    lifecycleScope.launch {

                        try {

                            MonAnRepository.xoaMon(
                                this@DanhSachMonAnActivity,
                                mon.maMon
                            )

                            danhSachMon.removeAll {
                                it.maMon == mon.maMon
                            }

                            capNhatDanhSachMon()

                            thongBao("Đã xóa món ăn")

                            dialog.dismiss()

                        } catch (e: Exception) {

                            dialog.getButton(
                                AlertDialog.BUTTON_POSITIVE
                            ).isEnabled = true

                            thongBao(
                                "Không thể xóa món: ${e.message}"
                            )
                        }
                    }
                }
        }

        dialog.show()
    }

    private fun dinhDangTien(gia: Long): String {
        return NumberFormat.getNumberInstance(
            Locale("vi", "VN")
        ).format(gia) + "đ"
    }

    private fun xuLyDieuHuong() {

        binding.navTongQuan.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    TrangChuChuQuanActivity::class.java
                )
            )

            finish()
        }

        binding.navDonHang.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    QuanLyDonHangActivity::class.java
                )
            )

            finish()
        }

        binding.navMonAn.setOnClickListener {
            // Đang ở màn hình Món ăn.
        }

        binding.navTaiKhoan.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    TaiKhoanChuQuanActivity::class.java
                )
            )

            finish()
        }
    }

    private fun thongBao(noiDung: String) {
        Toast.makeText(
            this,
            noiDung,
            Toast.LENGTH_SHORT
        ).show()
    }
}
