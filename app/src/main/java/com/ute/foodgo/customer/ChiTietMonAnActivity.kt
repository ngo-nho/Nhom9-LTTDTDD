package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityChiTietMonAnBinding
import java.text.NumberFormat
import java.util.Locale

class ChiTietMonAnActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChiTietMonAnBinding
    private var soLuong = 1
    private var donGia = 45000L
    private var tenMon = "Cơm Tấm Sườn Nướng"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChiTietMonAnBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tenMon = intent.getStringExtra("TEN_MON") ?: "Cơm Tấm Sườn Nướng"
        val giaStr = intent.getStringExtra("GIA_MON") ?: "45.000đ"
        donGia = giaStr.replace("[^0-9]".toRegex(), "").toLongOrNull() ?: 45000L

        binding.tvTenMon.text = tenMon
        binding.tvGiaMon.text = formatTien(donGia)
        capNhatTongTien()

        binding.btnBack.setOnClickListener {
            finish()
        }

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
            val intent = Intent(this, GioHangActivity::class.java)
            intent.putExtra("TEN_MON", tenMon)
            intent.putExtra("SO_LUONG", soLuong)
            intent.putExtra("DON_GIA", donGia)
            intent.putExtra("GHI_CHU", binding.etGhiChu.text.toString().trim())
            startActivity(intent)
        }
    }

    private fun capNhatTongTien() {
        binding.tvSoLuong.text = soLuong.toString()
        val tong = donGia * soLuong
        binding.btnThemVaoGio.text = "Thêm vào giỏ hàng • ${formatTien(tong)}"
    }

    private fun formatTien(soTien: Long): String {
        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
        return "${formatter.format(soTien)}đ"
    }
}