
package com.ute.foodgo.chuquan

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.repository.QuanAnRepository
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.ute.foodgo.databinding.ActivityChinhSuaThongTinQuanBinding

class ChinhSuaThongTinQuanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChinhSuaThongTinQuanBinding

    private val preferences by lazy {
        getSharedPreferences("FoodGo_Quan", MODE_PRIVATE)
    }
    private var quanId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityChinhSuaThongTinQuanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        hienThiThongTin()
        xuLySuKien()

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    hienThiXacNhanThoat()
                }
            }
        )
    }

    private fun hienThiThongTin() {
        quanId = preferences.getString("quan_dang_chon", "") ?: ""
        val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this)
        if (taiKhoan == null || quanId.isBlank()) {
            thongBao("Không tìm thấy quán đang chọn")
            finish()
            return
        }
        lifecycleScope.launch {
            try {
                val quan = QuanAnRepository.getById(quanId)
                    ?: error("Quán ăn không tồn tại")
                check(quan.chuQuanId == taiKhoan.id) { "Bạn không có quyền chỉnh sửa quán này" }
                binding.edtTenQuan.setText(quan.tenQuan)
                binding.edtSoDienThoai.setText(quan.soDienThoai)
                binding.edtDiaChi.setText(quan.diaChi)
                binding.edtGioMo.setText(quan.gioMo)
                binding.edtGioDong.setText(quan.gioDong)
                binding.edtPhiGiaoHang.setText(quan.phiGiaoHang.toString())
            } catch (e: Exception) {
                thongBao("Không thể tải thông tin quán: ${e.message}")
                finish()
            }
        }
    }

    private fun xuLySuKien() {
        binding.btnQuayLai.setOnClickListener {
            hienThiXacNhanThoat()
        }

        binding.btnHuy.setOnClickListener {
            hienThiXacNhanThoat()
        }

        binding.btnLuuThayDoi.setOnClickListener {
            luuThongTin()
        }
    }

    private fun luuThongTin() {
        val tenQuan = binding.edtTenQuan.text.toString().trim()
        val soDienThoai = binding.edtSoDienThoai.text.toString().trim()
        val diaChi = binding.edtDiaChi.text.toString().trim()
        val gioMo = binding.edtGioMo.text.toString().trim()
        val gioDong = binding.edtGioDong.text.toString().trim()
        val phi = binding.edtPhiGiaoHang.text.toString().filter { it.isDigit() }.toIntOrNull()
        if (tenQuan.isBlank() || soDienThoai.isBlank() || diaChi.isBlank() || gioMo.isBlank() || gioDong.isBlank() || phi == null) {
            thongBao("Vui lòng nhập đầy đủ thông tin hợp lệ")
            return
        }
        if (!soDienThoai.matches(Regex("^[0-9+ .-]{9,15}$"))) {
            binding.edtSoDienThoai.error = "Số điện thoại không hợp lệ"
            return
        }
        if (!gioMo.matches(Regex("^([01]?[0-9]|2[0-3]):[0-5][0-9]$")) ||
            !gioDong.matches(Regex("^([01]?[0-9]|2[0-3]):[0-5][0-9]$"))) {
            thongBao("Giờ mở và giờ đóng phải theo định dạng HH:mm")
            return
        }
        if (phi < 0) {
            binding.edtPhiGiaoHang.error = "Phí giao hàng không hợp lệ"
            return
        }
        binding.btnLuuThayDoi.isEnabled = false
        lifecycleScope.launch {
            try {
                val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@ChinhSuaThongTinQuanActivity)
                    ?: error("Phiên đăng nhập đã hết hạn")
                val quan = QuanAnRepository.getById(quanId)
                    ?: error("Không tìm thấy quán")
                check(quan.chuQuanId == taiKhoan.id) { "Bạn không có quyền chỉnh sửa quán này" }
                QuanAnRepository.updateForChuQuan(quan.copy(
                    tenQuan = tenQuan,
                    soDienThoai = soDienThoai,
                    diaChi = diaChi,
                    gioMo = gioMo,
                    gioDong = gioDong,
                    phiGiaoHang = phi
                ), taiKhoan.id)
                thongBao("Cập nhật thông tin quán thành công")
                setResult(RESULT_OK)
                finish()
            } catch (e: Exception) {
                thongBao("Lưu thông tin thất bại: ${e.message}")
            } finally {
                binding.btnLuuThayDoi.isEnabled = true
            }
        }
    }

    private fun hienThiXacNhanThoat() {
        val dialog = BottomSheetDialog(this)

        val khung = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(20))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadii = floatArrayOf(
                    dp(24).toFloat(), dp(24).toFloat(),
                    dp(24).toFloat(), dp(24).toFloat(),
                    0f, 0f, 0f, 0f
                )
            }
        }

        val dongTieuDe = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val bieuTuong = TextView(this).apply {
            text = "⚠"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(245, 158, 11))
            background = nen("#FFFBEB", "#FFFBEB", 50)
        }

        dongTieuDe.addView(
            bieuTuong,
            LinearLayout.LayoutParams(dp(42), dp(42))
        )

        val tieuDe = TextView(this).apply {
            text = "Thoát mà không lưu?"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(16, 24, 40))
            setPadding(dp(12), 0, 0, 0)
        }

        dongTieuDe.addView(tieuDe)
        khung.addView(dongTieuDe)

        val moTa = TextView(this).apply {
            text = "Các thay đổi bạn vừa nhập sẽ bị mất."
            textSize = 14f
            setTextColor(Color.rgb(102, 112, 133))
            setPadding(0, dp(18), 0, dp(16))
        }

        khung.addView(moTa)

        val dongNut = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        dongNut.addView(
            taoNut(
                "Ở lại chỉnh sửa",
                "#FFFFFF",
                "#16A34A",
                "#16A34A"
            ) {
                dialog.dismiss()
            }
        )

        dongNut.addView(
            taoNut(
                "Thoát không lưu",
                "#EF4444",
                "#FFFFFF",
                "#EF4444"
            ) {
                dialog.dismiss()
                finish()
            }
        )

        khung.addView(dongNut)
        dialog.setContentView(khung)
        dialog.show()
    }

    private fun taoNut(
        noiDung: String,
        mauNen: String,
        mauChu: String,
        mauVien: String,
        hanhDong: () -> Unit
    ): MaterialButton {
        return MaterialButton(this).apply {
            text = noiDung
            isAllCaps = false
            textSize = 12f
            setTextColor(Color.parseColor(mauChu))
            backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    Color.parseColor(mauNen)
                )
            strokeWidth = dp(1)
            strokeColor =
                android.content.res.ColorStateList.valueOf(
                    Color.parseColor(mauVien)
                )
            cornerRadius = dp(28)
            insetTop = 0
            insetBottom = 0

            layoutParams = LinearLayout.LayoutParams(
                0,
                dp(48),
                1f
            ).apply {
                marginStart = dp(3)
                marginEnd = dp(3)
            }

            setOnClickListener { hanhDong() }
        }
    }

    private fun nen(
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

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun thongBao(noiDung: String) {
        Toast.makeText(this, noiDung, Toast.LENGTH_SHORT).show()
    }
}
