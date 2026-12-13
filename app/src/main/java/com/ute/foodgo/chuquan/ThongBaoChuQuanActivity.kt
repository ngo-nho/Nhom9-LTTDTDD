package com.ute.foodgo.chuquan

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.model.ThongBao
import com.ute.foodgo.data.repository.ThongBaoRepository
import kotlinx.coroutines.launch

class ThongBaoChuQuanActivity : AppCompatActivity() {

    private lateinit var content: LinearLayout
    private lateinit var countText: TextView

    private var notifications: List<ThongBao> = emptyList()

    private val green = Color.rgb(22, 163, 74)
    private val muted = Color.rgb(102, 112, 133)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        renderShell()
        loadNotifications()
    }

    private fun renderShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(248, 250, 252))
        }

        // HEADER
        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setBackgroundColor(Color.WHITE)
        }

        header.addView(
            text("‹", 30, green, true).apply {
                gravity = Gravity.CENTER
                setOnClickListener { finish() }
            },
            LinearLayout.LayoutParams(dp(44), dp(44))
        )

        header.addView(
            text("Thông báo", 20, Color.rgb(16, 24, 40), true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        countText = text("", 12, muted, false)
        header.addView(countText)

        root.addView(header)

        // ACTIONS
        val actions = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(10), dp(16), dp(10))
        }

        actions.addView(
            actionButton("Đánh dấu tất cả đã đọc") {
                markAllRead()
            },
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )

        actions.addView(
            View(this),
            LinearLayout.LayoutParams(dp(8), 1)
        )

        actions.addView(
            actionButton("Xóa tất cả") {
                confirmDeleteAll()
            },
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )

        root.addView(actions)

        // NOTIFICATION LIST
        val scroll = ScrollView(this)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(4), dp(16), dp(20))
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        // BOTTOM NAVIGATION
        val nav = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(6))
            setBackgroundColor(Color.WHITE)
        }

        val labels = listOf(
            "Tổng quan",
            "Đơn hàng",
            "Món ăn",
            "Tài khoản"
        )

        labels.forEachIndexed { index, label ->

            val item = text(
                label,
                11,
                if (index == 0) green else muted,
                index == 0
            ).apply {

                gravity = Gravity.CENTER

                setPadding(
                    dp(4),
                    dp(12),
                    dp(4),
                    dp(12)
                )

                setOnClickListener {
                    when (index) {
                        0 -> open(TrangChuChuQuanActivity::class.java)
                        1 -> open(QuanLyDonHangActivity::class.java)
                        2 -> open(DanhSachMonAnActivity::class.java)
                        3 -> open(TaiKhoanChuQuanActivity::class.java)
                    }
                }
            }

            nav.addView(
                item,
                LinearLayout.LayoutParams(0, -2, 1f)
            )
        }

        root.addView(nav)

        setContentView(root)
    }

    // TẢI THÔNG BÁO TỪ SUPABASE
    private fun loadNotifications() {
        lifecycleScope.launch {
            try {
                val account = PhienDangNhap
                    .layTaiKhoanHienTai(this@ThongBaoChuQuanActivity)
                    ?: error("Phiên đăng nhập đã hết hạn")

                check(account.vaiTro == "CHU_QUAN") {
                    "Tài khoản không có quyền Chủ quán"
                }

                notifications = ThongBaoRepository
                    .getByTaiKhoanId(account.id)
                    .sortedByDescending { it.taoLuc.orEmpty() }

                renderNotifications()

            } catch (e: Exception) {
                showMessage(
                    "Không thể tải thông báo: ${e.message ?: "Lỗi kết nối"}"
                )
            }
        }
    }

    // HIỂN THỊ DANH SÁCH THÔNG BÁO
    private fun renderNotifications() {
        content.removeAllViews()

        val unread = notifications.count { !it.daDoc }

        countText.text = "$unread chưa đọc"

        if (notifications.isEmpty()) {
            content.addView(
                text(
                    "Bạn chưa có thông báo nào.",
                    14,
                    muted,
                    false
                ).apply {
                    gravity = Gravity.CENTER
                    setPadding(0, dp(60), 0, dp(60))
                }
            )
            return
        }

        notifications.forEach { item ->

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL

                setPadding(
                    dp(14),
                    dp(12),
                    dp(14),
                    dp(12)
                )

                background = rounded(
                    if (item.daDoc) {
                        Color.WHITE
                    } else {
                        Color.rgb(236, 253, 243)
                    },
                    Color.rgb(226, 232, 240)
                )

                isClickable = true
                isFocusable = true

                setOnClickListener {
                    markOneRead(item)
                }
            }

            val title = item.tieuDe.ifBlank {
                titleFor(item.loai)
            }

            card.addView(
                text(
                    title,
                    14,
                    Color.rgb(16, 24, 40),
                    true
                )
            )

            card.addView(
                text(
                    item.noiDung,
                    13,
                    Color.rgb(52, 64, 84),
                    false
                ).apply {
                    setPadding(0, dp(6), 0, dp(8))
                }
            )

            val footer = LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL
            }

            footer.addView(
                text(
                    item.taoLuc.orEmpty()
                        .replace("T", " ")
                        .take(16),
                    11,
                    muted,
                    false
                ),
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            footer.addView(
                text(
                    if (item.daDoc) {
                        "Đã đọc"
                    } else {
                        "Chưa đọc · Nhấn để đánh dấu"
                    },
                    11,
                    if (item.daDoc) muted else green,
                    true
                )
            )

            card.addView(footer)

            content.addView(
                card,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(10)
                }
            )
        }
    }

    // ĐÁNH DẤU MỘT THÔNG BÁO ĐÃ ĐỌC
    private fun markOneRead(item: ThongBao) {
        if (item.daDoc) return

        lifecycleScope.launch {
            try {
                ThongBaoRepository.danhDauDaDoc(item.id)

                notifications = notifications.map {
                    if (it.id == item.id) {
                        it.copy(daDoc = true)
                    } else {
                        it
                    }
                }

                renderNotifications()

            } catch (e: Exception) {
                showMessage(
                    "Không thể cập nhật: ${e.message}"
                )
            }
        }
    }

    // ĐÁNH DẤU TẤT CẢ ĐÃ ĐỌC
    private fun markAllRead() {
        lifecycleScope.launch {
            try {
                val account = PhienDangNhap
                    .layTaiKhoanHienTai(this@ThongBaoChuQuanActivity)
                    ?: error("Phiên đăng nhập đã hết hạn")

                ThongBaoRepository.danhDauTatCaDaDoc(account.id)

                notifications = notifications.map {
                    it.copy(daDoc = true)
                }

                renderNotifications()

                showMessage("Đã đánh dấu tất cả thông báo đã đọc")

            } catch (e: Exception) {
                showMessage(
                    "Không thể cập nhật: ${e.message}"
                )
            }
        }
    }

    // XÁC NHẬN XÓA TẤT CẢ
    private fun confirmDeleteAll() {
        if (notifications.isEmpty()) {
            showMessage("Không có thông báo để xóa")
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Xóa tất cả thông báo?")
            .setMessage("Thao tác này không thể hoàn tác.")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Xóa") { _, _ ->
                deleteAll()
            }
            .show()
    }

    // XÓA TẤT CẢ THÔNG BÁO CỦA TÀI KHOẢN
    private fun deleteAll() {
        lifecycleScope.launch {
            try {
                val account = PhienDangNhap
                    .layTaiKhoanHienTai(this@ThongBaoChuQuanActivity)
                    ?: error("Phiên đăng nhập đã hết hạn")

                ThongBaoRepository.deleteByTaiKhoanId(account.id)

                notifications = emptyList()

                renderNotifications()

                showMessage("Đã xóa thông báo")

            } catch (e: Exception) {
                showMessage(
                    "Không thể xóa: ${e.message}"
                )
            }
        }
    }

    // TIÊU ĐỀ THEO LOẠI THÔNG BÁO
    private fun titleFor(type: String): String {
        return when (type) {
            "DE_NGHI" -> "Đơn hàng mới"
            "DANG_GIAO" -> "Cập nhật giao hàng"
            "HOAN_THANH" -> "Đơn hàng hoàn thành"
            "HUY" -> "Đơn hàng đã hủy"
            "UU_DAI" -> "Ưu đãi FoodGo"
            "HE_THONG" -> "Thông báo hệ thống"
            else -> "Thông báo hệ thống"
        }
    }

    // TẠO BUTTON
    private fun actionButton(
        label: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 12f
            setOnClickListener {
                action()
            }
        }
    }

    // TẠO TEXTVIEW
    private fun text(
        value: String,
        size: Int,
        color: Int,
        bold: Boolean
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)

            if (bold) {
                setTypeface(typeface, Typeface.BOLD)
            }
        }
    }

    // TẠO BACKGROUND BO GÓC
    private fun rounded(
        fill: Int,
        stroke: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fill)
            setStroke(dp(1), stroke)
            cornerRadius = dp(14).toFloat()
        }
    }

    // MỞ MÀN HÌNH KHÁC
    private fun open(clazz: Class<*>) {
        startActivity(Intent(this, clazz))
        finish()
    }

    // HIỂN THỊ THÔNG BÁO
    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    // ĐỔI DP
    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}