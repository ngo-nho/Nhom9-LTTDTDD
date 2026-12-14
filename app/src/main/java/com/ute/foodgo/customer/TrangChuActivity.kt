package com.ute.foodgo.customer

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
import com.ute.foodgo.common.DonGhepHelper
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.common.TaiKhoanRepository
import com.ute.foodgo.common.ThongBaoRealtimeHelper
import com.ute.foodgo.data.model.MonAn
import com.ute.foodgo.data.model.QuanAn
import com.ute.foodgo.data.repository.MonAnRepository
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.databinding.ActivityTrangChuBinding
import kotlinx.coroutines.launch

class TrangChuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrangChuBinding
    private var danhSachQuan: List<QuanAn> = emptyList()
    private var monTheoQuan: Map<String, List<MonAn>> = emptyMap()
    private var danhMucDangChon = "Tất cả"

    private val henGio = Handler(Looper.getMainLooper())
    private var dangHienThi = false
    private val nhipPolling = object : Runnable {
        override fun run() {
            if (dangHienThi) {
                capNhatThongBaoVaGioHang()
                henGio.postDelayed(this, 6_000L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrangChuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.imgQuanAnNgon.setImageResource(R.drawable.img_quan_com_pho)
        binding.imgQuanThuHai.setImageResource(R.drawable.img_quan_tra_sua)

        setupCategoryChips()

        binding.tvSearchBar.setOnClickListener {
            startActivity(Intent(this, TimKiemActivity::class.java))
        }

        binding.tvXemTatCaQuan.setOnClickListener {
            startActivity(Intent(this, TimKiemActivity::class.java))
        }

        binding.tvBadgeEco.setOnClickListener {
            startActivity(Intent(this, DiemEcoActivity::class.java))
        }

        binding.btnMoGioHangTrangChu.setOnClickListener {
            startActivity(Intent(this, GioHangActivity::class.java))
        }

        binding.cardQuanAnNgon.setOnClickListener {
            val intent = Intent(this, ChiTietQuanActivity::class.java).apply {
                putExtra("QUAN_ID", "quan_01")
                putExtra("TEN_QUAN", "Quán Ăn Ngon")
                putExtra("THONG_TIN_QUAN", "★ 4.8 (240+ đánh giá) • 1.2 km • Giao ~20 phút")
                putExtra("DIA_CHI_QUAN", "25 Lê Duẩn, Hải Châu, Đà Nẵng")
                putExtra("ANH_QUAN_RES_ID", R.drawable.img_quan_com_pho)
            }
            startActivity(intent)
        }

        binding.cardQuanThuHai.setOnClickListener {
            val intent = Intent(this, ChiTietQuanActivity::class.java).apply {
                putExtra("QUAN_ID", "quan_02")
                putExtra("TEN_QUAN", "Pizza Fresh")
                putExtra("THONG_TIN_QUAN", "★ 4.9 (185+ đánh giá) • 0.9 km • Giao ~15 phút")
                putExtra("DIA_CHI_QUAN", "12 Lê Duẩn, Hải Châu, Đà Nẵng")
                putExtra("ANH_QUAN_RES_ID", R.drawable.img_quan_tra_sua)
            }
            startActivity(intent)
        }

        binding.navDonHang.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }

        binding.navThongBao.setOnClickListener {
            startActivity(Intent(this, ThongBaoActivity::class.java))
        }

        binding.navCaNhan.setOnClickListener {
            startActivity(Intent(this, CaNhanActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        dangHienThi = true
        taiDuLieuSupabase()
        henGio.removeCallbacks(nhipPolling)
        henGio.postDelayed(nhipPolling, 6_000L)
    }

    override fun onStop() {
        dangHienThi = false
        henGio.removeCallbacks(nhipPolling)
        super.onStop()
    }

    private fun taiDuLieuSupabase() {
        lifecycleScope.launch {
            val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@TrangChuActivity)
            if (taiKhoan != null) {
                binding.tvDiaChiGiaoHang.text = taiKhoan.diaChi.ifBlank { "45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng" }
                val moi = runCatching { TaiKhoanRepository.getById(taiKhoan.id) }.getOrNull()
                if (moi != null) {
                    PhienDangNhap.luu(this@TrangChuActivity, moi)
                    binding.tvDiaChiGiaoHang.text = moi.diaChi.ifBlank { "45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng" }
                    binding.tvBadgeEco.text = "Eco • ${moi.diemEco}đ"
                } else {
                    binding.tvBadgeEco.text = "Eco • ${taiKhoan.diemEco}đ"
                }
            }

            runCatching {
                val dsQuan = QuanAnRepository.getAll().filter { it.trangThai == "HOAT_DONG" }
                val dsMon = MonAnRepository.getAll().filter { it.conMon }
                dsQuan to dsMon.groupBy { it.quanId }
            }.onSuccess { (dsQuan, mapMon) ->
                if (dsQuan.isNotEmpty()) {
                    danhSachQuan = dsQuan
                    monTheoQuan = mapMon
                    binding.cardQuanAnNgon.visibility = View.GONE
                    binding.cardQuanThuHai.visibility = View.GONE
                    hienThiDanhSachQuan()
                }
            }

            capNhatThongBaoVaGioHang()
        }
    }

    private fun capNhatThongBaoVaGioHang() {
        lifecycleScope.launch {
            val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@TrangChuActivity)
            val soChuaDoc = ThongBaoRealtimeHelper.demChuaDoc(taiKhoan?.id)
            binding.navThongBao.text = if (soChuaDoc > 0) "Thông báo ($soChuaDoc)" else "Thông báo"
            binding.navThongBao.setTextColor(
                ContextCompat.getColor(
                    this@TrangChuActivity,
                    if (soChuaDoc > 0) R.color.primary_green else R.color.text_secondary
                )
            )
            binding.navThongBao.setTypeface(null, if (soChuaDoc > 0) Typeface.BOLD else Typeface.NORMAL)

            val tomTat = runCatching { GioHangGhepHelper.taiTomTatGioHang(taiKhoan?.id) }.getOrNull()
            if (tomTat != null && tomTat.coMon) {
                binding.barGioHangTrangChu.visibility = View.VISIBLE
                binding.btnMoGioHangTrangChu.text = tomTat.nhanThanhGioHang()
            } else {
                binding.barGioHangTrangChu.visibility = View.GONE
            }
        }
    }

    private fun hienThiDanhSachQuan() {
        binding.containerQuanAn.removeAllViews()
        val dsLoc = danhSachQuan.filter { quan ->
            if (danhMucDangChon == "Tất cả") return@filter true
            val tenMonCuaQuan = monTheoQuan[quan.id].orEmpty().joinToString(" ") { "${it.tenMon} ${it.danhMuc}" }
            val chuoi = "${quan.tenQuan} ${quan.moTa} $tenMonCuaQuan"
            when (danhMucDangChon) {
                "Cơm & Mì" -> chuoi.contains("cơm", true) || chuoi.contains("mì", true) || chuoi.contains("pizza", true)
                "Bún & Phở" -> chuoi.contains("phở", true) || chuoi.contains("bún", true)
                "Trà sữa & Nước" -> chuoi.contains("trà", true) || chuoi.contains("nước", true) || chuoi.contains("coffee", true)
                "Ăn vặt" -> chuoi.contains("vặt", true) || chuoi.contains("giò", true) || chuoi.contains("pizza", true)
                else -> true
            }
        }.ifEmpty { danhSachQuan }

        dsLoc.forEach { quan ->
            binding.containerQuanAn.addView(taoCardQuan(quan))
        }
    }

    private fun taoCardQuan(quan: QuanAn): LinearLayout {
        val monTomTat = monTheoQuan[quan.id].orEmpty().take(3).joinToString(", ") { it.tenMon }
            .ifBlank { quan.moTa.ifBlank { "Nhiều món ngon đang mở bán" } }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = ContextCompat.getDrawable(this@TrangChuActivity, R.drawable.bg_card_16dp)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(10)
            }
            alpha = if (quan.dangMoCua) 1f else 0.55f
        }

        val img = ShapeableImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(72), dp(72))
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = ContextCompat.getDrawable(this@TrangChuActivity, R.drawable.bg_card_green_tint)
            setImageResource(GioHangGhepHelper.chonAnhTheoTenQuan(quan.tenQuan))
        }
        card.addView(img)

        val cot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(12)
            }
        }

        val dongTieuDe = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        dongTieuDe.addView(TextView(this).apply {
            text = quan.tenQuan
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@TrangChuActivity, R.color.text_primary))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        dongTieuDe.addView(TextView(this).apply {
            text = if (quan.dangMoCua) "FoodGoMore ✓" else "Đóng cửa"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(if (quan.dangMoCua) Color.parseColor("#C2410C") else Color.parseColor("#EF4444"))
        })
        cot.addView(dongTieuDe)

        cot.addView(TextView(this).apply {
            text = "★ ${quan.danhGia} (${quan.soLuotDanhGia}+) • Phí giao ${DonGhepHelper.dinhDangTien(quan.phiGiaoHang)}"
            textSize = 12f
            setTextColor(ContextCompat.getColor(this@TrangChuActivity, R.color.text_secondary))
            setPadding(0, dp(3), 0, 0)
        })

        cot.addView(TextView(this).apply {
            text = monTomTat
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@TrangChuActivity, R.color.primary_green))
            setPadding(0, dp(5), 0, 0)
            maxLines = 1
        })

        card.addView(cot)
        card.setOnClickListener {
            GioHangGhepHelper.moQuanChiTiet(this, quan)
        }
        return card
    }

    private fun setupCategoryChips() {
        val chips = listOf(
            binding.chipTatCaMon to "Tất cả",
            binding.chipComTrua to "Cơm & Mì",
            binding.chipBunPho to "Bún & Phở",
            binding.chipTraSua to "Trà sữa & Nước",
            binding.chipAnVat to "Ăn vặt"
        )

        for ((chip, tenDanhMuc) in chips) {
            chip.setOnClickListener {
                chonDanhMuc(chip, tenDanhMuc, chips.map { it.first })
            }
        }
    }

    private fun chonDanhMuc(
        chipDuocChon: TextView,
        tenDanhMuc: String,
        tatCaChip: List<TextView>
    ) {
        danhMucDangChon = tenDanhMuc
        val mauTrang = ContextCompat.getColor(this, R.color.white)
        val mauChuChinh = ContextCompat.getColor(this, R.color.text_primary)

        for (chip in tatCaChip) {
            if (chip == chipDuocChon) {
                chip.setBackgroundResource(R.drawable.bg_button_pill)
                chip.setTextColor(mauTrang)
            } else {
                chip.setBackgroundResource(R.drawable.bg_card_16dp)
                chip.setTextColor(mauChuChinh)
            }
        }

        binding.tvTieuDeQuanNgon.text = if (tenDanhMuc == "Tất cả") {
            getString(R.string.trang_chu_quan_ngon_mac_dinh)
        } else tenDanhMuc

        if (danhSachQuan.isNotEmpty()) {
            hienThiDanhSachQuan()
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
