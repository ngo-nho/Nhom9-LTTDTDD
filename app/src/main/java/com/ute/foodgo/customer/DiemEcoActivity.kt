package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.repository.DonHangRepository as DonHangSupabaseRepository
import com.ute.foodgo.databinding.ActivityDiemEcoBinding
import kotlinx.coroutines.launch

class DiemEcoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDiemEcoBinding
    private var diemHienTai = 0
    private var diemDaTieu = 0

    private val ecoPrefs by lazy {
        getSharedPreferences("FoodGo_Eco", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDiemEcoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        diemDaTieu = ecoPrefs.getInt("diem_da_tieu", 0)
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

    override fun onResume() {
        super.onResume()
        taiDiemEcoTuSupabase()
    }

    private fun taiDiemEcoTuSupabase() {
        lifecycleScope.launch {
            try {
                val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@DiemEcoActivity)
                val dsDon = if (taiKhoan != null && taiKhoan.id.isNotBlank()) {
                    DonHangSupabaseRepository.getByKhachHangId(taiKhoan.id).ifEmpty {
                        DonHangSupabaseRepository.getAll().filter {
                            it.tenKhach.equals(taiKhoan.hoTen, ignoreCase = true) ||
                                    it.tenKhach.contains("Nhớ", ignoreCase = true)
                        }
                    }
                } else {
                    DonHangSupabaseRepository.getAll().filter {
                        it.tenKhach.contains("Nhớ", ignoreCase = true)
                    }
                }

                val tongDiemTichLuy = dsDon
                    .filter { it.trangThai != "DA_HUY" }
                    .sumOf { don ->
                        if (don.diemEcoCong > 0) don.diemEcoCong
                        else if (don.khongLayNhua) 10
                        else 0
                    }

                diemDaTieu = ecoPrefs.getInt("diem_da_tieu", 0)
                diemHienTai = (tongDiemTichLuy - diemDaTieu).coerceAtLeast(0)
                capNhatDiem()
            } catch (_: Exception) {
                diemDaTieu = ecoPrefs.getInt("diem_da_tieu", 0)
                capNhatDiem()
            }
        }
    }

    private fun doiUuDai(tenUuDai: String, diemCan: Int) {
        if (diemHienTai < diemCan) {
            Toast.makeText(this, "Chưa đủ điểm Eco để đổi ưu đãi này", Toast.LENGTH_SHORT).show()
            return
        }
        diemDaTieu += diemCan
        val soVoucher = ecoPrefs.getInt("so_voucher_da_doi", 0) + 1
        ecoPrefs.edit()
            .putInt("diem_da_tieu", diemDaTieu)
            .putInt("so_voucher_da_doi", soVoucher)
            .putString("voucher_moi_nhat", tenUuDai)
            .apply()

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