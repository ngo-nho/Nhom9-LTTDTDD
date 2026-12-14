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
    private var trangThai = DonHang.CHO_XAC_NHAN
    private var donHangHienTai: DonHang? = null

    private lateinit var root: LinearLayout

    private val tenMon = arrayListOf<String>()
    private val soLuong = arrayListOf<Int>()
    private var donGia = longArrayOf()

    private val xanh = "#16A34A"
    private val xam = "#667085"
    private var phuongThucGiao = "HOA_TOC"
    private var laChuyenGhep = false
    private var khongLayNhua = false
    private var diemEcoCong = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        maDon = intent.getStringExtra("maDon") ?: ""

        tenMon.addAll(
            intent.getStringArrayListExtra("tenMon") ?: arrayListOf()
        )

        soLuong.addAll(
            intent.getIntegerArrayListExtra("soLuong") ?: arrayListOf()
        )

        donGia = intent.getLongArrayExtra("donGia") ?: longArrayOf()

        // Danh sách và chi tiết đã được tải từ Supabase ở màn hình trước.
        trangThai = intent.getStringExtra("trangThai") ?: DonHang.CHO_XAC_NHAN

        phuongThucGiao =
            intent.getStringExtra("phuongThucGiao") ?: "HOA_TOC"
        laChuyenGhep = intent.getBooleanExtra("laChuyenGhep", false)

        khongLayNhua =
            intent.getBooleanExtra("khongLayNhua", false)

        diemEcoCong =
            intent.getIntExtra("diemEcoCong", 0)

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
            taoText(intent.getStringExtra("tenQuan") ?: "Quán của bạn", 14, true, "#111827")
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

        val nhanTrangThai = trangThai

        val (mauNenTrangThai, mauChuTrangThai) = when (trangThai) {
            DonHang.CHO_XAC_NHAN ->
                "#FEF3C7" to "#92400E"

            DonHang.DANG_CHUAN_BI ->
                "#DBEAFE" to "#2563EB"

            DonHang.SAN_SANG ->
                "#D1FAE5" to "#047857"

            DonHang.HOAN_THANH ->
                "#DCFCE7" to "#15803D"

            DonHang.DA_HUY ->
                "#FEE2E2" to "#DC2626"

            else ->
                "#F2F4F7" to "#667085"
        }

        dongMaDon.addView(
            taoNhan(
                nhanTrangThai,
                mauNenTrangThai,
                mauChuTrangThai
            )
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
        noiDung.addView(taoTheGiaoHangXanh())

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

        tongTien = intent.getLongExtra("tongTien", tongTien)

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

        if (trangThai == DonHang.DA_HUY) {

            // ĐƠN HÀNG ĐÃ HỦY
            val dongHuy = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(8), dp(12), dp(8), dp(12))
                background = taoNen("#FEF2F2", "#FECACA", 8)
            }

            val dauHuy = TextView(this).apply {
                text = "●"
                textSize = 17f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor("#DC2626"))
            }

            dongHuy.addView(
                dauHuy,
                LinearLayout.LayoutParams(dp(26), dp(26))
            )

            dongHuy.addView(
                taoText(
                    "Đơn hàng đã bị hủy",
                    11,
                    true,
                    "#DC2626"
                ),
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            dongHuy.addView(
                taoText("Đã hủy", 9, false, "#DC2626")
            )

            theTienTrinh.addView(dongHuy)

            // LÝ DO HỦY
            val lyDoHuy = intent.getStringExtra("lyDoTuChoi").orEmpty()

            if (lyDoHuy.isNotBlank()) {
                theTienTrinh.addView(
                    taoText(
                        "Lý do: $lyDoHuy",
                        10,
                        false,
                        "#667085"
                    )
                )
            }

        } else {

            // DANH SÁCH CÁC BƯỚC
            val cacBuoc = listOf(
                "Đã đặt" to "12:18",
                "Quán xác nhận" to "12:19",
                "Đang chuẩn bị" to "Hiện tại",
                "Tài xế nhận đơn" to "Chưa có tài xế",
                "Đang giao" to "Chờ cập nhật",
                "Hoàn thành" to "Chờ cập nhật"
            )

            // XÁC ĐỊNH BƯỚC HIỆN TẠI
            val buocHienTai = when (trangThai) {
                DonHang.CHO_XAC_NHAN -> 0
                DonHang.DANG_CHUAN_BI -> 2
                DonHang.SAN_SANG -> 3
                DonHang.HOAN_THANH -> 5
                else -> -1
            }

            // HIỂN THỊ TIẾN TRÌNH
            cacBuoc.forEachIndexed { index, buoc ->

                val tenBuoc = buoc.first
                val dangHoanThanh = buocHienTai >= index
                val hienTai = buocHienTai == index

                val dong = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, dp(5), 0, dp(5))
                }

                // DẤU CHẤM TIẾN TRÌNH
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

                // TÊN BƯỚC
                dong.addView(
                    taoText(
                        tenBuoc,
                        10,
                        hienTai,
                        if (hienTai) xanh else "#344054"
                    ),
                    LinearLayout.LayoutParams(0, -2, 1f)
                )

                // THỜI GIAN / TRẠNG THÁI
                dong.addView(
                    taoText(
                        when {
                            hienTai ->
                                "Hiện tại"

                            dangHoanThanh ->
                                buoc.second

                            else ->
                                "Chờ cập nhật"
                        },
                        9,
                        false,
                        if (hienTai) xanh else xam
                    )
                )

                // HIGHLIGHT BƯỚC HIỆN TẠI
                if (hienTai) {
                    dong.background = taoNen(
                        "#ECFDF3",
                        "#ECFDF3",
                        8
                    )
                }

                theTienTrinh.addView(dong)
            }
        }

