package com.ute.foodgo.customer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.R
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
        binding.imgChiTietMon.setImageResource(chonAnhTheoMon(tenMon))
        binding.tvMoTaMon.text = chonMoTaTheoMon(tenMon)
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
            val intent = Intent(this, GioHangActivity::class.java).apply {
                putExtra("TEN_MON", tenMon)
                putExtra("SO_LUONG", soLuong)
                putExtra("DON_GIA", donGia)
                putExtra("GHI_CHU", binding.etGhiChu.text.toString().trim())
            }
            startActivity(intent)
        }
    }

    private fun chonAnhTheoMon(tenMon: String): Int {
        return when {
            tenMon.contains("Phở", ignoreCase = true) -> R.drawable.img_pho_bo
            tenMon.contains("Trà", ignoreCase = true) -> R.drawable.img_tra_sua
            else -> R.drawable.img_com_tam
        }
    }

    private fun chonMoTaTheoMon(tenMon: String): String {
        return when {
            tenMon.contains("Phở", ignoreCase = true) ->
                "Nước dùng ninh xương đậm đà, bánh phở mềm, gân bò giòn kèm quẩy và rau thơm"
            tenMon.contains("Trà", ignoreCase = true) ->
                "Trà sữa đậm vị kết hợp trân châu dai mềm, tùy chỉnh độ ngọt và đá theo sở thích"
            tenMon.contains("Bánh Tráng", ignoreCase = true) ->
                "Bánh tráng dẻo trộn sa tế, trứng cút, khô bò, xoài xanh và rau răm đậm đà"
            else ->
                "Phần ăn đầy đủ kèm sườn nướng mật ong, chả trứng, dưa leo và nước mắm chua ngọt"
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