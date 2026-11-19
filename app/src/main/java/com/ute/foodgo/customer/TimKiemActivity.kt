package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityTimKiemBinding

class TimKiemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTimKiemBinding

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

        binding.chipComTam.setOnClickListener {
            binding.etSearch.setText("Cơm tấm")
            capNhatKetQua("Cơm tấm")
        }

        binding.chipPhoBo.setOnClickListener {
            binding.etSearch.setText("Phở bò")
            capNhatKetQua("Phở bò")
        }

        binding.chipTraSua.setOnClickListener {
            binding.etSearch.setText("Trà sữa")
            capNhatKetQua("Trà sữa")
        }

        binding.cardKetQuaQuan.setOnClickListener {
            startActivity(Intent(this, ChiTietQuanActivity::class.java))
        }
    }

    private fun capNhatKetQua(tuKhoa: String) {
        if (tuKhoa.isEmpty()) {
            binding.tvKetQuaTieuDe.text = "Gợi ý dành cho bạn"
            binding.tvTenQuanKq.text = "Quán Ăn Ngon"
            binding.tvMoTaKq.text = "★ 4.8 • 1.2 km • Cơm Tấm Sườn Nướng, Phở Bò Gân"
        } else {
            binding.tvKetQuaTieuDe.text = "Kết quả cho \"$tuKhoa\""
            binding.tvTenQuanKq.text = "Quán Ăn Ngon - $tuKhoa"
            binding.tvMoTaKq.text = "★ 4.8 • 1.2 km • Có món liên quan \"$tuKhoa\""
        }
    }
}