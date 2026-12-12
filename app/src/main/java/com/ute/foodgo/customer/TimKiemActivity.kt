package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTimKiemBinding

class TimKiemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTimKiemBinding
    private var boLocHienTai: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTimKiemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnTimKiem.setOnClickListener {
            capNhatKetQua(binding.etSearch.text.toString().trim())
        }

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                capNhatKetQua(binding.etSearch.text.toString().trim())
                true
            } else {
                false
            }
        }

        binding.tvXoaTimKiem.setOnClickListener {
            binding.etSearch.setText("")
            boLocHienTai = null
            capNhatTrangThaiBoLoc(null)
            capNhatKetQua("")
        }

        binding.chipComTam.setOnClickListener {
            chonChip("Cơm tấm")
        }

        binding.chipPhoBo.setOnClickListener {
            chonChip("Phở bò")
        }

        binding.chipTraSua.setOnClickListener {
            chonChip("Trà sữa")
        }

        binding.chipAnVat.setOnClickListener {
            chonChip("Bánh tráng trộn")
        }

        binding.filterFreeship.setOnClickListener {
            toggleBoLoc("Freeship", binding.filterFreeship)
        }

        binding.filterDanhGiaCao.setOnClickListener {
            toggleBoLoc("★ 4.8+", binding.filterDanhGiaCao)
        }

        binding.filterGanNhat.setOnClickListener {
            toggleBoLoc("Dưới 2 km", binding.filterGanNhat)
        }

        binding.cardKetQuaQuan.setOnClickListener {
            startActivity(Intent(this, ChiTietQuanActivity::class.java))
        }

        binding.cardKetQuaQuanPhu.setOnClickListener {
            startActivity(Intent(this, ChiTietQuanActivity::class.java))
        }
    }

    private fun chonChip(tuKhoa: String) {
        binding.etSearch.setText(tuKhoa)
        binding.etSearch.setSelection(tuKhoa.length)
        capNhatKetQua(tuKhoa)
    }

    private fun toggleBoLoc(tenBoLoc: String, nutChon: TextView) {
        boLocHienTai = if (boLocHienTai == tenBoLoc) null else tenBoLoc
        capNhatTrangThaiBoLoc(if (boLocHienTai != null) nutChon else null)
        capNhatKetQua(binding.etSearch.text.toString().trim())
    }

    private fun capNhatTrangThaiBoLoc(nutDangBat: TextView?) {
        val danhSachFilter = listOf(
            binding.filterFreeship,
            binding.filterDanhGiaCao,
            binding.filterGanNhat
        )
        val mauTrang = ContextCompat.getColor(this, R.color.white)
        val mauChuChinh = ContextCompat.getColor(this, R.color.text_primary)

        for (nut in danhSachFilter) {
            if (nut == nutDangBat) {
                nut.setBackgroundResource(R.drawable.bg_button_pill)
                nut.setTextColor(mauTrang)
            } else {
                nut.setBackgroundResource(R.drawable.bg_card_16dp)
                nut.setTextColor(mauChuChinh)
            }
        }
    }

    private fun capNhatKetQua(tuKhoa: String) {
        val nhanBoLoc = boLocHienTai?.let { " • $it" }.orEmpty()

        if (tuKhoa.isEmpty()) {
            binding.tvKetQuaTieuDe.text = getString(R.string.tim_kiem_goi_y_mac_dinh) + nhanBoLoc
            binding.tvTenQuanKq.text = getString(R.string.tim_kiem_quan_mac_dinh)
            binding.tvBadgeGiaKq.text = getString(R.string.tim_kiem_gia_quan_chinh)
            binding.tvMoTaKq.text = getString(R.string.tim_kiem_mo_ta_quan_chinh)
            binding.tvTenQuanPhu.text = getString(R.string.tim_kiem_quan_phu)
            binding.tvMoTaPhu.text = getString(R.string.tim_kiem_mo_ta_quan_phu)
        } else {
            binding.tvKetQuaTieuDe.text = getString(R.string.tim_kiem_ket_qua_tu_khoa, tuKhoa) + nhanBoLoc
            binding.tvTenQuanKq.text = getString(R.string.tim_kiem_quan_voi_tu_khoa, tuKhoa)
            binding.tvBadgeGiaKq.text = getString(R.string.tim_kiem_gia_quan_chinh)
            binding.tvMoTaKq.text = getString(R.string.tim_kiem_mo_ta_tu_khoa, tuKhoa)
            binding.tvTenQuanPhu.text = getString(R.string.tim_kiem_quan_phu)
            binding.tvMoTaPhu.text = getString(R.string.tim_kiem_mo_ta_quan_phu)
        }
    }
}