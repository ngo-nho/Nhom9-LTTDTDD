package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityChiTietQuanBinding

class ChiTietQuanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChiTietQuanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChiTietQuanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val tenQuan = intent.getStringExtra("TEN_QUAN") ?: "Quán Ăn Ngon"
        val thongTinQuan = intent.getStringExtra("THONG_TIN_QUAN")
            ?: "★ 4.8 (240+ đánh giá) • 1.2 km • Giao ~20 phút"
        val diaChiQuan = intent.getStringExtra("DIA_CHI_QUAN")
            ?: "120 Nguyễn Văn Linh, Hải Châu, Đà Nẵng"
        val anhQuanResId = intent.getIntExtra("ANH_QUAN_RES_ID", R.drawable.img_quan_com_pho)

        binding.tvTenQuan.text = tenQuan
        binding.tvThongTinQuan.text = thongTinQuan
        binding.tvDiaChiQuan.text = diaChiQuan
        binding.imgBannerQuan.setImageResource(anhQuanResId)

        val isQuanTraSua = tenQuan.contains("Trà", ignoreCase = true) ||
                anhQuanResId == R.drawable.img_quan_tra_sua

        val mon1Ten = if (isQuanTraSua) "Trà Sữa Trân Châu" else "Cơm Tấm Sườn Nướng"
        val mon1Gia = if (isQuanTraSua) "35.000đ" else "45.000đ"
        val mon1Anh = if (isQuanTraSua) R.drawable.img_tra_sua else R.drawable.img_com_tam

        val mon2Ten = if (isQuanTraSua) "Bánh Tráng Trộn" else "Phở Bò Gân"
        val mon2Gia = if (isQuanTraSua) "25.000đ" else "50.000đ"
        val mon2Anh = if (isQuanTraSua) R.drawable.img_tra_sua else R.drawable.img_pho_bo

        binding.imgMon1.setImageResource(mon1Anh)
        binding.imgMon2.setImageResource(mon2Anh)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.cardMon1.setOnClickListener {
            val intent = Intent(this, ChiTietMonAnActivity::class.java).apply {
                putExtra("TEN_MON", mon1Ten)
                putExtra("GIA_MON", mon1Gia)
            }
            startActivity(intent)
        }

        binding.cardMon2.setOnClickListener {
            val intent = Intent(this, ChiTietMonAnActivity::class.java).apply {
                putExtra("TEN_MON", mon2Ten)
                putExtra("GIA_MON", mon2Gia)
            }
            startActivity(intent)
        }

        binding.btnXemGioHang.setOnClickListener {
            startActivity(Intent(this, GioHangActivity::class.java))
        }
    }
}