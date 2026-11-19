package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityDiemEcoBinding

class DiemEcoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDiemEcoBinding
    private var diemHienTai = 120

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDiemEcoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        capNhatDiem()

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnDoiUuDai1.setOnClickListener {
            doiUuDai("Voucher giảm 15.000đ phí giao", 50)
        }

        binding.btnDoiUuDai2.setOnClickListener {
            doiUuDai("Voucher giảm 30.000đ đơn từ 80K", 100)
        }
    }

    private fun doiUuDai(tenUuDai: String, diemCan: Int) {
        if (diemHienTai < diemCan) {
            Toast.makeText(this, "Chưa đủ điểm Eco để đổi ưu đãi này", Toast.LENGTH_SHORT).show()
            return
        }
        diemHienTai -= diemCan
        capNhatDiem()

        val intent = Intent(this, DoiUuDaiThanhCongActivity::class.java)
        intent.putExtra("TEN_UU_DAI", tenUuDai)
        intent.putExtra("DIEM_DA_DOI", diemCan)
        intent.putExtra("DIEM_CON_LAI", diemHienTai)
        startActivity(intent)
    }

    private fun capNhatDiem() {
        binding.tvTongDiemEco.text = "$diemHienTai điểm"
    }
}