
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
import com.ute.foodgo.chuquan.TaiKhoanChuQuanActivity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class QuanLyDonHangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuanLyDonHangBinding

    // DANH SÁCH ĐƠN CHỜ XÁC NHẬN
    private val danhSachChoXacNhan = mutableListOf(
        DonHang(
            "FG1024",
            "Nguyễn Văn An",
            "0905 123 456",
            "12 Phan Bội Châu, Hội An",
            listOf(
                MonDat("Phở Bò Tái", 2, 45000),
                MonDat("Cơm Tấm Sườn", 1, 25000)
            ),
            "Ít cay",
            "Tiền mặt",
            "12:30",
            DonHang.CHO_XAC_NHAN
        ),
        DonHang(
            "FG1023",
            "Trần Thị Bích",
            "0912 345 789",
            "Đường Bà Triệu, Hội An",
            listOf(
                MonDat("Bún Bò Huế", 1, 55000),
                MonDat("Chả Giò", 1, 25000)
            ),
            "Không hành, để riêng đá",
            "Tiền mặt",
            "12:28",
            DonHang.CHO_XAC_NHAN
        ),
        DonHang(
            "FG1022",
            "Lê Minh Hoàng",
            "0988 111 222",
            "Cẩm Phô, Hội An",
            listOf(
                MonDat("Mì Quảng", 1, 45000),
                MonDat("Trà Đào", 1, 20000)
            ),
            "Ít dầu",
            "Tiền mặt",
            "12:25",
            DonHang.CHO_XAC_NHAN
        )
    )

    // DANH SÁCH ĐƠN ĐANG CHUẨN BỊ
    private val danhSachDangChuanBi = mutableListOf(
        DonHang(
            "FG1021",
            "Phạm Hoàng Mai",
            "0987 654 321",
            "Hội An",
            listOf(
                MonDat("Cơm Tấm Sườn Nướng", 2, 45000),
                MonDat("Trà Đào", 1, 25000)
            ),
            "Ít cay",
            "Tiền mặt",
            "12:18",
            DonHang.DANG_CHUAN_BI
        ),
        DonHang(
            "FG1020",
            "Lê Minh Tuấn",
            "0911 222 333",
            "Hội An",
            listOf(
                MonDat("Bún Chả", 1, 50000),
                MonDat("Pepsi", 1, 20000)
            ),
            "",
            "Tiền mặt",
            "12:12",
            DonHang.DANG_CHUAN_BI
        )
    )

    // DANH SÁCH ĐƠN SẴN SÀNG VÀ ĐÃ HỦY
    private val danhSachSanSang = mutableListOf<DonHang>()
    private val danhSachDaHuy = mutableListOf<DonHang>()

    private val thoiGianHuy = mutableMapOf<String, String>()

    private var tabDangChon = DonHang.CHO_XAC_NHAN

    companion object {
        private const val REQUEST_CHI_TIET = 1001
    }

    // KHỞI TẠO ACTIVITY
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityQuanLyDonHangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ĐIỀU HƯỚNG BOTTOM NAVIGATION

        // Trang tổng quan
        binding.navTongQuan.setOnClickListener {
            startActivity(Intent(this, TrangChuChuQuanActivity::class.java))
            finish()
        }

        // Trang tài khoản
        binding.navTaiKhoan.setOnClickListener {
            startActivity(Intent(this, TaiKhoanChuQuanActivity::class.java))
            finish()
        }

        // CHUYỂN TAB CHỜ XÁC NHẬN
        binding.btnChoXacNhan.setOnClickListener {
            hienThiTab(DonHang.CHO_XAC_NHAN)
        }

        // CHUYỂN TAB ĐANG CHUẨN BỊ
        binding.btnDangChuanBi.setOnClickListener {
            hienThiTab(DonHang.DANG_CHUAN_BI)
        }

        // CHUYỂN TAB SẴN SÀNG
        binding.btnSanSang.setOnClickListener {
            hienThiTab(DonHang.SAN_SANG)
        }

        // CHUYỂN TAB ĐÃ HỦY
        binding.btnDaHuy.setOnClickListener {
            hienThiTab(DonHang.DA_HUY)
        }

        val tabCanMo = intent.getStringExtra("TAB_DON_HANG")
            ?: DonHang.CHO_XAC_NHAN

        hienThiTab(tabCanMo)
    }
    // CHUYỂN TAB
    private fun hienThiTab(tab: String) {
        tabDangChon = tab

        val cacTab = listOf(
            binding.btnChoXacNhan to DonHang.CHO_XAC_NHAN,
            binding.btnDangChuanBi to DonHang.DANG_CHUAN_BI,
            binding.btnSanSang to DonHang.SAN_SANG,
            binding.btnDaHuy to DonHang.DA_HUY
        )

        cacTab.forEach { (view, trangThai) ->
            val dangChon = tab == trangThai

            view.background = taoNen(
                if (dangChon) "#16A34A" else "#ECFDF3",
                if (dangChon) "#16A34A" else "#ECFDF3",
                30
            )

            view.setTextColor(
                Color.parseColor(
                    if (dangChon) "#FFFFFF" else "#16A34A"
                )
            )
        }

        binding.btnChoXacNhan.text =
            "Chờ xác nhận (${danhSachChoXacNhan.size})"

        binding.btnDangChuanBi.text =
            "Đang chuẩn bị (${danhSachDangChuanBi.size})"

        binding.btnSanSang.text =
            "Sẵn sàng (${danhSachSanSang.size})"

        binding.btnDaHuy.text =
            "Đã hủy (${danhSachDaHuy.size})"

        hienThiDanhSachDonHang()
    }

    // HIỂN THỊ DANH SÁCH ĐƠN HÀNG
    private fun hienThiDanhSachDonHang() {
        binding.danhSachDonHang.removeAllViews()

        val danhSach: List<DonHang> = when (tabDangChon) {
            DonHang.CHO_XAC_NHAN -> danhSachChoXacNhan
            DonHang.DANG_CHUAN_BI -> danhSachDangChuanBi
            DonHang.SAN_SANG -> danhSachSanSang
            DonHang.DA_HUY -> danhSachDaHuy
            else -> emptyList()
        }

        binding.tvSoLuongDon.text = when (tabDangChon) {
            DonHang.CHO_XAC_NHAN ->
                "${danhSach.size} đơn chờ xác nhận"

            DonHang.DANG_CHUAN_BI ->
                "${danhSach.size} đơn đang chuẩn bị"

            DonHang.SAN_SANG ->
                "${danhSach.size} đơn sẵn sàng"

            DonHang.DA_HUY ->
                "${danhSach.size} đơn đã hủy"

            else -> "${danhSach.size} đơn hàng"
        }

        if (danhSach.isEmpty()) {
            val text = taoText(
                "Không có đơn hàng",
                13,
                false,
                "#737B8C"
            )

            text.gravity = Gravity.CENTER
            text.setPadding(0, dp(35), 0, dp(35))
            binding.danhSachDonHang.addView(text)
            return
        }

        danhSach.forEach { donHang ->
            val the = when (tabDangChon) {
                DonHang.CHO_XAC_NHAN ->
                    taoTheDonChoXacNhan(donHang)

                DonHang.DANG_CHUAN_BI ->
                    taoTheDonDangChuanBi(donHang)

                DonHang.SAN_SANG ->
                    taoTheDonDangChuanBi(donHang)

                DonHang.DA_HUY ->
                    taoTheDonDaHuy(donHang)

                else -> null
            }

            if (the != null) {
                binding.danhSachDonHang.addView(the)
            }
        }
    }

    // TẠO THẺ ĐƠN CHỜ XÁC NHẬN
    private fun taoTheDonChoXacNhan(
        donHang: DonHang
    ): LinearLayout {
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
        themGhiChu(the, donHang)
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

    // TẠO THẺ ĐƠN ĐANG CHUẨN BỊ VÀ SẴN SÀNG
    private fun taoTheDonDangChuanBi(
        donHang: DonHang
    ): LinearLayout {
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

        val trangThai = if (
            donHang.trangThai == DonHang.SAN_SANG
        ) {
            "Sẵn sàng"
        } else {
            "Đang chuẩn bị"
        }

        dongDau.addView(
            taoNhan(trangThai, "#DBEAFE", "#2563EB")
        )

        the.addView(dongDau)

        the.addView(
            taoText(
                "${donHang.tenKhach} · ${donHang.soDienThoai}",
                11,
                true,
                "#344054"
            )
        )

        themDanhSachMon(the, donHang)
        themDongThanhTien(the, donHang)

        val moTaTrangThai = if (
            donHang.trangThai == DonHang.SAN_SANG
        ) {
            "Đã làm xong"
        } else {
            "Đang làm"
        }

        the.addView(
            taoText(
                "◷  Đã nhận lúc ${donHang.thoiGian} · $moTaTrangThai",
                10,
                true,
                "#F59E0B"
            )
        )

        val xemChiTiet = TextView(this).apply {
            text = "Xem chi tiết >"
            textSize = 10f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#16A34A"))
            gravity = Gravity.END
            setPadding(0, dp(8), 0, dp(1))

            setOnClickListener {
                moChiTietDonHang(donHang)
            }
        }

        the.addView(xemChiTiet)

        return the
    }

    // TẠO THẺ ĐƠN ĐÃ HỦY
    private fun taoTheDonDaHuy(
        donHang: DonHang
    ): LinearLayout {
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

        return the
    }

    // MỞ CHI TIẾT ĐƠN HÀNG
    private fun moChiTietDonHang(donHang: DonHang) {
        val intent = Intent(
            this,
            ChiTietDonHangActivity::class.java
        ).apply {
            putExtra("maDon", donHang.maDon)
            putExtra("tenKhach", donHang.tenKhach)
            putExtra("soDienThoai", donHang.soDienThoai)
            putExtra("diaChi", donHang.diaChi)
            putExtra("ghiChu", donHang.ghiChu)
            putExtra("phuongThuc", donHang.phuongThuc)
            putExtra("thoiGian", donHang.thoiGian)
            putExtra("trangThai", donHang.trangThai)
            putExtra("tongTien", donHang.tongTien)

            putStringArrayListExtra(
                "tenMon",
                ArrayList(donHang.danhSachMon.map { it.tenMon })
            )

            putIntegerArrayListExtra(
                "soLuong",
                ArrayList(donHang.danhSachMon.map { it.soLuong })
            )

            putExtra(
                "donGia",
                donHang.danhSachMon.map { it.donGia }.toLongArray()
            )
        }

        startActivityForResult(intent, REQUEST_CHI_TIET)
    }

    // NHẬN KẾT QUẢ TỪ MÀN HÌNH CHI TIẾT
    @Deprecated("Dùng để nhận kết quả từ màn hình chi tiết")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (
            requestCode == REQUEST_CHI_TIET &&
            resultCode == RESULT_OK
        ) {
            val maDon = data?.getStringExtra("maDon") ?: return

            val donHang = danhSachDangChuanBi.find {
                it.maDon == maDon
            } ?: return

            donHang.trangThai = DonHang.SAN_SANG

            danhSachDangChuanBi.remove(donHang)
            danhSachSanSang.add(0, donHang)

            hienThiTab(DonHang.SAN_SANG)

            thongBao("Đơn $maDon đã sẵn sàng")
        }
    }

    // HIỂN THỊ BOTTOM SHEET TỪ CHỐI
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

                oNhap.visibility = if (
                    dangChon && index == 3
                ) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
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
            val viTri = cacNut.indexOfFirst {
                it.isChecked
            }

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

    // XỬ LÝ TỪ CHỐI ĐƠN
    private fun tuChoiDonHang(
        maDon: String,
        lyDo: String
    ) {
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

    // THÊM THÔNG TIN KHÁCH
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

    // THÊM DANH SÁCH MÓN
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

    // THÊM GHI CHÚ
    private fun themGhiChu(
        the: LinearLayout,
        donHang: DonHang
    ) {
        if (donHang.ghiChu.isBlank()) return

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
            taoText(
                formatTien(donHang.tongTien),
                14,
                true,
                "#111827"
            )
        )

        the.addView(dongTien)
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

    // TẠO NÚT BOTTOM SHEET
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

            setOnClickListener {
                hanhDong()
            }
        }
    }

    // TẠO NÚT TRÊN THẺ ĐƠN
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

    // ĐỊNH DẠNG TIỀN
    private fun formatTien(soTien: Long): String {
        return NumberFormat.getNumberInstance(
            Locale("vi", "VN")
        ).format(soTien) + "đ"
    }

    // CHUYỂN DP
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
