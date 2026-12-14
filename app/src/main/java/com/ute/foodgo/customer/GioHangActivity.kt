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
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.imageview.ShapeableImageView
import com.ute.foodgo.R
import com.ute.foodgo.common.DonGhepHelper
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.model.GioHang
import com.ute.foodgo.data.model.QuanAn
import com.ute.foodgo.data.repository.GioHangRepository
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.databinding.ActivityGioHangBinding
import kotlinx.coroutines.launch

class GioHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGioHangBinding
    private var danhSachGio: List<GioHang> = emptyList()
    private var quanTheoId: Map<String, QuanAn> = emptyMap()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGioHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGhepThemQuanGio.background = GioHangGhepHelper.taoNenCamFoodGoMore(resources.displayMetrics.density)
        capNhatHienThiDonXanh(false)

        binding.cbKhongLayDungCuNhua.setOnCheckedChangeListener { _, isChecked ->
            capNhatHienThiDonXanh(isChecked)
        }

        binding.btnBack.setOnClickListener { finish() }

        val moChonQuanGhep: (View) -> Unit = {
            lifecycleScope.launch {
                val cacQuanDaCo = danhSachGio.map { it.quanId }.toSet()
                GioHangGhepHelper.hienThiChonQuanGhep(
                    activity = this@GioHangActivity,
                    cacQuanDaCoTrongGio = cacQuanDaCo,
                )
            }
        }
        binding.btnThemMon.setOnClickListener(moChonQuanGhep)
        binding.btnGhepThemQuanGio.setOnClickListener(moChonQuanGhep)

        binding.btnTiepTucDatHang.setOnClickListener {
            if (danhSachGio.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng đang trống. Hãy chọn món trước nhé!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val laDonHangXanh = binding.cbKhongLayDungCuNhua.isChecked
            val diemEco = if (laDonHangXanh) 50 else 0
            val nextIntent = Intent(this, XacNhanDatHangActivity::class.java).apply {
                putExtra("TU_GIO_HANG_SUPABASE", true)
                putExtra("DON_HANG_XANH", laDonHangXanh)
                putExtra("KHONG_LAY_DUNG_CU_NHUA", laDonHangXanh)
                putExtra("DIEM_ECO", diemEco)
            }
            startActivity(nextIntent)
        }
    }

    override fun onResume() {
        super.onResume()
        taiGioHangSupabase()
    }

    private fun taiGioHangSupabase() {
        val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this)
        if (taiKhoan == null) {
            danhSachGio = emptyList()
            veGioHang()
            return
        }
        lifecycleScope.launch {
            runCatching {
                val ds = GioHangRepository.getByKhachHangId(taiKhoan.id)
                val mapQuan = QuanAnRepository.getAll().associateBy { it.id }
                ds to mapQuan
            }.onSuccess { (ds, mapQuan) ->
                danhSachGio = ds
                quanTheoId = mapQuan
                veGioHang()
            }.onFailure { e ->
                Toast.makeText(this@GioHangActivity, "Lỗi tải giỏ hàng: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun veGioHang() {
        binding.containerNhomQuan.removeAllViews()
        val theoQuan = danhSachGio.groupBy { it.quanId }
        val soQuan = theoQuan.size
        val tongMon = danhSachGio.sumOf { it.soLuong }
        val tamTinh = danhSachGio.sumOf { it.donGia.toLong() * it.soLuong.toLong() }
        val phiGiao = if (soQuan == 0) 0 else DonGhepHelper.tinhPhiGiao(soQuan, hoaToc = false)
        val tietKiem = DonGhepHelper.tinhTietKiemKhiGhep(soQuan)
        val tongCong = tamTinh + phiGiao

        binding.tvTieuDeGioHang.text = if (soQuan >= 2) {
            "Giỏ hàng tổng hợp ($soQuan quán)"
        } else {
            "Giỏ hàng của bạn"
        }
        binding.tvBadgeGhepDaQuan.visibility = if (soQuan >= 2) View.VISIBLE else View.GONE
        if (soQuan >= 2) {
            binding.tvBadgeGhepDaQuan.text =
                "FoodGoMore • Đơn ghép $soQuan quán: 1 tài xế lấy lần lượt và giao cùng lúc · Tiết kiệm ${DonGhepHelper.dinhDangTien(tietKiem)} phí giao!"
        }

        if (danhSachGio.isEmpty()) {
            binding.containerNhomQuan.addView(TextView(this).apply {
                text = "Giỏ hàng đang trống.\nHãy chọn món hoặc bấm FoodGoMore+ để ghép nhiều quán!"
                textSize = 14f
                setTextColor(ContextCompat.getColor(this@GioHangActivity, R.color.text_secondary))
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(28), dp(12), dp(28))
            })
            binding.btnTiepTucDatHang.isEnabled = false
            binding.btnTiepTucDatHang.alpha = 0.5f
            binding.btnTiepTucDatHang.text = "Giỏ hàng trống"
        } else {
            binding.btnTiepTucDatHang.isEnabled = true
            binding.btnTiepTucDatHang.alpha = 1f
            binding.btnTiepTucDatHang.text = if (soQuan >= 2) {
                "Tiếp tục đặt đơn ghép ($soQuan quán) • ${DonGhepHelper.dinhDangTien(tongCong)}"
            } else {
                "Tiếp tục đặt hàng ($tongMon món) • ${DonGhepHelper.dinhDangTien(tongCong)}"
            }

            theoQuan.entries.forEachIndexed { idx, (quanId, cacMon) ->
                val quan = quanTheoId[quanId]
                val tenQuan = quan?.tenQuan ?: "Quán FoodGo"
                val diaChiQuan = quan?.diaChi.orEmpty()

                val tieuDeQuan = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, if (idx == 0) dp(4) else dp(16), 0, dp(6))
                }
                tieuDeQuan.addView(TextView(this).apply {
                    text = if (soQuan >= 2) "Quán ${idx + 1}: $tenQuan" else tenQuan
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(this@GioHangActivity, R.color.primary_green))
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                })
                if (quan != null) {
                    tieuDeQuan.addView(TextView(this).apply {
                        text = "+ Thêm món"
                        textSize = 12f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(ContextCompat.getColor(this@GioHangActivity, R.color.primary_green))
                        setOnClickListener { GioHangGhepHelper.moQuanChiTiet(this@GioHangActivity, quan) }
                    })
                }
                binding.containerNhomQuan.addView(tieuDeQuan)

                if (diaChiQuan.isNotBlank()) {
                    binding.containerNhomQuan.addView(TextView(this).apply {
                        text = diaChiQuan
                        textSize = 12f
                        setTextColor(ContextCompat.getColor(this@GioHangActivity, R.color.text_secondary))
                        setPadding(0, 0, 0, dp(6))
                    })
                }

                cacMon.forEach { item ->
                    binding.containerNhomQuan.addView(taoCardMonGioHang(item))
                }
            }
        }

        binding.tvTamTinh.text = "Tạm tính ($tongMon món): ${DonGhepHelper.dinhDangTien(tamTinh)}"
        binding.tvPhiGiao.text = if (soQuan >= 2) {
            "Phí giao ghép ($soQuan quán): ${DonGhepHelper.dinhDangTien(phiGiao)} (Tiết kiệm ${DonGhepHelper.dinhDangTien(tietKiem)})"
        } else {
            "Phí giao dự kiến: ${DonGhepHelper.dinhDangTien(phiGiao)}"
        }
        binding.tvTongThanhToan.text = "Tổng cộng: ${DonGhepHelper.dinhDangTien(tongCong)}"
    }

    private fun taoCardMonGioHang(item: GioHang): LinearLayout {
        val thanhTien = item.donGia.toLong() * item.soLuong.toLong()
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = ContextCompat.getDrawable(this@GioHangActivity, R.drawable.bg_card_16dp)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(8)
            }
        }

        val img = ShapeableImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(64), dp(64))
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = ContextCompat.getDrawable(this@GioHangActivity, R.drawable.bg_card_green_tint)
            setImageResource(GioHangGhepHelper.chonAnhTheoTenMon(item.tenMon))
        }
        card.addView(img)

        val cot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(12)
            }
        }

        cot.addView(TextView(this).apply {
            text = item.tenMon
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@GioHangActivity, R.color.text_primary))
        })

        if (item.ghiChu.isNotBlank()) {
            cot.addView(TextView(this).apply {
                text = "Ghi chú: ${item.ghiChu}"
                textSize = 12f
                setTextColor(ContextCompat.getColor(this@GioHangActivity, R.color.primary_green))
                setPadding(0, dp(3), 0, 0)
            })
        }

        val dongGiaVaNut = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, 0)
        }

        dongGiaVaNut.addView(TextView(this).apply {
            text = DonGhepHelper.dinhDangTien(thanhTien)
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@GioHangActivity, R.color.text_primary))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })

        val nutGiam = taoNutSoLuong(if (item.soLuong <= 1) "✕" else "−", item.soLuong <= 1) {
            capNhatSoLuong(item, item.soLuong - 1)
        }
        val tvSl = TextView(this).apply {
            text = item.soLuong.toString()
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@GioHangActivity, R.color.text_primary))
            gravity = Gravity.CENTER
            minWidth = dp(28)
        }
        val nutTang = taoNutSoLuong("+", false) {
            capNhatSoLuong(item, item.soLuong + 1)
        }

        dongGiaVaNut.addView(nutGiam)
        dongGiaVaNut.addView(tvSl)
        dongGiaVaNut.addView(nutTang)
        cot.addView(dongGiaVaNut)
        card.addView(cot)
        return card
    }

    private fun taoNutSoLuong(nhan: String, laXoa: Boolean, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(30), dp(30))
            gravity = Gravity.CENTER
            text = nhan
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(if (laXoa) Color.parseColor("#DC2626") else ContextCompat.getColor(this@GioHangActivity, R.color.primary_green))
            background = ContextCompat.getDrawable(this@GioHangActivity, R.drawable.bg_card_green_tint)
            setOnClickListener { onClick() }
        }
    }

    private fun capNhatSoLuong(item: GioHang, soLuongMoi: Int) {
        lifecycleScope.launch {
            runCatching {
                if (soLuongMoi <= 0) {
                    GioHangRepository.delete(item.id)
                } else {
                    GioHangRepository.update(item.id, soLuongMoi, item.ghiChu)
                }
            }.onSuccess {
                taiGioHangSupabase()
            }.onFailure { e ->
                Toast.makeText(this@GioHangActivity, "Lỗi cập nhật giỏ: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun capNhatHienThiDonXanh(khongLayDungCuNhua: Boolean) {
        if (khongLayDungCuNhua) {
            binding.tvTrangThaiDonXanh.text = "Đã chọn không lấy dụng cụ nhựa — Đủ điều kiện Đơn hàng Xanh"
            binding.tvTrangThaiDonXanh.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
            binding.tvDonHangXanh.text = "🌱 Đơn hàng Xanh: +50 điểm Eco/quán sau khi giao xong"
            binding.tvDonHangXanh.setTextColor(ContextCompat.getColor(this, R.color.primary_green))
        } else {
            binding.tvTrangThaiDonXanh.text = "Có lấy dụng cụ nhựa — Chưa kích hoạt Đơn hàng Xanh"
            binding.tvTrangThaiDonXanh.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.tvDonHangXanh.text = "Đơn hàng thường (bật Không lấy nhựa để nhận +50 điểm Eco)"
            binding.tvDonHangXanh.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
