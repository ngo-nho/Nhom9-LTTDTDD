package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityTrangChuBinding

class TrangChuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrangChuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrangChuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupCategoryChips()

        binding.tvSearchBar.setOnClickListener {
            startActivity(Intent(this, TimKiemActivity::class.java))
        }

        binding.tvXemTatCaQuan.setOnClickListener {
            startActivity(Intent(this, TimKiemActivity::class.java))
        }

        binding.tvBadgeEco.setOnClickListener {
            startActivity(Intent(this, DiemEcoActivity::class.java))
        }

        binding.cardQuanAnNgon.setOnClickListener {
            startActivity(Intent(this, ChiTietQuanActivity::class.java))
        }

        binding.cardQuanThuHai.setOnClickListener {
            startActivity(Intent(this, ChiTietQuanActivity::class.java))
        }

        binding.navDonHang.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }

        binding.navThongBao.setOnClickListener {
            startActivity(Intent(this, ThongBaoActivity::class.java))
        }

        binding.navCaNhan.setOnClickListener {
            startActivity(Intent(this, CaNhanActivity::class.java))
        }
    }

    private fun setupCategoryChips() {
        val chips = listOf(
            binding.chipTatCaMon to "Tất cả",
            binding.chipComTrua to "Cơm & Mì",
            binding.chipBunPho to "Bún & Phở",
            binding.chipTraSua to "Trà sữa & Nước",
            binding.chipAnVat to "Ăn vặt"
        )

        for ((chip, tenDanhMuc) in chips) {
            chip.setOnClickListener {
                chonDanhMuc(chip, tenDanhMuc, chips.map { it.first })
            }
        }
    }

    private fun chonDanhMuc(
        chipDuocChon: TextView,
        tenDanhMuc: String,
        tatCaChip: List<TextView>
    ) {
        val mauXanh = ContextCompat.getColor(this, R.color.primary_green)
        val mauTrang = ContextCompat.getColor(this, R.color.white)
        val mauChuChinh = ContextCompat.getColor(this, R.color.text_primary)

        for (chip in tatCaChip) {
            if (chip == chipDuocChon) {
                chip.setBackgroundResource(R.drawable.bg_button_pill)
                chip.setTextColor(mauTrang)
            } else {
                chip.setBackgroundResource(R.drawable.bg_card_16dp)
                chip.setTextColor(mauChuChinh)
            }
        }

        when (tenDanhMuc) {
            "Tất cả" -> {
                binding.tvTieuDeQuanNgon.text = getString(R.string.trang_chu_quan_ngon_mac_dinh)
                binding.cardQuanAnNgon.visibility = View.VISIBLE
                binding.cardQuanThuHai.visibility = View.VISIBLE
            }
            "Trà sữa & Nước", "Ăn vặt" -> {
                binding.tvTieuDeQuanNgon.text = tenDanhMuc
                binding.cardQuanAnNgon.visibility = View.GONE
                binding.cardQuanThuHai.visibility = View.VISIBLE
            }
            else -> {
                binding.tvTieuDeQuanNgon.text = tenDanhMuc
                binding.cardQuanAnNgon.visibility = View.VISIBLE
                binding.cardQuanThuHai.visibility = View.GONE
            }
        }
        chipDuocChon.setTextColor(mauTrang)
        if (chipDuocChon.currentTextColor != mauTrang) {
            chipDuocChon.setTextColor(mauXanh)
        }
    }
}