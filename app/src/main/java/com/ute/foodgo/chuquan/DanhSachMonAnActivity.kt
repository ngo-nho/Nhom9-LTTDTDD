package com.ute.foodgo.chuquan

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityDanhSachMonAnBinding

class DanhSachMonAnActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDanhSachMonAnBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDanhSachMonAnBinding.inflate(layoutInflater)
        setContentView(binding.root)

        xuLyTimKiem()
        xuLyDieuHuong()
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
                locMonAn(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun locMonAn(tuKhoa: String) {
        val tuKhoaChuanHoa = tuKhoa.trim()

        val danhSachMon = listOf(
            binding.cardMon1 to binding.tvTenMon1,
            binding.cardMon2 to binding.tvTenMon2,
            binding.cardMon3 to binding.tvTenMon3,
            binding.cardMon4 to binding.tvTenMon4
        )

        var soMonHienThi = 0

        danhSachMon.forEach { (card, tenMon) ->
            val phuHop = tenMon.text.toString()
                .contains(tuKhoaChuanHoa, ignoreCase = true)

            card.visibility = if (phuHop) View.VISIBLE else View.GONE

            if (phuHop) {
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
