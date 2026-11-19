
package com.ute.foodgo.chuquan

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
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

    // HIỂN THỊ DANH SÁCH ĐƠN HÀNG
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

    // TẠO THẺ ĐƠN HÀNG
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

        dongDau.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )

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

            dongMon.addView(
                View(this),
                LinearLayout.LayoutParams(0, 1, 1f)
            )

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

        dongTien.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )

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
            taoNutGiaoDien("Từ chối", false) {
                hienThiLyDoTuChoi(maDon)
            }
        )

        dongNut.addView(
            taoNutGiaoDien("Nhận đơn", true) {
                thongBao("Chức năng nhận đơn chưa triển khai")
            }
        )

        the.addView(dongNut)

        the.layoutParams = thamSoThe

        return the
    }

    // TẠO NÚT TRÊN THẺ ĐƠN HÀNG
    private fun taoNutGiaoDien(
        noiDung: String,
        nutChinh: Boolean,
        hanhDong: () -> Unit
    ): TextView {

        return TextView(this).apply {
            text = noiDung
            gravity = Gravity.CENTER
            textSize = 10f
            setTypeface(null, Typeface.BOLD)

            setTextColor(
                if (nutChinh) Color.WHITE
                else Color.parseColor("#EF4444")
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

            setOnClickListener {
                hanhDong()
            }
        }
    }

    // BOTTOM SHEET TỪ CHỐI ĐƠN HÀNG
    private fun hienThiLyDoTuChoi(maDon: String) {
        val dialog = BottomSheetDialog(this)

        val khung = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(24))

            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadii = floatArrayOf(
                    dp(24).toFloat(), dp(24).toFloat(),
                    dp(24).toFloat(), dp(24).toFloat(),
                    0f, 0f, 0f, 0f
                )
            }
        }

        // Thanh kéo
        val thanhKeo = View(this).apply {
            background = taoNen("#D0D5DD", "#D0D5DD", 10)

            layoutParams = LinearLayout.LayoutParams(
                dp(36),
                dp(4)
            ).apply {
                gravity = Gravity.CENTER
                bottomMargin = dp(20)
            }
        }

        khung.addView(thanhKeo)

        // Tiêu đề
        khung.addView(
            taoText(
                "Từ chối đơn #$maDon",
                18,
                true,
                "#101828"
            )
        )

        khung.addView(
            taoText(
                "Chọn lý do để thông báo cho khách",
                13,
                false,
                "#667085"
            )
        )

        val cacLyDo = listOf(
            "Hết món",
            "Quán đang quá tải",
            "Quán sắp đóng cửa",
            "Lý do khác"
        )

        val nhomLyDo = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
            setPadding(0, dp(12), 0, dp(8))
        }

        val cacNut = mutableListOf<RadioButton>()

        // Danh sách lý do
        cacLyDo.forEachIndexed { index, lyDo ->
            val nut = RadioButton(this).apply {
                id = View.generateViewId()
                text = lyDo
                textSize = 14f
                setTextColor(Color.parseColor("#101828"))

                buttonTintList =
                    android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#16A34A")
                    )

                setPadding(dp(8), dp(8), dp(8), dp(8))

                background = taoNen(
                    if (index == 0) "#ECFDF3" else "#FFFFFF",
                    if (index == 0) "#ECFDF3" else "#E4E7EC",
                    12
                )

                layoutParams = RadioGroup.LayoutParams(
                    RadioGroup.LayoutParams.MATCH_PARENT,
                    dp(52)
                ).apply {
                    bottomMargin = dp(7)
                }
            }

            cacNut.add(nut)
            nhomLyDo.addView(nut)
        }

        // Mặc định chọn Hết món
        cacNut[0].isChecked = true

        khung.addView(nhomLyDo)

        // Ô nhập lý do khác
        val oNhap = EditText(this).apply {
            hint = "Nhập lý do từ chối"
            textSize = 13f
            setPadding(dp(12), dp(10), dp(12), dp(10))
            visibility = View.GONE
            background = taoNen("#FFFFFF", "#D0D5DD", 10)
        }

        khung.addView(
            oNhap,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48)
            ).apply {
                bottomMargin = dp(12)
            }
        )

        // Xử lý chọn lý do
        nhomLyDo.setOnCheckedChangeListener { _, checkedId ->
            cacNut.forEachIndexed { index, nut ->
                val dangChon = nut.id == checkedId

                nut.background = taoNen(
                    if (dangChon) "#ECFDF3" else "#FFFFFF",
                    if (dangChon) "#ECFDF3" else "#E4E7EC",
                    12
                )

                if (dangChon && index == 3) {
                    oNhap.visibility = View.VISIBLE
                } else if (dangChon) {
                    oNhap.visibility = View.GONE
                }
            }
        }

        // Nhóm nút
        val nhomNut = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val btnQuayLai = MaterialButton(this).apply {
            text = "Quay lại"
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.parseColor("#667085"))

            backgroundTintList =
                android.content.res.ColorStateList.valueOf(Color.WHITE)

            strokeWidth = dp(1)
            strokeColor =
                android.content.res.ColorStateList.valueOf(
                    Color.parseColor("#D0D5DD")
                )

            cornerRadius = dp(30)
            insetTop = 0
            insetBottom = 0

            layoutParams = LinearLayout.LayoutParams(
                0,
                dp(46),
                1f
            ).apply {
                marginEnd = dp(8)
            }

            setOnClickListener {
                dialog.dismiss()
            }
        }

        val btnXacNhan = MaterialButton(this).apply {
            text = "Xác nhận từ chối"
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.WHITE)

            backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    Color.parseColor("#EF4444")
                )

            cornerRadius = dp(30)
            insetTop = 0
            insetBottom = 0

            layoutParams = LinearLayout.LayoutParams(
                0,
                dp(46),
                1f
            ).apply {
                marginStart = dp(2)
            }

            setOnClickListener {
                val viTri = cacNut.indexOfFirst {
                    it.isChecked
                }

                if (viTri == -1) {
                    thongBao("Vui lòng chọn lý do từ chối")
                    return@setOnClickListener
                }

                val lyDo = if (viTri == 3) {
                    oNhap.text.toString().trim()
                } else {
                    cacLyDo[viTri]
                }

                if (lyDo.isEmpty()) {
                    thongBao("Vui lòng nhập lý do từ chối")
                    return@setOnClickListener
                }

                thongBao("Đã từ chối đơn $maDon: $lyDo")
                dialog.dismiss()
            }
        }

        nhomNut.addView(btnQuayLai)
        nhomNut.addView(btnXacNhan)

        khung.addView(nhomNut)

        dialog.setContentView(khung)

        dialog.setOnShowListener {
            val bottomSheet = dialog.findViewById<View>(
                com.google.android.material.R.id.design_bottom_sheet
            )

            bottomSheet?.let {
                it.setBackgroundColor(Color.TRANSPARENT)

                BottomSheetBehavior.from(it).apply {
                    state = BottomSheetBehavior.STATE_EXPANDED
                    skipCollapsed = true
                }
            }
        }

        dialog.show()
    }

    // TẠO NHÃN TRẠNG THÁI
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

    // TẠO TEXTVIEW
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

    // TẠO BACKGROUND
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

    // CHUYỂN ĐỔI DP
    private fun dp(giaTri: Int): Int {
        return (giaTri * resources.displayMetrics.density).toInt()
    }

    // HIỂN THỊ THÔNG BÁO
    private fun thongBao(noiDung: String) {
        Toast.makeText(
            this,
            noiDung,
            Toast.LENGTH_SHORT
        ).show()
    }
}
