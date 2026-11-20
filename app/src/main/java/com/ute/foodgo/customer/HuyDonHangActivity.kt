package com.ute.foodgo.customer

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityHuyDonHangBinding

class HuyDonHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHuyDonHangBinding
    private var lyDoChon = "Đổi ý / Đặt nhầm món"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHuyDonHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        val reasons = listOf(binding.lyDo1, binding.lyDo2, binding.lyDo3)
        reasons.forEachIndexed { idx, tv ->
            tv.setOnClickListener {
                lyDoChon = tv.text.toString()
                reasons.forEachIndexed { i, item ->
                    setSelectedReason(item, i == idx)
                }
            }
        }

        binding.btnXacNhanHuy.setOnClickListener {
            val lyDoKhac = binding.etLyDoKhac.text.toString().trim()
            val lyDoCuoi = if (lyDoKhac.isNotEmpty()) lyDoKhac else lyDoChon

            val intent = Intent(this, LichSuDonHangDaHuyActivity::class.java)
            intent.putExtra("LY_DO_HUY", lyDoCuoi)
            startActivity(intent)
            finish()
        }
    }

    private fun setSelectedReason(tv: TextView, selected: Boolean) {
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