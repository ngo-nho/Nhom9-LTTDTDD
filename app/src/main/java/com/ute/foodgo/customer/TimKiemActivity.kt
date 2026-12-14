package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.data.model.QuanAn
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.databinding.ActivityTimKiemBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class TimKiemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTimKiemBinding
    private var boLocHienTai: String? = null
    private var danhSachQuanDb: List<QuanAn> = emptyList()
    private var quanKetQuaChinh: QuanAn? = null
    private var quanKetQuaPhu: QuanAn? = null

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
            toggleBoLoc("Đang mở cửa", binding.filterGanNhat)
        }

        binding.cardKetQuaQuan.setOnClickListener {
            moChiTietQuan(quanKetQuaChinh)
        }

        binding.cardKetQuaQuanPhu.setOnClickListener {
            moChiTietQuan(quanKetQuaPhu)
        }

        taiDanhSachQuanTuSupabase()
    }

    private fun taiDanhSachQuanTuSupabase() {
        lifecycleScope.launch {
            try {
                danhSachQuanDb = QuanAnRepository.getAll()
                capNhatKetQua(binding.etSearch.text.toString().trim())
            } catch (_: Exception) {
                capNhatKetQua(binding.etSearch.text.toString().trim())
            }
        }
    }

    private fun moChiTietQuan(quan: QuanAn?) {
        val intent = Intent(this, ChiTietQuanActivity::class.java)
        if (quan != null) {
            intent.putExtra("QUAN_ID", quan.id)
            intent.putExtra("TEN_QUAN", quan.tenQuan)
        }
        startActivity(intent)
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
        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))

        val dsLoc = danhSachQuanDb.filter { quan ->
            val khopTuKhoa = tuKhoa.isBlank() ||
                    quan.tenQuan.contains(tuKhoa, ignoreCase = true) ||
                    quan.diaChi.contains(tuKhoa, ignoreCase = true) ||
                    quan.moTa.contains(tuKhoa, ignoreCase = true)

            val khopBoLoc = when (boLocHienTai) {
                "Freeship" -> quan.phiGiaoHang <= 10000
                "★ 4.8+" -> quan.danhGia >= 4.8
                "Đang mở cửa" -> quan.dangMoCua
                else -> true
            }

            khopTuKhoa && khopBoLoc
        }

        quanKetQuaChinh = dsLoc.getOrNull(0) ?: danhSachQuanDb.getOrNull(0)
        quanKetQuaPhu = dsLoc.getOrNull(1) ?: danhSachQuanDb.getOrNull(1)

        if (tuKhoa.isEmpty()) {
            binding.tvKetQuaTieuDe.text = getString(R.string.tim_kiem_goi_y_mac_dinh) + nhanBoLoc
        } else {
            binding.tvKetQuaTieuDe.text = getString(R.string.tim_kiem_ket_qua_tu_khoa, tuKhoa) + nhanBoLoc
        }

        quanKetQuaChinh?.let { q ->
            binding.tvTenQuanKq.text = q.tenQuan
            binding.tvBadgeGiaKq.text = "Phí giao ${formatter.format(q.phiGiaoHang)}đ"
            binding.tvMoTaKq.text = "★ ${q.danhGia} • ${q.diaChi}"
        } ?: run {
            binding.tvTenQuanKq.text = getString(R.string.tim_kiem_quan_mac_dinh)
            binding.tvBadgeGiaKq.text = getString(R.string.tim_kiem_gia_quan_chinh)
            binding.tvMoTaKq.text = getString(R.string.tim_kiem_mo_ta_quan_chinh)
        }

        quanKetQuaPhu?.let { q ->
            binding.tvTenQuanPhu.text = q.tenQuan
            binding.tvMoTaPhu.text = "★ ${q.danhGia} • ${q.diaChi}"
        } ?: run {
            binding.tvTenQuanPhu.text = getString(R.string.tim_kiem_quan_phu)
            binding.tvMoTaPhu.text = getString(R.string.tim_kiem_mo_ta_quan_phu)
        }
    }
}