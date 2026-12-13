package com.ute.foodgo.chuquan

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityDoanhThuBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DoanhThuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDoanhThuBinding

    private var boLocDangChon = LOC_HOM_NAY
    private var dangTaiDuLieu = false

    private val dinhDangTien =
        NumberFormat.getNumberInstance(Locale("vi", "VN"))

    companion object {
        private const val LOC_HOM_NAY = "Hôm nay"
        private const val LOC_TUAN_NAY = "7 ngày"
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

        capNhatGiaoDienBoLoc()
        taiDuLieuDoanhThu()
    }

    private fun chonBoLoc(boLoc: String) {
        if (boLocDangChon == boLoc || dangTaiDuLieu) return

        boLocDangChon = boLoc

        capNhatGiaoDienBoLoc()
        taiDuLieuDoanhThu()
    }

    private fun capNhatGiaoDienBoLoc() {

        listOf(
            binding.btnHomNay to LOC_HOM_NAY,
            binding.btnTuanNay to LOC_TUAN_NAY,
            binding.btnThangNay to LOC_THANG_NAY
        ).forEach { (nut, giaTri) ->

            val dangChon = boLocDangChon == giaTri

            nut.setBackgroundResource(
                if (dangChon) {
                    R.drawable.bg_nut_dang_ky
                } else {
                    R.drawable.bg_vai_tro_chon
                }
            )

            nut.setTextColor(
                Color.parseColor(
                    if (dangChon) "#FFFFFF" else "#16A34A"
                )
            )

            nut.setTypeface(
                null,
                if (dangChon) Typeface.BOLD else Typeface.NORMAL
            )
        }
    }

    private fun layKhoangThoiGian(): Pair<Long, Long> {

        val batDau = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            when (boLocDangChon) {
                LOC_TUAN_NAY -> add(Calendar.DAY_OF_YEAR, -6)
                LOC_THANG_NAY -> set(Calendar.DAY_OF_MONTH, 1)
            }
        }

        val ketThuc = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        return batDau.timeInMillis to ketThuc.timeInMillis
    }

    private fun taiDuLieuDoanhThu() {

        if (dangTaiDuLieu) return

        dangTaiDuLieu = true
        binding.tvTongDoanhThu.text = "Đang tải..."

        lifecycleScope.launch {
            try {

                // Lấy đơn hàng của quán đang đăng nhập.
                val tatCaDon = DonHangRepository.layDanhSach(
                    this@DoanhThuActivity
                )

                val (batDau, ketThuc) = layKhoangThoiGian()

                val donTrongKhoang = tatCaDon.filter {
                    it.ngayDat in batDau..ketThuc
                }

                val donHoanThanh = donTrongKhoang.filter {
                    it.trangThai == DonHang.HOAN_THANH
                }

                val donDaHuy = donTrongKhoang.filter {
                    it.trangThai == DonHang.DA_HUY
                }

                val doanhThu = donHoanThanh.sumOf {
                    it.tongTien
                }

                binding.tvTongDoanhThu.text =
                    dinhDangTien.format(doanhThu) + "đ"

                binding.tvSoDonHoanThanh.text =
                    "${donHoanThanh.size} đơn hoàn thành"

                binding.tvSoDonHuy.text =
                    "${donDaHuy.size} đơn hủy"

                binding.tvTieuDeDoanhThu.text =
                    when (boLocDangChon) {
                        LOC_HOM_NAY -> "Doanh thu hôm nay"
                        LOC_TUAN_NAY -> "Doanh thu 7 ngày gần nhất"
                        else -> "Doanh thu tháng này"
                    }

                hienThiBieuDo(donHoanThanh)
                hienThiMonBanChay(donHoanThanh)
                hienThiDanhSachDon(donHoanThanh)

            } catch (e: Exception) {

                binding.tvTongDoanhThu.text = "--"
                binding.tvSoDonHoanThanh.text = "Không tải được dữ liệu"
                binding.tvSoDonHuy.text = ""

                binding.chartContainer.removeAllViews()
                binding.danhSachMonBanChay.removeAllViews()
                binding.danhSachDonHoanThanh.removeAllViews()

                Toast.makeText(
                    this@DoanhThuActivity,
                    "Không thể tải doanh thu: ${e.message ?: "Lỗi kết nối"}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                dangTaiDuLieu = false
            }
        }
    }

    private fun hienThiBieuDo(danhSach: List<DonHang>) {

        binding.chartContainer.removeAllViews()

        val cotDoanhThu = mutableListOf<Pair<String, Long>>()

        when (boLocDangChon) {

            LOC_HOM_NAY -> {

                for (gio in listOf(0, 4, 8, 12, 16, 20)) {

                    val start = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, gio)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }

                    val end = (start.clone() as Calendar).apply {
                        add(Calendar.HOUR_OF_DAY, 4)
                        add(Calendar.MILLISECOND, -1)
                    }

                    val total = danhSach
                        .filter {
                            it.ngayDat in start.timeInMillis..end.timeInMillis
                        }
                        .sumOf { it.tongTien }

                    cotDoanhThu.add(
                        "${gio.toString().padStart(2, '0')}h" to total
                    )
                }
            }

            LOC_TUAN_NAY -> {

                for (i in 6 downTo 0) {

                    val ngay = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, -i)
                    }

                    val start = (ngay.clone() as Calendar).apply {
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }

                    val end = (ngay.clone() as Calendar).apply {
                        set(Calendar.HOUR_OF_DAY, 23)
                        set(Calendar.MINUTE, 59)
                        set(Calendar.SECOND, 59)
                        set(Calendar.MILLISECOND, 999)
                    }

                    val total = danhSach
                        .filter {
                            it.ngayDat in start.timeInMillis..end.timeInMillis
                        }
                        .sumOf { it.tongTien }

                    val nhan = SimpleDateFormat(
                        "EE",
                        Locale("vi", "VN")
                    ).format(ngay.time)

                    cotDoanhThu.add(nhan to total)
                }
            }

            else -> {

                val now = Calendar.getInstance()
                val dayMax = now.get(Calendar.DAY_OF_MONTH)

                val ranges = listOf(
                    1..7,
                    8..14,
                    15..21,
                    22..dayMax
                )

                ranges.forEachIndexed { index, range ->

                    val start = Calendar.getInstance().apply {
                        set(Calendar.DAY_OF_MONTH, range.first)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }

                    val end = Calendar.getInstance().apply {
                        set(Calendar.DAY_OF_MONTH, range.last)
                        set(Calendar.HOUR_OF_DAY, 23)
                        set(Calendar.MINUTE, 59)
                        set(Calendar.SECOND, 59)
                        set(Calendar.MILLISECOND, 999)
                    }

                    val total = danhSach
                        .filter {
                            it.ngayDat in start.timeInMillis..end.timeInMillis
                        }
                        .sumOf { it.tongTien }

                    cotDoanhThu.add("Tuần ${index + 1}" to total)
                }
            }
        }

        val max = cotDoanhThu
            .maxOfOrNull { it.second }
            ?.coerceAtLeast(1L) ?: 1L

        cotDoanhThu.forEach { (nhan, soTien) ->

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
                text = if (soTien > 0) {
                    dinhDangTien.format(soTien)
                } else {
                    "0"
                }

                textSize = 8f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor("#667085"))
                maxLines = 1
            }

            val cao = if (soTien == 0L) {
                dp(4)
            } else {
                (dp(92) * soTien / max)
                    .toInt()
                    .coerceAtLeast(dp(8))
            }

            val thanh = View(this).apply {

                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#16A34A"))

                    cornerRadii = floatArrayOf(
                        dp(5).toFloat(),
                        dp(5).toFloat(),
                        dp(5).toFloat(),
                        dp(5).toFloat(),
                        0f, 0f, 0f, 0f
                    )
                }

                layoutParams = LinearLayout.LayoutParams(
                    dp(20),
                    cao
                )
            }

            val label = TextView(this).apply {
                text = nhan
                textSize = 9f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor("#667085"))
                setPadding(0, dp(5), 0, 0)
            }

            cot.addView(giaTri)
            cot.addView(thanh)
            cot.addView(label)

            binding.chartContainer.addView(cot)
        }
    }

    private fun hienThiMonBanChay(danhSachDon: List<DonHang>) {

        binding.danhSachMonBanChay.removeAllViews()

        val tongHop = danhSachDon
            .flatMap { it.danhSachMon }
            .groupBy { it.tenMon.trim() }
            .map { (ten, cacDong) ->

                Triple(
                    ten,
                    cacDong.sumOf { it.soLuong },
                    cacDong.sumOf {
                        it.soLuong.toLong() * it.donGia
                    }
                )
            }
            .sortedWith(
                compareByDescending<Triple<String, Int, Long>> {
                    it.second
                }.thenByDescending {
                    it.third
                }
            )
            .take(5)

        if (tongHop.isEmpty()) {
            themDongRong(
                binding.danhSachMonBanChay,
                "Chưa có dữ liệu món bán trong khoảng thời gian này"
            )
            return
        }

        tongHop.forEachIndexed { index, item ->

            val dong = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(12), dp(12), dp(12))
            }

            val thuHang = TextView(this).apply {
                text = "${index + 1}"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#16A34A"))
                gravity = Gravity.CENTER

                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#E9F9F0"))
                    cornerRadius = dp(20).toFloat()
                }
            }

            dong.addView(
                thuHang,
                LinearLayout.LayoutParams(dp(30), dp(30))
            )

            val thongTin = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), 0, 0, 0)

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val tenMon = TextView(this).apply {
                text = item.first
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#101828"))
            }

            val soLuong = TextView(this).apply {
                text = "Đã bán ${item.second} phần"
                textSize = 11f
                setTextColor(Color.parseColor("#667085"))
                setPadding(0, dp(3), 0, 0)
            }

            thongTin.addView(tenMon)
            thongTin.addView(soLuong)

            val doanhThuMon = TextView(this).apply {
                text = dinhDangTien.format(item.third) + "đ"
                textSize = 12f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#16A34A"))
            }

            dong.addView(thongTin)
            dong.addView(doanhThuMon)

            binding.danhSachMonBanChay.addView(dong)

            if (index < tongHop.lastIndex) {
                themDuongKe(binding.danhSachMonBanChay)
            }
        }
    }

    private fun hienThiDanhSachDon(danhSach: List<DonHang>) {

        binding.danhSachDonHoanThanh.removeAllViews()

        if (danhSach.isEmpty()) {
            themDongRong(
                binding.danhSachDonHoanThanh,
                "Chưa có đơn hàng hoàn thành trong khoảng thời gian này"
            )
            return
        }

        danhSach
            .sortedByDescending { it.ngayDat }
            .forEachIndexed { index, don ->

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

                val trong = View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                }

                val tien = TextView(this).apply {
                    text = dinhDangTien.format(don.tongTien) + "đ"
                    textSize = 13f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#16A34A"))
                }

                hang.addView(maDon)
                hang.addView(trong)
                hang.addView(tien)

                val khach = TextView(this).apply {
                    text = "${don.tenKhach} · ${don.thoiGian}"
                    textSize = 11f
                    setTextColor(Color.parseColor("#667085"))
                    setPadding(0, dp(5), 0, 0)
                }

                dong.addView(hang)
                dong.addView(khach)

                binding.danhSachDonHoanThanh.addView(dong)

                if (index < danhSach.size - 1) {
                    themDuongKe(binding.danhSachDonHoanThanh)
                }
            }
    }

    private fun themDongRong(
        parent: LinearLayout,
        noiDung: String
    ) {
        parent.addView(
            TextView(this).apply {
                text = noiDung
                textSize = 12f
                setTextColor(Color.parseColor("#737B8C"))
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(24), dp(12), dp(24))
            }
        )
    }

    private fun themDuongKe(parent: LinearLayout) {
        parent.addView(
            View(this).apply {
                setBackgroundColor(Color.parseColor("#E5E7EB"))

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(1)
                )
            }
        )
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
