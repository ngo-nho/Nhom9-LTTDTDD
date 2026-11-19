package com.ute.foodgo.chuquan
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityQuanLyDonHangBinding

class QuanLyDonHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuanLyDonHangBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityQuanLyDonHangBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.navTongQuan.setOnClickListener {
            val intent = Intent(this, TrangChuChuQuanActivity::class.java)
            startActivity(intent)
            finish()
        }

        hienThiDanhSachDonHang()
    }

    private fun hienThiDanhSachDonHang() {
        binding.danhSachDonHang.removeAllViews()

        binding.danhSachDonHang.addView(
            taoTheDonHang(
                "FG1024",
                "Nguyễn Văn An",
                "0905 123 456",
                "12 Phan Bội Châu, Hội An",
                listOf("2x Phở Bò Tái", "1x Cơm Tấm Sườn"),
                listOf("90.000đ", "25.000đ"),
                "Ít cay",
                "115.000đ",
                "12:30"
            )
        )

        binding.danhSachDonHang.addView(
            taoTheDonHang(
                "FG1023",
                "Trần Thị Bích",
                "0912 345 789",
                "Đường Bà Triệu, Hội An",
                listOf("1x Bún Bò Huế", "1x Chả Giò"),
                listOf("55.000đ", "25.000đ"),
                "Không hành, để riêng đá",
                "80.000đ",
                "12:28"
            )
        )

        binding.danhSachDonHang.addView(
            taoTheDonHang(
                "FG1022",
                "Lê Minh Hoàng",
                "0988 111 222",
                "Cẩm Phô, Hội An",
                listOf("1x Mì Quảng", "1x Trà Đào"),
                listOf("45.000đ", "20.000đ"),
                "Ít dầu",
                "65.000đ",
                "12:25"
            )
        )
    }

    private fun taoTheDonHang(
        maDon: String,
        tenKhach: String,
        soDienThoai: String,
        diaChi: String,
        danhSachMon: List<String>,
        danhSachGia: List<String>,
        ghiChu: String,
        tongTien: String,
        thoiGian: String
    ): LinearLayout {

        val the = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(11), dp(10), dp(11), dp(10))
            background = taoNen("#FFFFFF", "#D1FAE5", 16)
            elevation = dp(2).toFloat()
        }

        val thamSoThe = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(14)
        }

        val dongDau = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        dongDau.addView(
            taoText("#$maDon", 14, true, "#111827")
        )

        dongDau.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))

        dongDau.addView(
            taoNhan("Mới", "#FEF2F2", "#EF4444")
        )

        dongDau.addView(
            taoNhan("Chờ xác nhận", "#FFF7ED", "#F59E0B")
        )

        the.addView(dongDau)

        the.addView(
            taoText("♙  $tenKhach", 11, false, "#344054")
        )

        the.addView(
            taoText("☎  $soDienThoai", 10, false, "#667085")
        )

        the.addView(
            taoText("⌖  $diaChi", 10, false, "#667085")
        )

        danhSachMon.forEachIndexed { index, tenMon ->
            val dongMon = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            dongMon.addView(
                taoText(tenMon, 10, false, "#344054")
            )

            dongMon.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))

            dongMon.addView(
                taoText(danhSachGia[index], 9, false, "#737B8C")
            )

            the.addView(dongMon)
        }

        val ghiChuView = TextView(this).apply {
            text = "▢  Ghi chú: $ghiChu"
            textSize = 9f
            setTextColor(Color.parseColor("#667085"))
            setPadding(dp(7), dp(5), dp(7), dp(5))
            background = taoNen("#F9FAFB", "#F9FAFB", 6)
        }

        the.addView(
            ghiChuView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(5)
                bottomMargin = dp(5)
            }
        )

        val dongTien = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        dongTien.addView(
            taoText("Tiền mặt", 10, false, "#737B8C")
        )

        dongTien.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))

        dongTien.addView(
            taoText(tongTien, 14, true, "#111827")
        )

        the.addView(dongTien)

        the.addView(
            taoText("◷  Đặt lúc $thoiGian", 10, true, "#F59E0B")
        )

        val dongNut = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        dongNut.addView(
            taoNutGiaoDien("Từ chối", false)
        )

        dongNut.addView(
            taoNutGiaoDien("Nhận đơn", true)
        )

        the.addView(dongNut)
        the.layoutParams = thamSoThe

        return the
    }

    private fun taoNutGiaoDien(
        noiDung: String,
        nutChinh: Boolean
    ): TextView {
        return TextView(this).apply {
            text = noiDung
            gravity = Gravity.CENTER
            textSize = 10f
            setTypeface(null, Typeface.BOLD)
            setTextColor(
                if (nutChinh) Color.WHITE else Color.parseColor("#EF4444")
            )

            background = taoNen(
                if (nutChinh) "#16A34A" else "#FFFFFF",
                if (nutChinh) "#16A34A" else "#EF4444",
                12
            )

            layoutParams = LinearLayout.LayoutParams(
                0,
                dp(40),
                1f
            ).apply {
                topMargin = dp(7)
                marginStart = dp(3)
                marginEnd = dp(3)
            }
        }
    }

    private fun taoNhan(
        noiDung: String,
        nen: String,
        mauChu: String
    ): TextView {
        return TextView(this).apply {
            text = noiDung
            textSize = 9f
            setTextColor(Color.parseColor(mauChu))
            setPadding(dp(7), dp(4), dp(7), dp(4))
            background = taoNen(nen, nen, 20)
        }
    }

    private fun taoText(
        noiDung: String,
        coChu: Int,
        dam: Boolean,
        mauChu: String
    ): TextView {
        return TextView(this).apply {
            text = noiDung
            textSize = coChu.toFloat()
            setTextColor(Color.parseColor(mauChu))
            setPadding(0, dp(3), 0, dp(3))

            if (dam) {
                setTypeface(null, Typeface.BOLD)
            }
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

    private fun dp(giaTri: Int): Int {
        return (giaTri * resources.displayMetrics.density).toInt()
    }
}