// THÊM TIẾN TRÌNH VÀO NỘI DUNG
        noiDung.addView(theTienTrinh)

// CUỘN NỘI DUNG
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
    private fun taoTheGiaoHangXanh(): LinearLayout {

        val the = taoThe()

        the.addView(
            taoText("Thông tin giao hàng", 13, true, "#101828")
        )

        // PHƯƠNG THỨC GIAO HÀNG
        val giaoTietKiem = phuongThucGiao == "TIET_KIEM_GHEP"

        val mauNen = if (giaoTietKiem) "#EFF6FF" else "#FFF7ED"
        val mauChu = if (giaoTietKiem) "#2563EB" else "#C2410C"

        val dongGiao = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(10))
            background = taoNen(mauNen, mauNen, 10)
        }

        dongGiao.addView(
            taoText("🚚", 19, false, mauChu)
        )

        val thongTinGiao = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }

        thongTinGiao.addView(
            taoText(
                if (giaoTietKiem) "Giao tiết kiệm"
                else "Giao hỏa tốc",
                11,
                true,
                mauChu
            )
        )

        thongTinGiao.addView(
            taoText(
                if (giaoTietKiem) "Ưu tiên giao tiết kiệm"
                else "Ưu tiên giao hàng nhanh",
                9,
                false,
                xam
            )
        )

        dongGiao.addView(
            thongTinGiao,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        the.addView(dongGiao)

        if (laChuyenGhep) {
            the.addView(
                taoText("Đơn ghép · Thuộc chuyến giao ghép", 10, true, "#6D28D9")
            )
        }

        // ĐƠN HÀNG XANH
        val dongXanh = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(10))
            background = taoNen(
                if (khongLayNhua) "#ECFDF3" else "#F9FAFB",
                if (khongLayNhua) "#BBF7D0" else "#EAECF0",
                10
            )
        }

        dongXanh.addView(
            taoText("🌿", 20, false, xanh)
        )

        val thongTinXanh = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }

        thongTinXanh.addView(
            taoText(
                if (khongLayNhua) {
                    "Đơn hàng xanh"
                } else {
                    "Đơn hàng thông thường"
                },
                11,
                true,
                if (khongLayNhua) xanh else xam
            )
        )

        thongTinXanh.addView(
            taoText(
                if (khongLayNhua) {
                    "Không lấy dụng cụ nhựa ăn uống"
                } else {
                    "Khách không chọn đơn hàng xanh"
                },
                9,
                false,
                xam
            )
        )

        dongXanh.addView(
            thongTinXanh,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        the.addView(dongXanh)

        // ĐIỂM ECO
        if (khongLayNhua && diemEcoCong > 0) {
            the.addView(
                taoText(
                    "🌱 Điểm Eco cộng cho khách: +$diemEcoCong điểm",
                    10,
                    true,
                    xanh
                )
            )
        }

        return the
    }
}

