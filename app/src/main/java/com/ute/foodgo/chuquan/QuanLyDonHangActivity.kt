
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
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class QuanLyDonHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuanLyDonHangBinding

    private val danhSachChoXacNhan = mutableListOf(
        DonHang(
            maDon = "FG1024",
            tenKhach = "Nguyễn Văn An",
            soDienThoai = "0905 123 456",
            diaChi = "12 Phan Bội Châu, Hội An",
            danhSachMon = listOf(
                MonDat("Phở Bò Tái", 2, 45000),
                MonDat("Cơm Tấm Sườn", 1, 25000)
            ),
            ghiChu = "Ít cay",
            phuongThuc = "Tiền mặt",
            thoiGian = "12:30",
            trangThai = DonHang.CHO_XAC_NHAN
        ),
        DonHang(
            maDon = "FG1023",
            tenKhach = "Trần Thị Bích",
            soDienThoai = "0912 345 789",
            diaChi = "Đường Bà Triệu, Hội An",
            danhSachMon = listOf(
                MonDat("Bún Bò Huế", 1, 55000),
                MonDat("Chả Giò", 1, 25000)
            ),
            ghiChu = "Không hành, để riêng đá",
            phuongThuc = "Tiền mặt",
            thoiGian = "12:28",
            trangThai = DonHang.CHO_XAC_NHAN
        ),
        DonHang(
            maDon = "FG1022",
            tenKhach = "Lê Minh Hoàng",
            soDienThoai = "0988 111 222",
            diaChi = "Cẩm Phô, Hội An",
            danhSachMon = listOf(
                MonDat("Mì Quảng", 1, 45000),
                MonDat("Trà Đào", 1, 20000)
            ),
            ghiChu = "Ít dầu",
            phuongThuc = "Tiền mặt",
            thoiGian = "12:25",
            trangThai = DonHang.CHO_XAC_NHAN
        )
    )

    private val danhSachDaHuy = mutableListOf<DonHang>()

    // Lưu thời gian hủy theo mã đơn
    private val thoiGianHuy = mutableMapOf<String, String>()

    private var tabDangChon = DonHang.CHO_XAC_NHAN

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityQuanLyDonHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.navTongQuan.setOnClickListener {
            startActivity(
                Intent(this, TrangChuChuQuanActivity::class.java)
            )
            finish()
        }

        binding.btnChoXacNhan.setOnClickListener {
            hienThiTab(DonHang.CHO_XAC_NHAN)
        }

        binding.btnDaHuy.setOnClickListener {
            hienThiTab(DonHang.DA_HUY)
        }

        hienThiTab(DonHang.CHO_XAC_NHAN)
    }

    // CHUYỂN TAB
    private fun hienThiTab(tab: String) {
        tabDangChon = tab

        val dangCho = tab == DonHang.CHO_XAC_NHAN

        binding.btnChoXacNhan.background = taoNen(
            if (dangCho) "#16A34A" else "#ECFDF3",
            if (dangCho) "#16A34A" else "#ECFDF3",
            30
        )

        binding.btnChoXacNhan.setTextColor(
            Color.parseColor(if (dangCho) "#FFFFFF" else "#16A34A")
        )

        binding.btnDaHuy.background = taoNen(
            if (!dangCho) "#16A34A" else "#ECFDF3",
            if (!dangCho) "#16A34A" else "#ECFDF3",
            30
        )

        binding.btnDaHuy.setTextColor(
            Color.parseColor(if (!dangCho) "#FFFFFF" else "#16A34A")
        )

        binding.btnChoXacNhan.text =
            "Chờ xác nhận (${danhSachChoXacNhan.size})"

        binding.btnDaHuy.text =
            "Đã hủy (${danhSachDaHuy.size})"

        hienThiDanhSachDonHang()
    }

    // HIỂN THỊ DANH SÁCH
    private fun hienThiDanhSachDonHang() {
        binding.danhSachDonHang.removeAllViews()

        val danhSach = if (tabDangChon == DonHang.CHO_XAC_NHAN) {
            danhSachChoXacNhan
        } else {
            danhSachDaHuy
        }

        binding.tvSoLuongDon.text = if (
            tabDangChon == DonHang.CHO_XAC_NHAN
        ) {
            "${danhSach.size} đơn chờ xác nhận"
        } else {
            "${danhSach.size} đơn đã hủy"
        }

        if (danhSach.isEmpty()) {
            val noiDung = if (
                tabDangChon == DonHang.CHO_XAC_NHAN
            ) {
                "Không có đơn hàng chờ xác nhận"
            } else {
                "Chưa có đơn hàng bị hủy"
            }

            val text = taoText(noiDung, 13, false, "#737B8C")
            text.gravity = Gravity.CENTER
            text.setPadding(0, dp(35), 0, dp(35))
            binding.danhSachDonHang.addView(text)
            return
        }

        danhSach.forEach { donHang ->
            val the = if (tabDangChon == DonHang.CHO_XAC_NHAN) {
                taoTheDonHang(donHang)
            } else {
                taoTheDonHangDaHuy(donHang)
            }

            binding.danhSachDonHang.addView(the)
        }
    }

    // TẠO THẺ ĐƠN CHỜ XÁC NHẬN
    private fun taoTheDonHang(donHang: DonHang): LinearLayout {
        val the = taoKhungThe("#D1FAE5")

        val dongDau = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        dongDau.addView(
            taoText("#${donHang.maDon}", 14, true, "#111827")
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

        themThongTinKhach(the, donHang)
        themDanhSachMon(the, donHang)

        val ghiChu = TextView(this).apply {
            text = "▢  Ghi chú: ${donHang.ghiChu}"
            textSize = 9f
            setTextColor(Color.parseColor("#667085"))
            setPadding(dp(7), dp(5), dp(7), dp(5))
            background = taoNen("#F9FAFB", "#F9FAFB", 6)
        }

        the.addView(
            ghiChu,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(5)
                bottomMargin = dp(5)
            }
        )

        themDongThanhTien(the, donHang)

        the.addView(
            taoText(
                "◷  Đặt lúc ${donHang.thoiGian}",
                10,
                true,
                "#F59E0B"
            )
        )

        val dongNut = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        dongNut.addView(
            taoNutGiaoDien("Từ chối", false) {
                hienThiLyDoTuChoi(donHang.maDon)
            }
        )

        dongNut.addView(
            taoNutGiaoDien("Nhận đơn", true) {
                thongBao("Chức năng nhận đơn chưa triển khai")
            }
        )

        the.addView(dongNut)

        return the
    }

    // TẠO THẺ ĐƠN ĐÃ HỦY
    private fun taoTheDonHangDaHuy(donHang: DonHang): LinearLayout {
        val the = taoKhungThe("#FEE2E2")

        val dongDau = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        dongDau.addView(
            taoText("#${donHang.maDon}", 14, true, "#111827")
        )

        dongDau.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        dongDau.addView(
            taoNhan("Đã hủy", "#FEF2F2", "#EF4444")
        )

        the.addView(dongDau)

        the.addView(
            taoText(
                "♙  ${donHang.tenKhach} · ${donHang.soDienThoai}",
                11,
                false,
                "#344054"
            )
        )

        themDanhSachMon(the, donHang)
        themDongThanhTien(the, donHang)

        val khungLyDo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(9), dp(7), dp(9), dp(7))
            background = taoNen("#FEF2F2", "#FEF2F2", 8)
        }

        khungLyDo.addView(
            taoText(
                "⚠  Quán từ chối · ${donHang.lyDoTuChoi}",
                10,
                true,
                "#EF4444"
            )
        )

        khungLyDo.addView(
            taoText(
                "Hủy lúc ${thoiGianHuy[donHang.maDon] ?: "--:--"}",
                9,
                false,
                "#98A2B3"
            )
        )

        the.addView(
            khungLyDo,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(7)
            }
        )

        val xemChiTiet = TextView(this).apply {
            text = "Xem chi tiết >"
            textSize = 10f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#16A34A"))
            gravity = Gravity.END
            setPadding(0, dp(8), 0, dp(1))
        }

        the.addView(xemChiTiet)

        return the
    }

    // KHUNG THẺ CHUNG
    private fun taoKhungThe(mauVien: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(11), dp(10), dp(11), dp(10))
            background = taoNen("#FFFFFF", mauVien, 16)
            elevation = dp(2).toFloat()

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(14)
            }
        }
    }

    // THÔNG TIN KHÁCH HÀNG
    private fun themThongTinKhach(
        the: LinearLayout,
        donHang: DonHang
    ) {
        the.addView(
            taoText("♙  ${donHang.tenKhach}", 11, false, "#344054")
        )

        the.addView(
            taoText("☎  ${donHang.soDienThoai}", 10, false, "#667085")
        )

        the.addView(
            taoText("⌖  ${donHang.diaChi}", 10, false, "#667085")
        )
    }

    // DANH SÁCH MÓN
    private fun themDanhSachMon(
        the: LinearLayout,
        donHang: DonHang
    ) {
        donHang.danhSachMon.forEach { mon ->
            val dongMon = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            dongMon.addView(
                taoText(
                    "${mon.soLuong}x ${mon.tenMon}",
                    10,
                    false,
                    "#344054"
                )
            )

            dongMon.addView(
                View(this),
                LinearLayout.LayoutParams(0, 1, 1f)
            )

            dongMon.addView(
                taoText(
                    formatTien(mon.soLuong * mon.donGia),
                    9,
                    false,
                    "#737B8C"
                )
            )

            the.addView(dongMon)
        }
    }

    // TỔNG TIỀN
    private fun themDongThanhTien(
        the: LinearLayout,
        donHang: DonHang
    ) {
        val dongTien = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        dongTien.addView(
            taoText(donHang.phuongThuc, 10, false, "#737B8C")
        )

        dongTien.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        dongTien.addView(
            taoText(formatTien(donHang.tongTien), 14, true, "#111827")
        )

        the.addView(dongTien)
    }

    // BOTTOM SHEET TỪ CHỐI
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

        khung.addView(
            taoText("Từ chối đơn #$maDon", 18, true, "#101828")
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

        cacNut[0].isChecked = true
        khung.addView(nhomLyDo)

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

        nhomLyDo.setOnCheckedChangeListener { _, checkedId ->
            cacNut.forEachIndexed { index, nut ->
                val dangChon = nut.id == checkedId

                nut.background = taoNen(
                    if (dangChon) "#ECFDF3" else "#FFFFFF",
                    if (dangChon) "#ECFDF3" else "#E4E7EC",
                    12
                )

                oNhap.visibility =
                    if (dangChon && index == 3) View.VISIBLE
                    else View.GONE
            }
        }

        val nhomNut = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val btnQuayLai = taoNutBottomSheet(
            "Quay lại",
            "#FFFFFF",
            "#667085",
            "#D0D5DD"
        ) {
            dialog.dismiss()
        }

        val btnXacNhan = taoNutBottomSheet(
            "Xác nhận từ chối",
            "#EF4444",
            "#FFFFFF",
            "#EF4444"
        ) {
            val viTri = cacNut.indexOfFirst { it.isChecked }

            if (viTri == -1) {
                thongBao("Vui lòng chọn lý do từ chối")
                return@taoNutBottomSheet
            }

            val lyDo = if (viTri == 3) {
                oNhap.text.toString().trim()
            } else {
                cacLyDo[viTri]
            }

            if (lyDo.isEmpty()) {
                thongBao("Vui lòng nhập lý do từ chối")
                return@taoNutBottomSheet
            }

            tuChoiDonHang(maDon, lyDo)
            dialog.dismiss()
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

    // NÚT BOTTOM SHEET
    private fun taoNutBottomSheet(
        noiDung: String,
        nen: String,
        mauChu: String,
        mauVien: String,
        hanhDong: () -> Unit
    ): MaterialButton {
        return MaterialButton(this).apply {
            text = noiDung
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.parseColor(mauChu))

            backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    Color.parseColor(nen)
                )

            strokeWidth = dp(1)
            strokeColor =
                android.content.res.ColorStateList.valueOf(
                    Color.parseColor(mauVien)
                )

            cornerRadius = dp(30)
            insetTop = 0
            insetBottom = 0

            layoutParams = LinearLayout.LayoutParams(
                0,
                dp(46),
                1f
            ).apply {
                marginStart = dp(3)
                marginEnd = dp(3)
            }

            setOnClickListener { hanhDong() }
        }
    }

    // XỬ LÝ TỪ CHỐI ĐƠN
    private fun tuChoiDonHang(maDon: String, lyDo: String) {
        val donHang = danhSachChoXacNhan.find {
            it.maDon == maDon
        }

        if (donHang == null) {
            thongBao("Không tìm thấy đơn hàng")
            return
        }

        donHang.trangThai = DonHang.DA_HUY
        donHang.lyDoTuChoi = lyDo

        thoiGianHuy[maDon] = SimpleDateFormat(
            "HH:mm",
            Locale.getDefault()
        ).format(Date())

        danhSachChoXacNhan.remove(donHang)
        danhSachDaHuy.add(0, donHang)

        hienThiTab(DonHang.DA_HUY)

        thongBao("Đã từ chối đơn $maDon")
    }

    // TẠO NÚT ĐƠN HÀNG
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

            setOnClickListener { hanhDong() }
        }
    }

    // TẠO NHÃN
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

    // BACKGROUND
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

    // ĐỊNH DẠNG TIỀN
    private fun formatTien(soTien: Long): String {
        return NumberFormat.getNumberInstance(
            Locale("vi", "VN")
        ).format(soTien) + "đ"
    }

    // DP
    private fun dp(giaTri: Int): Int {
        return (giaTri * resources.displayMetrics.density).toInt()
    }

    // THÔNG BÁO
    private fun thongBao(noiDung: String) {
        Toast.makeText(
            this,
            noiDung,
            Toast.LENGTH_SHORT
        ).show()
    }
}
