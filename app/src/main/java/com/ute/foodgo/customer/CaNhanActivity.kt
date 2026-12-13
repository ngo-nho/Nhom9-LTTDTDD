package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.R
import com.ute.foodgo.common.DangNhapActivity
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.databinding.ActivityCaNhanBinding

class CaNhanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCaNhanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCaNhanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.itemDiemEco.setOnClickListener {
            startActivity(Intent(this, DiemEcoActivity::class.java))
        }

        binding.itemLichSuDon.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }

        binding.itemThongBao.setOnClickListener {
            startActivity(Intent(this, ThongBaoActivity::class.java))
        }

        binding.statDonDaDat.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }

        binding.statVoucher.setOnClickListener {
            startActivity(Intent(this, DiemEcoActivity::class.java))
        }

        binding.statDonXanh.setOnClickListener {
            startActivity(Intent(this, DiemEcoActivity::class.java))
        }

        binding.itemDiaChiMacDinh.setOnClickListener {
            Toast.makeText(
                this,
                getString(R.string.ca_nhan_dia_chi_mac_dinh),
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnDangXuat.setOnClickListener {
            PhienDangNhap.dangXuat(this)

            val intent = Intent(this, DangNhapActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }

        binding.navTrangChu.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }

        binding.navDonHang.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }

        binding.navThongBao.setOnClickListener {
            startActivity(Intent(this, ThongBaoActivity::class.java))
        }
    }
}