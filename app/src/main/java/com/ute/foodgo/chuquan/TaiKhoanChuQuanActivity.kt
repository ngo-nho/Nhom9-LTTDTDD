package com.ute.foodgo.chuquan

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.ute.foodgo.R
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.common.TaiKhoanRepository
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.common.DangNhapActivity
import com.ute.foodgo.databinding.ActivityTaiKhoanChuQuanBinding

class TaiKhoanChuQuanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaiKhoanChuQuanBinding

    private val preferences by lazy {
        getSharedPreferences("FoodGo_Quan", MODE_PRIVATE)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTaiKhoanChuQuanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        hienThiThongTin()
        xuLySuKien()
    }

    private fun hienThiThongTin() {
        lifecycleScope.launch {
            try {
                val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@TaiKhoanChuQuanActivity)
                    ?: error("Phiên đăng nhập đã hết hạn")
                val quanId = preferences.getString("quan_dang_chon", null)
                val quan = if (quanId.isNullOrBlank()) null else QuanAnRepository.getById(quanId)
                if (quan != null) check(quan.chuQuanId == taiKhoan.id) { "Quán không thuộc tài khoản hiện tại" }
                binding.tvTenChuQuan.text = quan?.tenQuan ?: taiKhoan.hoTen
                binding.tvSoDienThoai.text = quan?.soDienThoai?.takeIf { it.isNotBlank() }
                    ?: taiKhoan.soDienThoai
                binding.tvDiaChi.text = quan?.diaChi?.takeIf { it.isNotBlank() }
                    ?: taiKhoan.diaChi
            } catch (e: Exception) {
                thongBao("Không thể tải thông tin tài khoản: ${e.message}")
            }
        }
    }

    private fun xuLySuKien() {
        binding.btnChinhSua.setOnClickListener {
            startActivity(
                Intent(this, ChinhSuaThongTinQuanActivity::class.java)
            )
        }

        binding.itemThongTin.setOnClickListener {
            startActivity(
                Intent(this, ChinhSuaThongTinQuanActivity::class.java)
            )
        }

        binding.itemDoiMatKhau.setOnClickListener {
            hienThiDoiMatKhau()
        }

        binding.itemCaiDat.setOnClickListener {
            hienThiCaiDat()
        }

        binding.itemHoTro.setOnClickListener {
            hienThiThongBao(
                "Hỗ trợ khách hàng",
                "Liên hệ bộ phận hỗ trợ FoodGo để được giải đáp."
            )
        }

        binding.itemDieuKhoan.setOnClickListener {
            hienThiThongBao(
                "Điều khoản sử dụng",
                "Vui lòng sử dụng ứng dụng đúng mục đích và tuân thủ các quy định của FoodGo."
            )
        }

        binding.btnDangXuat.setOnClickListener {
            hienThiXacNhanDangXuat()
        }

        binding.navTongQuan.setOnClickListener {
            moManHinh(TrangChuChuQuanActivity::class.java)
        }

        binding.navDonHang.setOnClickListener {
            moManHinh(QuanLyDonHangActivity::class.java)
        }

        binding.navMonAn.setOnClickListener {
            moManHinh(DanhSachMonAnActivity::class.java)
        }

        binding.navTaiKhoan.setOnClickListener {
            // Đang ở màn hình tài khoản
        }
    }

    private fun hienThiDoiMatKhau() {
        val khung = layoutInflater.inflate(
            R.layout.dialog_doi_mat_khau,
            null
        )

        val edtMatKhauCu =
            khung.findViewById<EditText>(R.id.edtMatKhauCu)

        val edtMatKhauMoi =
            khung.findViewById<EditText>(R.id.edtMatKhauMoi)

        val edtXacNhan =
            khung.findViewById<EditText>(R.id.edtXacNhanMatKhau)

        AlertDialog.Builder(this)
            .setTitle("Đổi mật khẩu")
            .setView(khung)
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Xác nhận", null)
            .create()
            .also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener {
                            val matKhauCu =
                                edtMatKhauCu.text.toString()

                            val matKhauMoi =
                                edtMatKhauMoi.text.toString()

                            val xacNhan =
                                edtXacNhan.text.toString()

                            when {
                                matKhauCu.isEmpty() || matKhauMoi.isEmpty() || xacNhan.isEmpty() -> {
                                    thongBao("Vui lòng nhập đầy đủ thông tin")
                                }
                                matKhauMoi.length < 6 -> {
                                    edtMatKhauMoi.error = "Mật khẩu phải có ít nhất 6 ký tự"
                                }
                                matKhauMoi != xacNhan -> {
                                    edtXacNhan.error = "Mật khẩu xác nhận không khớp"
                                }
                                else -> {
                                    val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@TaiKhoanChuQuanActivity)
                                    if (taiKhoan == null) {
                                        thongBao("Phiên đăng nhập đã hết hạn")
                                        dialog.dismiss()
                                    } else {
                                        lifecycleScope.launch {
                                            try {
                                                TaiKhoanRepository.capNhatMatKhau(taiKhoan.id, matKhauCu, matKhauMoi)
                                                thongBao("Đổi mật khẩu thành công")
                                                dialog.dismiss()
                                            } catch (e: Exception) {
                                                edtMatKhauCu.error = e.message ?: "Không thể đổi mật khẩu"
                                            }
                                        }
                                    }
                                }
                            }
                        }
                }

                dialog.show()
            }
    }

    private fun hienThiCaiDat() {
        val luaChon = arrayOf(
            "Thông báo",
            "Âm thanh",
            "Rung"
        )

        val trangThai = booleanArrayOf(
            true,
            true,
            true
        )

        AlertDialog.Builder(this)
            .setTitle("Cài đặt ứng dụng")
            .setMultiChoiceItems(
                luaChon,
                trangThai
            ) { _, viTri, duocChon ->
                trangThai[viTri] = duocChon
            }
            .setPositiveButton("Lưu") { _, _ ->
                getSharedPreferences(
                    "FoodGo_CaiDat",
                    MODE_PRIVATE
                ).edit()
                    .putBoolean("thongBao", trangThai[0])
                    .putBoolean("amThanh", trangThai[1])
                    .putBoolean("rung", trangThai[2])
                    .apply()

                thongBao("Đã lưu cài đặt")
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun hienThiThongBao(tieuDe: String, noiDung: String) {
        AlertDialog.Builder(this)
            .setTitle(tieuDe)
            .setMessage(noiDung)
            .setPositiveButton("Đóng", null)
            .show()
    }

    private fun hienThiXacNhanDangXuat() {
        AlertDialog.Builder(this)
            .setTitle("Đăng xuất")
            .setMessage("Bạn có chắc chắn muốn đăng xuất khỏi FoodGo?")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Đăng xuất") { _, _ ->
                PhienDangNhap.dangXuat(this)
                val intent = Intent(
                    this,
                    DangNhapActivity::class.java
                )

                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
                finish()
            }
            .show()
    }

    private fun moManHinh(activity: Class<*>) {
        startActivity(Intent(this, activity))
        finish()
    }

    override fun onResume() {
        super.onResume()

        if (::binding.isInitialized) {
            hienThiThongTin()
        }
    }

    private fun thongBao(noiDung: String) {
        Toast.makeText(this, noiDung, Toast.LENGTH_SHORT).show()
    }
}
