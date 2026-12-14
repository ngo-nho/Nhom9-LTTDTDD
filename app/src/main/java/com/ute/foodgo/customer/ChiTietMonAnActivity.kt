package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.common.DonGhepHelper
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.databinding.ActivityChiTietMonAnBinding
import kotlinx.coroutines.launch

class ChiTietMonAnActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChiTietMonAnBinding
    private var soLuong = 1
    private var donGia = 45000L
    private var tenMon = "Cơm Tấm Sườn Nướng"
    private var quanId = ""
    private var monAnId: String? = null
    private var dangLuu = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChiTietMonAnBinding.inflate(layoutInflater)
        setContentView(binding.root)

        quanId = intent.getStringExtra("QUAN_ID").orEmpty()
        monAnId = intent.getStringExtra("MON_AN_ID")
        tenMon = intent.getStringExtra("TEN_MON") ?: "Cơm Tấm Sườn Nướng"
        val giaTrucTiep = intent.getLongExtra("DON_GIA", -1L)
        donGia = if (giaTrucTiep >= 0L) {
            giaTrucTiep
        } else {
            val giaStr = intent.getStringExtra("GIA_MON") ?: "45.000đ"
            giaStr.replace("[^0-9]".toRegex(), "").toLongOrNull() ?: 45000L
        }
        val moTa = intent.getStringExtra("MO_TA").orEmpty()

        binding.tvTenMon.text = tenMon
        binding.tvGiaMon.text = DonGhepHelper.dinhDangTien(donGia)
        binding.imgChiTietMon.setImageResource(GioHangGhepHelper.chonAnhTheoTenMon(tenMon))
        binding.tvMoTaMon.text = moTa.ifBlank { chonMoTaTheoMon(tenMon) }
        capNhatTongTien()

        binding.btnBack.setOnClickListener { finish() }

        binding.btnGiam.setOnClickListener {
            if (soLuong > 1) {
                soLuong--
                capNhatTongTien()
            }
        }

        binding.btnTang.setOnClickListener {
            soLuong++
            capNhatTongTien()
        }

        binding.btnThemVaoGio.setOnClickListener {
            if (dangLuu) return@setOnClickListener
            luuVaoGioHangSupabase()
        }
    }

    private fun luuVaoGioHangSupabase() {
        val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this)
        if (taiKhoan == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để thêm vào giỏ hàng.", Toast.LENGTH_SHORT).show()
            return
        }
        dangLuu = true
        binding.btnThemVaoGio.isEnabled = false
        val ghiChu = binding.etGhiChu.text.toString().trim()

        lifecycleScope.launch {
            runCatching {
                val idQuanThucTe = quanId.ifBlank {
                    QuanAnRepository.getAll().firstOrNull()?.id ?: "quan_01"
                }
                GioHangGhepHelper.themHoacCongDonMonVaoGio(
                    khachHangId = taiKhoan.id,
                    quanId = idQuanThucTe,
                    monAnId = monAnId,
                    tenMon = tenMon,
                    donGia = donGia.toInt(),
                    soLuong = soLuong,
                    ghiChu = ghiChu,
                )
            }.onSuccess {
                Toast.makeText(
                    this@ChiTietMonAnActivity,
                    "Đã thêm ${soLuong}x $tenMon vào giỏ hàng!",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }.onFailure { e ->
                dangLuu = false
                binding.btnThemVaoGio.isEnabled = true
                Toast.makeText(
                    this@ChiTietMonAnActivity,
                    "Không thể thêm món: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun chonMoTaTheoMon(tenMon: String): String {
        return when {
            tenMon.contains("Phở", ignoreCase = true) ->
                "Nước dùng ninh xương đậm đà, bánh phở mềm, gân bò giòn kèm quẩy và rau thơm"
            tenMon.contains("Trà", ignoreCase = true) ->
                "Trà sữa đậm vị kết hợp trân châu dai mềm, tùy chỉnh độ ngọt và đá theo sở thích"
            tenMon.contains("Pizza", ignoreCase = true) ->
                "Pizza nướng củi giòn rụm, phô mai Mozzarella béo thơm nóng hổi"
            else ->
                "Phần ăn đầy đủ kèm món ăn kèm tươi ngon, đóng gói sạch sẽ"
        }
    }

    private fun capNhatTongTien() {
        binding.tvSoLuong.text = soLuong.toString()
        val tong = donGia * soLuong
        binding.btnThemVaoGio.text = "Thêm vào giỏ hàng • ${DonGhepHelper.dinhDangTien(tong)}"
    }
}
