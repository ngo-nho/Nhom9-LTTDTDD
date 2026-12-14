package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.common.DangNhapActivity
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.repository.DonHangRepository as DonHangSupabaseRepository
import com.ute.foodgo.databinding.ActivityCaNhanBinding
import kotlinx.coroutines.launch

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
            val diaChiHienTai = binding.tvDiaChiCaNhan.text.toString().ifBlank {
                getString(R.string.ca_nhan_dia_chi_mac_dinh)
            }
            Toast.makeText(this, diaChiHienTai, Toast.LENGTH_SHORT).show()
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

    override fun onResume() {
        super.onResume()
        taiThongTinCaNhanVaThongKe()
    }

    private fun taiThongTinCaNhanVaThongKe() {
        val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this)
        if (taiKhoan != null) {
            if (taiKhoan.hoTen.isNotBlank()) {
                binding.tvTenKhachHang.text = taiKhoan.hoTen
            }
            if (taiKhoan.soDienThoai.isNotBlank()) {
                binding.tvThongTinTaiKhoan.text = "SĐT: ${taiKhoan.soDienThoai} • Đà Nẵng"
            }
        }

        lifecycleScope.launch {
            try {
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

                val soDonDaDat = dsDon.size
                val soDonXanh = dsDon.count { it.khongLayNhua || it.diemEcoCong > 0 }
                val tongDiemTichLuy = dsDon
                    .filter { it.trangThai != "DA_HUY" }
                    .sumOf { don ->
                        if (don.diemEcoCong > 0) don.diemEcoCong
                        else if (don.khongLayNhua) 10
                        else 0
                    }

                val prefsEco = getSharedPreferences("FoodGo_Eco", MODE_PRIVATE)
                val diemDaTieu = prefsEco.getInt("diem_da_tieu", 0)
                val soVoucherDaDoi = prefsEco.getInt("so_voucher_da_doi", 0)
                val diemConLai = (tongDiemTichLuy - diemDaTieu).coerceAtLeast(0)

                val diaChiMoiNhat = dsDon
                    .maxByOrNull { it.taoLuc ?: it.id }
                    ?.diaChiGiao
                    ?.takeIf { it.isNotBlank() }
                if (diaChiMoiNhat != null) {
                    binding.tvDiaChiCaNhan.text = diaChiMoiNhat
                }

                binding.tvSoDonDaDat.text = soDonDaDat.toString()
                binding.tvSoDonXanh.text = soDonXanh.toString()
                binding.tvSoVoucher.text = soVoucherDaDoi.toString()
                binding.tvDiemEcoCaNhan.text = "Điểm Đơn hàng Xanh: $diemConLai điểm"
                binding.tvHangThanhVien.text = if (diemConLai >= 100 || soDonXanh >= 5) {
                    "Thành viên Xanh+"
                } else {
                    "Thành viên Xanh"
                }
            } catch (_: Exception) {
                // Giữ nguyên giá trị hiển thị hiện tại nếu mất kết nối tạm thời
            }
        }
    }
}