package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityDoiUuDaiThanhCongBinding

class DoiUuDaiThanhCongActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDoiUuDaiThanhCongBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoiUuDaiThanhCongBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("FoodGo_Eco", MODE_PRIVATE)
        val tenUuDai = intent.getStringExtra("TEN_UU_DAI")
            ?.takeIf { it.isNotBlank() }
            ?: prefs.getString("voucher_moi_nhat", null)
            ?: "Voucher giảm 15.000đ phí giao"
        val diemDaDoi = intent.getIntExtra("DIEM_DA_DOI", 50)
        val diemConLai = intent.getIntExtra("DIEM_CON_LAI", 0).coerceAtLeast(0)

        binding.tvTenUuDai.text = tenUuDai
        binding.tvChiTietDiem.text = "Đã dùng $diemDaDoi điểm Eco • Còn lại: $diemConLai điểm Eco"

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnDungNgayTrangChu.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }

        binding.btnQuayLaiDiemEco.setOnClickListener {
            finish()
        }
    }
}