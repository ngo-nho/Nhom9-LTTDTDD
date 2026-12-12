package com.ute.foodgo.customer

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityLichSuDonHangBinding

class LichSuDonHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLichSuDonHangBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLichSuDonHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.tabTatCa.setOnClickListener {
            chonTab(0)
            binding.cardDon1.visibility = View.VISIBLE
            binding.cardDon2.visibility = View.VISIBLE
        }

        binding.tabDangGiao.setOnClickListener {
            chonTab(1)
            binding.cardDon1.visibility = View.VISIBLE
            binding.cardDon2.visibility = View.GONE
        }

        binding.tabHoanTat.setOnClickListener {
            chonTab(2)
            binding.cardDon1.visibility = View.GONE
            binding.cardDon2.visibility = View.VISIBLE
        }

        binding.cardDon1.setOnClickListener {
            val intent = Intent(this, TheoDoiDonHangActivity::class.java)
            intent.putExtra("TEN_MON", "Cơm Tấm Sườn Nướng")
            intent.putExtra("SO_LUONG", 1)
            intent.putExtra("TONG_CONG", 60000L)
            intent.putExtra("THANH_TOAN", "Tiền mặt (COD)")
            startActivity(intent)
        }

        binding.cardDon2.setOnClickListener {
            val intent = Intent(this, TheoDoiDonHangActivity::class.java)
            intent.putExtra("TEN_MON", "Phở Bò Gân")
            intent.putExtra("SO_LUONG", 1)
            intent.putExtra("TONG_CONG", 65000L)
            intent.putExtra("THANH_TOAN", "Ví / Chuyển khoản")
            startActivity(intent)
        }

        binding.navTrangChu.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }

        binding.navThongBao.setOnClickListener {
            startActivity(Intent(this, ThongBaoActivity::class.java))
        }

        binding.navCaNhan.setOnClickListener {
            startActivity(Intent(this, CaNhanActivity::class.java))
        }
    }

    private fun chonTab(index: Int) {
        val tabs = listOf(binding.tabTatCa, binding.tabDangGiao, binding.tabHoanTat)
        tabs.forEachIndexed { i, tv ->
            setTabStyle(tv, selected = i == index)
        }
    }

    private fun setTabStyle(tv: TextView, selected: Boolean) {
        if (selected) {
            tv.background = ContextCompat.getDrawable(this, R.drawable.bg_card_green_tint)
            tv.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
            tv.setTypeface(tv.typeface, Typeface.BOLD)
        } else {
            tv.background = ContextCompat.getDrawable(this, R.drawable.bg_card_16dp)
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            tv.setTypeface(null, Typeface.NORMAL)
        }
    }
}