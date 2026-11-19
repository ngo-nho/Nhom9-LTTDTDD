
package com.ute.foodgo.chuquan

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class ChiTietDonHangActivity : AppCompatActivity() {

    private var maDon = ""
    private var trangThai = DonHang.DANG_CHUAN_BI

    private lateinit var root: LinearLayout

    private val tenMon = arrayListOf<String>()
    private val soLuong = arrayListOf<Int>()
    private var donGia = longArrayOf()

    private val xanh = "#16A34A"
    private val xam = "#667085"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        maDon = intent.getStringExtra("maDon") ?: ""
        trangThai = intent.getStringExtra("trangThai")
            ?: DonHang.DANG_CHUAN_BI

        tenMon.addAll(
            intent.getStringArrayListExtra("tenMon") ?: arrayListOf()
        )

        soLuong.addAll(
            intent.getIntegerArrayListExtra("soLuong") ?: arrayListOf()
        )

        donGia = intent.getLongArrayExtra("donGia") ?: longArrayOf()

        hienThiGiaoDien()
    }

    private fun hienThiGiaoDien() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }

        val logo = TextView(this).apply {
            text = "🍴"
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = taoNen("#16A34A", "#16A34A", 12)
        }

        header.addView(
            logo,
            LinearLayout.LayoutParams(dp(38), dp(38))
        )

        val thongTinQuan = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }

        thongTinQuan.addView(
            taoText("Quán Ăn Ngon", 14, true, "#111827")
        )

        thongTinQuan.addView(
            taoText("● Trực tuyến", 10, false, xanh)
        )

        header.addView(
            thongTinQuan,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val thongBao = TextView(this).apply {
            text = "♧"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(xanh))
            background = taoNen("#ECFDF3", "#ECFDF3", 30)
        }

        header.addView(
            thongBao,
            LinearLayout.LayoutParams(dp(38), dp(38))
        )

        root.addView(header)

        // TIÊU ĐỀ
        val tieuDe = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(12))
        }

        val quayLai = TextView(this).apply {
            text = "←"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(xanh))
            background = taoNen("#ECFDF3", "#ECFDF3", 30)

            setOnClickListener {
                finish()
            }
        }

        tieuDe.addView(
            quayLai,
            LinearLayout.LayoutParams(dp(38), dp(38))
        )

        val tieuDeText = taoText(
            "Chi tiết đơn hàng",
            18,
            true,
            "#101828"
        )

        tieuDeText.setPadding(dp(10), 0, 0, 0)
        tieuDe.addView(tieuDeText)

        root.addView(tieuDe)

        // NỘI DUNG CUỘN
        val scrollView = ScrollView(this)

        val noiDung = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), 0, dp(16), dp(18))
        }

        // THÔNG TIN ĐƠN HÀNG
        val theThongTin = taoThe()

        val dongMaDon = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        dongMaDon.addView(
            taoText("#$maDon", 14, true, "#111827")
        )

        dongMaDon.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        val nhanTrangThai = if (trangThai == DonHang.SAN_SANG) {
            "Sẵn sàng"
        } else {
            "Đang chuẩn bị"
        }

        dongMaDon.addView(
            taoNhan(nhanTrangThai, "#DBEAFE", "#2563EB")
        )

        theThongTin.addView(dongMaDon)

        theThongTin.addView(
            taoText(
                "♙  ${intent.getStringExtra("tenKhach") ?: ""}",
                11,
                true,
                "#344054"
            )
        )

        theThongTin.addView(
            taoText(
                "☎  ${intent.getStringExtra("soDienThoai") ?: ""}",
                10,
                false,
                xam
            )
        )

        theThongTin.addView(
            taoText(
                "⌖  ${intent.getStringExtra("diaChi") ?: ""}",
                10,
                false,
                xam
            )
        )

        theThongTin.addView(
            taoText(
                "Đặt lúc ${intent.getStringExtra("thoiGian") ?: ""} · 03/10/2026",
                10,
                false,
                xam
            )
        )

        noiDung.addView(theThongTin)

        // DANH SÁCH MÓN
        val theMon = taoThe()

        theMon.addView(
            taoText(
                "Món đã đặt (${soLuong.sum()})",
                12,
                true,
                "#101828"
            )
        )

        var tongTien = 0L

        tenMon.forEachIndexed { index, mon ->
            val sl = soLuong.getOrElse(index) { 0 }
            val gia = donGia.getOrElse(index) { 0L }
            val thanhTien = sl * gia

            tongTien += thanhTien

            val dongMon = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            dongMon.addView(
                taoText("$sl x $mon", 10, false, "#344054")
            )

            dongMon.addView(
                View(this),
                LinearLayout.LayoutParams(0, 1, 1f)
            )

            dongMon.addView(
                taoText(formatTien(thanhTien), 10, false, "#344054")
            )

            theMon.addView(dongMon)
        }

        val ghiChu = intent.getStringExtra("ghiChu") ?: ""

        if (ghiChu.isNotBlank()) {
            val khungGhiChu = TextView(this).apply {
                text = "▢  Ghi chú: $ghiChu"
                textSize = 10f
                setTextColor(Color.parseColor(xam))
                setPadding(dp(8), dp(5), dp(8), dp(5))
                background = taoNen("#F9FAFB", "#F9FAFB", 7)
            }

            theMon.addView(khungGhiChu)
        }

        val duongKe = View(this).apply {
            setBackgroundColor(Color.parseColor("#EAECF0"))
        }

        theMon.addView(
            duongKe,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
            ).apply {
                topMargin = dp(8)
                bottomMargin = dp(8)
            }
        )

        val dongTong = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        dongTong.addView(
            taoText(
                "Tổng tiền · ${intent.getStringExtra("phuongThuc") ?: "Tiền mặt"}",
                10,
                false,
                xam
            )
        )

        dongTong.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        dongTong.addView(
            taoText(formatTien(tongTien), 15, true, "#101828")
        )

        theMon.addView(dongTong)
        noiDung.addView(theMon)

        // TIẾN TRÌNH ĐƠN HÀNG
        val theTienTrinh = taoThe()

        theTienTrinh.addView(
            taoText("Tiến trình đơn hàng", 12, true, "#101828")
        )

        val cacBuoc = listOf(
            "Đã đặt" to "12:18",
            "Quán xác nhận" to "12:19",
            "Đang chuẩn bị" to "Hiện tại",
            "Tài xế nhận đơn" to "Chưa có tài xế",
            "Đang giao" to "Chờ cập nhật",
            "Hoàn thành" to "Chờ cập nhật"
        )

        cacBuoc.forEachIndexed { index, buoc ->
            val dangHoanThanh = index <= 2
            val hienTai = index == 2

            val dong = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(5), 0, dp(5))
            }

            val dauCham = TextView(this).apply {
                text = if (dangHoanThanh) "●" else "○"
                textSize = 17f
                gravity = Gravity.CENTER

                setTextColor(
                    Color.parseColor(
                        if (dangHoanThanh) xanh else "#D0D5DD"
                    )
                )
            }

            dong.addView(
                dauCham,
                LinearLayout.LayoutParams(dp(26), dp(26))
            )

            dong.addView(
                taoText(
                    buoc.first,
                    10,
                    hienTai,
                    if (hienTai) xanh else "#344054"
                ),
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            dong.addView(
                taoText(
                    buoc.second,
                    9,
                    false,
                    if (hienTai) xanh else xam
                )
            )

            if (hienTai) {
                dong.background = taoNen(
                    "#ECFDF3",
                    "#ECFDF3",
                    8
                )
            }

            theTienTrinh.addView(dong)
        }

        noiDung.addView(theTienTrinh)

        scrollView.addView(noiDung)

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        // NÚT BÁO MÓN ĐÃ XONG
        val khungNut = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(14))
            setBackgroundColor(Color.WHITE)
        }

        val btnHoanThanh = MaterialButton(this).apply {
            text = "Báo món đã xong"
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.WHITE)

            backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    Color.parseColor(xanh)
                )

            cornerRadius = dp(30)
            insetTop = 0
            insetBottom = 0

            isEnabled = trangThai == DonHang.DANG_CHUAN_BI

            setOnClickListener {
                val ketQua = Intent().apply {
                    putExtra("maDon", maDon)
                }

                setResult(RESULT_OK, ketQua)
                finish()
            }
        }

        khungNut.addView(
            btnHoanThanh,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(46)
            )
        )

        root.addView(khungNut)

        // THANH ĐIỀU HƯỚNG
        val thanhDieuHuong = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(5), 0, dp(5))
            setBackgroundColor(Color.WHITE)
        }

        val cacMuc = listOf(
            "▦\nTổng quan",
            "▤\nĐơn hàng",
            "♧\nMón ăn",
            "◎\nTài khoản"
        )

        cacMuc.forEachIndexed { index, muc ->
            val item = TextView(this).apply {
                text = muc
                gravity = Gravity.CENTER
                textSize = 10f

                setTextColor(
                    Color.parseColor(
                        if (index == 1) xanh else "#737B8C"
                    )
                )

                if (index == 1) {
                    setTypeface(null, Typeface.BOLD)
                }
            }

            thanhDieuHuong.addView(
                item,
                LinearLayout.LayoutParams(0, dp(48), 1f)
            )
        }

        root.addView(thanhDieuHuong)

        setContentView(root)
    }

    private fun taoThe(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(10))
            background = taoNen("#FFFFFF", "#D1FAE5", 16)

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(10)
            }
        }
    }

    private fun taoText(
        noiDung: String,
        coChu: Int,
        dam: Boolean,
        mau: String
    ): TextView {
        return TextView(this).apply {
            text = noiDung
            textSize = coChu.toFloat()
            setTextColor(Color.parseColor(mau))
            setPadding(0, dp(4), 0, dp(4))

            if (dam) {
                setTypeface(null, Typeface.BOLD)
            }
        }
    }

    private fun taoNhan(
        noiDung: String,
        mauNen: String,
        mauChu: String
    ): TextView {
        return TextView(this).apply {
            text = noiDung
            textSize = 9f
            setTextColor(Color.parseColor(mauChu))
            setPadding(dp(7), dp(4), dp(7), dp(4))
            background = taoNen(mauNen, mauNen, 20)
        }
    }

    private fun taoNen(
        mauNen: String,
        mauVien: String,
        banKinh: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(mauNen))
            setStroke(dp(1), Color.parseColor(mauVien))
            cornerRadius = dp(banKinh).toFloat()
        }
    }

    private fun formatTien(soTien: Long): String {
        return NumberFormat.getNumberInstance(
            Locale("vi", "VN")
        ).format(soTien) + "đ"
    }

    private fun dp(giaTri: Int): Int {
        return (giaTri * resources.displayMetrics.density).toInt()
    }
}
