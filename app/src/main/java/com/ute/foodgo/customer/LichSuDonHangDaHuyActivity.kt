package com.ute.foodgo.customer

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.imageview.ShapeableImageView
import com.ute.foodgo.R
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.model.DonHang
import com.ute.foodgo.data.model.QuanAn
import com.ute.foodgo.data.repository.ChiTietDonHangRepository
import com.ute.foodgo.data.repository.DonHangRepository as DonHangSupabaseRepository
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.databinding.ActivityLichSuDonHangDaHuyBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class LichSuDonHangDaHuyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLichSuDonHangDaHuyBinding
    private var lyDoMacDinh: String = "Đổi ý / Đặt nhầm món"
    private var containerDanhSach: LinearLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLichSuDonHangDaHuyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lyDoMacDinh = intent.getStringExtra("LY_DO_HUY")?.takeIf { it.isNotBlank() }
            ?: "Đổi ý / Đặt nhầm món"

        // Ẩn card mẫu tĩnh bọc quanh tvLyDoHuyHienThi để tránh hiện đè lên danh sách thật
        val cardTinh = binding.tvLyDoHuyHienThi.parent as? LinearLayout
        cardTinh?.visibility = View.GONE
        containerDanhSach = cardTinh?.parent as? LinearLayout

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.tabTatCaDon.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }

        binding.btnXemThongBaoHuy.setOnClickListener {
            val nextIntent = Intent(this, ThongBaoDaHuyActivity::class.java).apply {
                putExtra("LY_DO_HUY", lyDoMacDinh)
                putExtra("MA_DON", intent.getStringExtra("MA_DON").orEmpty())
            }
            startActivity(nextIntent)
        }

        binding.btnDatLai.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        taiDanhSachDonDaHuy()
    }

    private fun taiDanhSachDonDaHuy() {
        lifecycleScope.launch {
            try {
                val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@LichSuDonHangDaHuyActivity)
                val quanMap = QuanAnRepository.getAll().associateBy { it.id }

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

                val donDaHuy = dsDon
                    .filter { it.trangThai == "DA_HUY" }
                    .sortedByDescending { it.capNhatLuc ?: it.taoLuc ?: it.id }

                donDaHuy.firstOrNull()?.lyDoHuy?.takeIf { it.isNotBlank() }?.let {
                    lyDoMacDinh = it
                }

                hienThiDanhSachDonDaHuy(donDaHuy, quanMap)
            } catch (_: Exception) {
                hienThiDanhSachDonDaHuy(emptyList(), emptyMap())
            }
        }
    }

    private fun hienThiDanhSachDonDaHuy(
        danhSach: List<DonHang>,
        quanMap: Map<String, QuanAn>
    ) {
        val container = containerDanhSach ?: return
        val cardTinh = binding.tvLyDoHuyHienThi.parent as? View
        val viTriAnchor = if (cardTinh != null) container.indexOfChild(cardTinh) else -1
        if (viTriAnchor >= 0) {
            val xoaTu = viTriAnchor + 1
            if (xoaTu < container.childCount) {
                container.removeViews(xoaTu, container.childCount - xoaTu)
            }
        }

        if (danhSach.isEmpty()) {
            val tvTrong = TextView(this).apply {
                text = "Chưa có đơn hàng đã hủy."
                textSize = 13f
                setTextColor(ContextCompat.getColor(this@LichSuDonHangDaHuyActivity, R.color.text_secondary))
                gravity = Gravity.CENTER
                setPadding(0, dp(24), 0, dp(24))
            }
            container.addView(tvTrong)
            return
        }

        lifecycleScope.launch {
            danhSach.forEach { don ->
                val chiTiet = try {
                    ChiTietDonHangRepository.getByDonHangId(don.id)
                } catch (_: Exception) {
                    emptyList()
                }
                val monDau = chiTiet.firstOrNull()
                val tenMon = monDau?.tenMon?.takeIf { it.isNotBlank() }
                    ?: don.chiTietMonTomTat.substringAfter("x ", don.chiTietMonTomTat)
                        .ifBlank { "Cơm Tấm Sườn Nướng" }
                val soLuong = monDau?.soLuong?.coerceAtLeast(1)
                    ?: don.chiTietMonTomTat.substringBefore("x").trim().toIntOrNull()
                        ?.coerceAtLeast(1)
                    ?: 1
                val tongCong = ((don.tienMon + don.phiGiao - don.giamGia).coerceAtLeast(0)).toLong()
                val tenQuan = quanMap[don.quanId]?.tenQuan ?: "Quán Ăn Ngon"
                val lyDo = don.lyDoHuy.ifBlank { lyDoMacDinh }
                val nguoiHuyLabel = if (don.nguoiHuy == "CHU_QUAN") "Quán từ chối" else "Bạn đã hủy"

                val card = LinearLayout(this@LichSuDonHangDaHuyActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    background = ContextCompat.getDrawable(this@LichSuDonHangDaHuyActivity, R.drawable.bg_card_16dp)
                    setPadding(dp(14), dp(14), dp(14), dp(14))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = dp(10)
                    }
                }

                val imgMon = ShapeableImageView(this@LichSuDonHangDaHuyActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(68), dp(68))
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    setImageResource(chonAnhTheoMon(tenMon))
                }

                val noiDung = LinearLayout(this@LichSuDonHangDaHuyActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    ).apply {
                        marginStart = dp(12)
                    }
                }

                noiDung.addView(TextView(this@LichSuDonHangDaHuyActivity).apply {
                    text = "#${don.id} • $nguoiHuyLabel"
                    textSize = 12f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(Color.parseColor("#EF4444"))
                })

                noiDung.addView(TextView(this@LichSuDonHangDaHuyActivity).apply {
                    text = tenQuan
                    textSize = 15f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(this@LichSuDonHangDaHuyActivity, R.color.text_primary))
                    setPadding(0, dp(2), 0, 0)
                })

                noiDung.addView(TextView(this@LichSuDonHangDaHuyActivity).apply {
                    text = "${soLuong}x $tenMon • ${formatTien(tongCong)}"
                    textSize = 13f
                    setTextColor(ContextCompat.getColor(this@LichSuDonHangDaHuyActivity, R.color.text_secondary))
                    setPadding(0, dp(2), 0, 0)
                })

                noiDung.addView(TextView(this@LichSuDonHangDaHuyActivity).apply {
                    text = "Lý do: $lyDo"
                    textSize = 12f
                    setTextColor(Color.parseColor("#EF4444"))
                    setPadding(0, dp(4), 0, 0)
                })

                card.addView(imgMon)
                card.addView(noiDung)

                card.setOnClickListener {
                    val intent = Intent(this@LichSuDonHangDaHuyActivity, ThongBaoDaHuyActivity::class.java).apply {
                        putExtra("MA_DON", don.id)
                        putExtra("LY_DO_HUY", lyDo)
                    }
                    startActivity(intent)
                }

                container.addView(card)
            }
        }
    }

    private fun chonAnhTheoMon(tenMon: String): Int = when {
        tenMon.contains("Phở", ignoreCase = true) -> R.drawable.img_pho_bo
        tenMon.contains("Trà", ignoreCase = true) -> R.drawable.img_tra_sua
        else -> R.drawable.img_com_tam
    }

    private fun formatTien(soTien: Long): String {
        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
        return "${formatter.format(soTien)}đ"
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}