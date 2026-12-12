package com.ute.foodgo.chuquan

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.ute.foodgo.databinding.ActivityDoanhThuBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DoanhThuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDoanhThuBinding

    private var boLocDangChon = LOC_HOM_NAY

    private val dinhDangTien = NumberFormat.getNumberInstance(
        Locale("vi", "VN")
    )

    private val dinhDangNgay = SimpleDateFormat(
        "dd/MM",
        Locale.getDefault()
    )

    companion object {
        private const val LOC_HOM_NAY = "Hôm nay"
        private const val LOC_TUAN_NAY = "Tuần này"
        private const val LOC_THANG_NAY = "Tháng này"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDoanhThuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnHomNay.setOnClickListener {
            chonBoLoc(LOC_HOM_NAY)
        }

        binding.btnTuanNay.setOnClickListener {
            chonBoLoc(LOC_TUAN_NAY)
        }

        binding.btnThangNay.setOnClickListener {
            chonBoLoc(LOC_THANG_NAY)
        }

        hienThiDoanhThu()
    }

    override fun onResume() {
        super.onResume()

        if (::binding.isInitialized) {
            hienThiDoanhThu()
        }
    }

    private fun chonBoLoc(boLoc: String) {
        boLocDangChon = boLoc
        capNhatGiaoDienBoLoc()
        hienThiDoanhThu()
    }

    private fun capNhatGiaoDienBoLoc() {
        val cacNut = listOf(
            binding.btnHomNay to LOC_HOM_NAY,
            binding.btnTuanNay to LOC_TUAN_NAY,
            binding.btnThangNay to LOC_THANG_NAY
        )

        cacNut.forEach { (nut, giaTri) ->
            val dangChon = boLocDangChon == giaTri

            nut.setBackgroundResource(
                if (dangChon) {
                    com.ute.foodgo.R.drawable.bg_nut_dang_ky
                } else {
                    com.ute.foodgo.R.drawable.bg_vai_tro_chon
                }
            )

            nut.setTextColor(
                Color.parseColor(
                    if (dangChon) "#FFFFFF" else "#16A34A"
                )
            )
        }
    }

    private fun layKhoangThoiGian(): Pair<Long, Long> {
        val dauNgay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val batDau = dauNgay.clone() as Calendar

        when (boLocDangChon) {
            LOC_HOM_NAY -> {
                // Bắt đầu từ 00:00 hôm nay
            }

            LOC_TUAN_NAY -> {
                batDau.add(Calendar.DAY_OF_YEAR, -6)
            }

            LOC_THANG_NAY -> {
                batDau.set(Calendar.DAY_OF_MONTH, 1)
            }
        }

        val ketThuc = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        return Pair(
            batDau.timeInMillis,
            ketThuc.timeInMillis
        )
    }

    private fun hienThiDoanhThu() {
        lifecycleScope.launch {
            try {
                val danhSach = DonHangRepository.layDanhSach(this@DoanhThuActivity)

        val (batDau, ketThuc) = layKhoangThoiGian()

        val donTrongKhoang = danhSach.filter {
            it.ngayDat in batDau..ketThuc
        }

        val donHoanThanh = donTrongKhoang.filter {
            it.trangThai == DonHang.HOAN_THANH
        }

        val donDaHuy = donTrongKhoang.filter {
            it.trangThai == DonHang.DA_HUY
        }

        val tongDoanhThu = donHoanThanh.sumOf { it.tongTien }

        binding.tvTongDoanhThu.text = dinhDangTien.format(tongDoanhThu) + "đ"

        binding.tvSoDonHoanThanh.text =
            "${donHoanThanh.size} đơn hoàn thành"

        binding.tvSoDonHuy.text =
            "${donDaHuy.size} đơn hủy"

        binding.tvTieuDeDoanhThu.text = when (boLocDangChon) {
            LOC_HOM_NAY -> "Doanh thu hôm nay"
            LOC_TUAN_NAY -> "Doanh thu 7 ngày gần nhất"
            else -> "Doanh thu tháng này"
        }

        hienThiBieuDo(danhSach)
        hienThiDanhSachDon(donHoanThanh)
            } catch (e: Exception) {
                binding.tvTongDoanhThu.text = "--"
                binding.tvSoDonHoanThanh.text = "Không tải được dữ liệu"
                binding.tvSoDonHuy.text = ""
                android.widget.Toast.makeText(
                    this@DoanhThuActivity,
                    "Không thể tải doanh thu: ${e.message}",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun hienThiBieuDo(danhSach: List<DonHang>) {
        binding.chartContainer.removeAllViews()

        val calendar = Calendar.getInstance()

        val soCot = if (boLocDangChon == LOC_THANG_NAY) 4 else 7

        val doanhThuTheoCot = mutableListOf<Pair<String, Long>>()

        if (boLocDangChon == LOC_THANG_NAY) {
            for (i in 3 downTo 0) {
                val ngayBatDau = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    add(Calendar.WEEK_OF_MONTH, -i)
                }

                val ngayKetThuc = ngayBatDau.clone() as Calendar
                ngayKetThuc.add(Calendar.DAY_OF_MONTH, 6)
                ngayKetThuc.set(Calendar.HOUR_OF_DAY, 23)
                ngayKetThuc.set(Calendar.MINUTE, 59)
                ngayKetThuc.set(Calendar.SECOND, 59)
                ngayKetThuc.set(Calendar.MILLISECOND, 999)

                val tong = danhSach
                    .filter {
                        it.trangThai == DonHang.HOAN_THANH &&
                                it.ngayDat in ngayBatDau.timeInMillis..ngayKetThuc.timeInMillis
                    }
                    .sumOf { it.tongTien }

                doanhThuTheoCot.add(
                    "Tuần ${4 - i}" to tong
                )
            }
        } else {
            for (i in 6 downTo 0) {
                val ngay = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, -i)
                }

                val batDauNgay = ngay.clone() as Calendar
                batDauNgay.set(Calendar.HOUR_OF_DAY, 0)
                batDauNgay.set(Calendar.MINUTE, 0)
                batDauNgay.set(Calendar.SECOND, 0)
                batDauNgay.set(Calendar.MILLISECOND, 0)

                val ketThucNgay = ngay.clone() as Calendar
                ketThucNgay.set(Calendar.HOUR_OF_DAY, 23)
                ketThucNgay.set(Calendar.MINUTE, 59)
                ketThucNgay.set(Calendar.SECOND, 59)
                ketThucNgay.set(Calendar.MILLISECOND, 999)

                val tong = danhSach
                    .filter {
                        it.trangThai == DonHang.HOAN_THANH &&
                                it.ngayDat in batDauNgay.timeInMillis..ketThucNgay.timeInMillis
                    }
                    .sumOf { it.tongTien }

                doanhThuTheoCot.add(
                    SimpleDateFormat("EE", Locale("vi", "VN"))
                        .format(ngay.time) to tong
                )
            }
        }

        val maxDoanhThu = doanhThuTheoCot.maxOfOrNull { it.second }
            ?.coerceAtLeast(1L) ?: 1L

        doanhThuTheoCot.forEach { (nhan, doanhThu) ->
            val cot = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    dp(145),
                    1f
                )
            }

            val giaTri = TextView(this).apply {
                text = if (doanhThu > 0) {
                    dinhDangTien.format(doanhThu)
                } else {
                    ""
                }
                textSize = 9f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor("#667085"))
            }

            val chieuCao = if (doanhThu == 0L) {
                dp(5)
            } else {
                (dp(95) * doanhThu / maxDoanhThu)
                    .toInt()
                    .coerceAtLeast(dp(8))
            }

            val thanhCot = View(this).apply {
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.parseColor("#16A34A"))
                    cornerRadii = floatArrayOf(
                        dp(6).toFloat(), dp(6).toFloat(),
                        dp(6).toFloat(), dp(6).toFloat(),
                        0f, 0f, 0f, 0f
                    )
                }

                layoutParams = LinearLayout.LayoutParams(
                    dp(22),
                    chieuCao
                )
            }

            val tenCot = TextView(this).apply {
                text = nhan
                textSize = 10f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor("#667085"))
                setPadding(0, dp(5), 0, 0)
            }

            cot.addView(giaTri)
            cot.addView(thanhCot)
            cot.addView(tenCot)

            binding.chartContainer.addView(cot)
        }
    }

    private fun hienThiDanhSachDon(danhSach: List<DonHang>) {
        binding.danhSachDonHoanThanh.removeAllViews()

        if (danhSach.isEmpty()) {
            val rong = TextView(this).apply {
                text = "Chưa có đơn hàng hoàn thành trong khoảng thời gian này"
                textSize = 12f
                setTextColor(Color.parseColor("#737B8C"))
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(25), dp(12), dp(25))
            }

            binding.danhSachDonHoanThanh.addView(rong)
            return
        }

        danhSach.sortedByDescending { it.ngayDat }.forEach { don ->
            val dong = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
            }

            val hang = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val maDon = TextView(this).apply {
                text = "#${don.maDon}"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#111827"))
            }

            val khoangTrong = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
            }

            val tien = TextView(this).apply {
                text = dinhDangTien.format(don.tongTien) + "đ"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#16A34A"))
            }

            hang.addView(maDon)
            hang.addView(khoangTrong)
            hang.addView(tien)

            val khach = TextView(this).apply {
                text = "${don.tenKhach} · ${don.thoiGian}"
                textSize = 11f
                setTextColor(Color.parseColor("#667085"))
                setPadding(0, dp(5), 0, 0)
            }

            dong.addView(hang)
            dong.addView(khach)

            val duongKe = View(this).apply {
                setBackgroundColor(Color.parseColor("#E5E7EB"))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(1)
                )
            }

            binding.danhSachDonHoanThanh.addView(dong)
            binding.danhSachDonHoanThanh.addView(duongKe)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}