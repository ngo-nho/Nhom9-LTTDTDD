package com.ute.foodgo.customer

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.imageview.ShapeableImageView
import com.ute.foodgo.R
import com.ute.foodgo.common.DonGhepHelper
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.model.MonAn
import com.ute.foodgo.data.model.QuanAn
import com.ute.foodgo.data.repository.MonAnRepository
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.databinding.ActivityChiTietQuanBinding
import kotlinx.coroutines.launch

class ChiTietQuanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChiTietQuanBinding
    private var quanHienTai: QuanAn? = null
    private var quanIdHienTai: String = ""
    private var tenQuanHienTai: String = "Quán Ăn Ngon"
    private var danhSachMon: List<MonAn> = emptyList()
    private var tomTatGio: TomTatGioHang = TomTatGioHang(emptyList(), 0, 0, 0L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChiTietQuanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        quanIdHienTai = intent.getStringExtra("QUAN_ID").orEmpty()
        tenQuanHienTai = intent.getStringExtra("TEN_QUAN") ?: "Quán Ăn Ngon"
        val thongTinQuan = intent.getStringExtra("THONG_TIN_QUAN")
            ?: "★ 4.8 (240+ đánh giá) • Giao ~20 phút"
        val diaChiQuan = intent.getStringExtra("DIA_CHI_QUAN")
            ?: "25 Lê Duẩn, Hải Châu, Đà Nẵng"
        val anhQuanResId = intent.getIntExtra("ANH_QUAN_RES_ID", GioHangGhepHelper.chonAnhTheoTenQuan(tenQuanHienTai))

        binding.tvTenQuan.text = tenQuanHienTai
        binding.tvThongTinQuan.text = thongTinQuan
        binding.tvDiaChiQuan.text = diaChiQuan
        binding.imgBannerQuan.setImageResource(anhQuanResId)
        binding.btnGhepThemQuan.background = GioHangGhepHelper.taoNenCamFoodGoMore(resources.displayMetrics.density)

        binding.btnBack.setOnClickListener { finish() }

        binding.btnGhepThemQuan.setOnClickListener {
            lifecycleScope.launch {
                val cacQuanTrongGio = tomTatGio.danhSach.map { it.quanId }.toSet()
                GioHangGhepHelper.hienThiChonQuanGhep(
                    activity = this@ChiTietQuanActivity,
                    cacQuanDaCoTrongGio = cacQuanTrongGio,
                    quanHienTaiId = quanIdHienTai,
                )
            }
        }

        binding.btnXemGioHang.setOnClickListener {
            startActivity(Intent(this, GioHangActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        taiQuanVaThucDon()
    }

    private fun taiQuanVaThucDon() {
        lifecycleScope.launch {
            val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@ChiTietQuanActivity)
            runCatching {
                val tatCaQuan = QuanAnRepository.getAll()
                val quan = quanIdHienTai.takeIf { it.isNotBlank() }?.let { id ->
                    tatCaQuan.firstOrNull { it.id == id }
                } ?: tatCaQuan.firstOrNull { it.tenQuan.equals(tenQuanHienTai, ignoreCase = true) }
                    ?: tatCaQuan.firstOrNull()

                if (quan != null) {
                    quanHienTai = quan
                    quanIdHienTai = quan.id
                    tenQuanHienTai = quan.tenQuan
                    val dsMon = MonAnRepository.getMonConBan(quan.id)
                    quan to dsMon
                } else null
            }.onSuccess { pair ->
                if (pair != null) {
                    val (quan, dsMon) = pair
                    binding.tvTenQuan.text = quan.tenQuan
                    binding.tvThongTinQuan.text = "★ ${quan.danhGia} (${quan.soLuotDanhGia}+ đánh giá) • ${quan.gioMo}–${quan.gioDong}"
                    binding.tvDiaChiQuan.text = quan.diaChi
                    binding.imgBannerQuan.setImageResource(GioHangGhepHelper.chonAnhTheoTenQuan(quan.tenQuan))
                    danhSachMon = dsMon
                    binding.cardMon1.visibility = View.GONE
                    binding.cardMon2.visibility = View.GONE
                }
            }

            tomTatGio = runCatching { GioHangGhepHelper.taiTomTatGioHang(taiKhoan?.id) }
                .getOrDefault(TomTatGioHang(emptyList(), 0, 0, 0L))
            capNhatThanhGioHang()
            if (danhSachMon.isNotEmpty()) {
                veDanhSachMon()
            }
        }
    }

    private fun capNhatThanhGioHang() {
        binding.btnXemGioHang.text = tomTatGio.nhanThanhGioHang()
        binding.btnGhepThemQuan.visibility = if (tomTatGio.coMon) View.VISIBLE else View.GONE
    }

    private fun veDanhSachMon() {
        binding.containerThucDon.removeAllViews()
        val soLuongTheoMon = tomTatGio.danhSach
            .filter { it.quanId == quanIdHienTai }
            .groupBy { it.tenMon.lowercase() }
            .mapValues { (_, list) -> list.sumOf { it.soLuong } }

        danhSachMon.forEach { mon ->
            val soTrongGio = soLuongTheoMon[mon.tenMon.lowercase()] ?: 0
            binding.containerThucDon.addView(taoCardMon(mon, soTrongGio))
        }
    }

    private fun taoCardMon(mon: MonAn, soTrongGio: Int): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = ContextCompat.getDrawable(this@ChiTietQuanActivity, R.drawable.bg_card_16dp)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(10)
            }
        }

        val img = ShapeableImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(76), dp(76))
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = ContextCompat.getDrawable(this@ChiTietQuanActivity, R.drawable.bg_card_green_tint)
            setImageResource(GioHangGhepHelper.chonAnhTheoTenMon(mon.tenMon))
        }
        card.addView(img)

        val cot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(12)
                marginEnd = dp(8)
            }
        }

        cot.addView(TextView(this).apply {
            text = mon.tenMon
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@ChiTietQuanActivity, R.color.text_primary))
        })

        if (mon.moTa.isNotBlank()) {
            cot.addView(TextView(this).apply {
                text = mon.moTa
                textSize = 12f
                setTextColor(ContextCompat.getColor(this@ChiTietQuanActivity, R.color.text_secondary))
                setPadding(0, dp(4), 0, 0)
                maxLines = 2
            })
        }

        cot.addView(TextView(this).apply {
            text = DonGhepHelper.dinhDangTien(mon.gia)
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@ChiTietQuanActivity, R.color.primary_green))
            setPadding(0, dp(8), 0, 0)
        })
        card.addView(cot)

        // Nut + tron mau xanh giong GrabFood (hien so luong neu da co trong gio)
        val nutThemNhanh = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
            gravity = Gravity.CENTER
            text = if (soTrongGio > 0) soTrongGio.toString() else "+"
            textSize = if (soTrongGio > 0) 14f else 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(if (soTrongGio > 0) ContextCompat.getColor(this@ChiTietQuanActivity, R.color.primary_green) else Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                if (soTrongGio > 0) {
                    setColor(Color.WHITE)
                    setStroke(dp(2), ContextCompat.getColor(this@ChiTietQuanActivity, R.color.primary_green))
                } else {
                    setColor(ContextCompat.getColor(this@ChiTietQuanActivity, R.color.primary_green))
                }
            }
            setOnClickListener { themNhanhMon(mon) }
        }
        card.addView(nutThemNhanh)

        card.setOnClickListener {
            startActivity(Intent(this, ChiTietMonAnActivity::class.java).apply {
                putExtra("QUAN_ID", quanIdHienTai)
                putExtra("TEN_QUAN", tenQuanHienTai)
                putExtra("MON_AN_ID", mon.id)
                putExtra("TEN_MON", mon.tenMon)
                putExtra("GIA_MON", DonGhepHelper.dinhDangTien(mon.gia))
                putExtra("DON_GIA", mon.gia.toLong())
                putExtra("MO_TA", mon.moTa)
            })
        }
        return card
    }

    private fun themNhanhMon(mon: MonAn) {
        val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this)
        if (taiKhoan == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để thêm món vào giỏ.", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            runCatching {
                GioHangGhepHelper.themHoacCongDonMonVaoGio(
                    khachHangId = taiKhoan.id,
                    quanId = quanIdHienTai,
                    monAnId = mon.id,
                    tenMon = mon.tenMon,
                    donGia = mon.gia,
                    soLuong = 1,
                    ghiChu = "",
                )
                GioHangGhepHelper.taiTomTatGioHang(taiKhoan.id)
            }.onSuccess { tomTatMoi ->
                tomTatGio = tomTatMoi
                capNhatThanhGioHang()
                veDanhSachMon()
                val thongDiep = if (tomTatMoi.laGhepDaQuan) {
                    "Đã thêm ${mon.tenMon} vào Giỏ hàng tổng hợp (${tomTatMoi.soQuan} quán)!"
                } else {
                    "Đã thêm ${mon.tenMon} • Bấm FoodGoMore+ để ghép thêm quán!"
                }
                Toast.makeText(this@ChiTietQuanActivity, thongDiep, Toast.LENGTH_SHORT).show()
            }.onFailure { e ->
                Toast.makeText(this@ChiTietQuanActivity, "Lỗi thêm vào giỏ: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
