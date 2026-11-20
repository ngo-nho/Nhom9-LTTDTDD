
package com.ute.foodgo.chuquan

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.R
import com.ute.foodgo.databinding.ActivityDanhSachMonAnBinding

class DanhSachMonAnActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDanhSachMonAnBinding

    private var danhMucDangChon = "Tất cả"

    private data class MonAnHienThi(
        val card: View,
        val tenMon: TextView,
        val danhMuc: String
    )

    private lateinit var danhSachMon: List<MonAnHienThi>

    private lateinit var danhSachDanhMuc: List<Pair<TextView, String>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDanhSachMonAnBinding.inflate(layoutInflater)
        setContentView(binding.root)

        khoiTaoDanhSachMon()
        khoiTaoDanhMuc()
        xuLyTimKiem()
        xuLyLocDanhMuc()
        xuLyDieuHuong()

        capNhatDanhSachMon()
    }

    private fun khoiTaoDanhSachMon() {
        danhSachMon = listOf(
            MonAnHienThi(
                binding.cardMon1,
                binding.tvTenMon1,
                "Cơm"
            ),
            MonAnHienThi(
                binding.cardMon2,
                binding.tvTenMon2,
                "Phở"
            ),
            MonAnHienThi(
                binding.cardMon3,
                binding.tvTenMon3,
                "Bún"
            ),
            MonAnHienThi(
                binding.cardMon4,
                binding.tvTenMon4,
                "Đồ uống"
            )
        )
    }

    private fun khoiTaoDanhMuc() {
        danhSachDanhMuc = listOf(
            binding.btnTatCa to "Tất cả",
            binding.btnCom to "Cơm",
            binding.btnBun to "Bún",
            binding.btnPho to "Phở",
            binding.btnPizza to "Pizza",
            binding.btnDoUong to "Đồ uống"
        )
    }

    private fun xuLyTimKiem() {
        binding.edtTimMon.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                capNhatDanhSachMon()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun xuLyLocDanhMuc() {
        danhSachDanhMuc.forEach { (nut, danhMuc) ->
            nut.setOnClickListener {
                danhMucDangChon = danhMuc
                capNhatTrangThaiDanhMuc()
                capNhatDanhSachMon()
            }
        }
    }

    private fun capNhatTrangThaiDanhMuc() {
        danhSachDanhMuc.forEach { (nut, danhMuc) ->
            val dangChon = danhMuc == danhMucDangChon

            nut.setBackgroundResource(
                if (dangChon) {
                    R.drawable.bg_nut_dang_ky
                } else {
                    R.drawable.bg_vai_tro_chon
                }
            )

            nut.setTextColor(
                getColor(
                    if (dangChon) {
                        android.R.color.white
                    } else {
                        R.color.green_foodgo
                    }
                )
            )

            nut.setTypeface(
                null,
                if (dangChon) {
                    android.graphics.Typeface.BOLD
                } else {
                    android.graphics.Typeface.NORMAL
                }
            )
        }
    }

    private fun capNhatDanhSachMon() {
        val tuKhoa = binding.edtTimMon.text
            .toString()
            .trim()

        var soMonHienThi = 0

        danhSachMon.forEach { mon ->
            val dungTuKhoa = mon.tenMon.text
                .toString()
                .contains(tuKhoa, ignoreCase = true)

            val dungDanhMuc =
                danhMucDangChon == "Tất cả" ||
                        mon.danhMuc == danhMucDangChon

            val hienThi = dungTuKhoa && dungDanhMuc

            mon.card.visibility =
                if (hienThi) View.VISIBLE else View.GONE

            if (hienThi) {
                soMonHienThi++
            }
        }

        binding.tvKhongTimThay.visibility =
            if (soMonHienThi == 0) View.VISIBLE else View.GONE
    }

    private fun xuLyDieuHuong() {
        binding.navTongQuan.setOnClickListener {
            startActivity(
                Intent(this, TrangChuChuQuanActivity::class.java)
            )
            finish()
        }

        binding.navDonHang.setOnClickListener {
            startActivity(
                Intent(this, QuanLyDonHangActivity::class.java)
            )
            finish()
        }

        binding.navMonAn.setOnClickListener {
            // Đang ở màn hình Món ăn
        }

        binding.navTaiKhoan.setOnClickListener {
            // Chức năng tài khoản sẽ triển khai sau
        }
    }
}
