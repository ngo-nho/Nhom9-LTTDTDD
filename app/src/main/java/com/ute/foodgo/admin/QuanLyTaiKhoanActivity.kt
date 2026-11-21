package com.ute.foodgo.admin

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ute.foodgo.R

class QuanLyTaiKhoanActivity : AppCompatActivity() {

    private lateinit var adapter: TaiKhoanAdminAdapter
    private lateinit var tabTatCa: TextView
    private lateinit var tabKhachHang: TextView
    private lateinit var tabChuQuan: TextView
    private lateinit var tabTaiXe: TextView
    private lateinit var edtTimTaiKhoan: EditText

    private var vaiTroDangChon = "Tất cả"

    // Dữ liệu mẫu khớp theo danh sách trên Figma
    private val danhSachGoc = mutableListOf(
        TaiKhoanAdminActivity("1", "NĐ", "Nguyễn Đức", "0905111222", "Khách hàng", "Hoạt động"),
        TaiKhoanAdminActivity("2", "LQ", "Lê Quang", "0905222333", "Chủ quán", "Chờ duyệt"),
        TaiKhoanAdminActivity("3", "PT", "Phạm Tâm", "0905333444", "Tài xế", "Khóa"),
        TaiKhoanAdminActivity("4", "TH", "Trần Huy", "0905444555", "Khách hàng", "Hoạt động"),
        TaiKhoanAdminActivity("5", "LH", "Lê Huy", "0905555666", "Chủ quán", "Chờ duyệt"),
        TaiKhoanAdminActivity("6", "NT", "Nguyễn Tân", "0905666777", "Tài xế", "Hoạt động"),
        TaiKhoanAdminActivity("7", "LĐ", "Lê Đạt", "0905777888", "Khách hàng", "Hoạt động"),
        TaiKhoanAdminActivity("8", "VM", "Vũ Minh", "0905888999", "Tài xế", "Chờ duyệt"),
        TaiKhoanAdminActivity("9", "HN", "Hoàng Nam", "0905999000", "Khách hàng", "Hoạt động"),
        TaiKhoanAdminActivity("10", "ĐB", "Đinh Bảo", "0905123789", "Chủ quán", "Khóa")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quan_ly_tai_khoan)

        tabTatCa = findViewById(R.id.tabTatCa)
        tabKhachHang = findViewById(R.id.tabKhachHang)
        tabChuQuan = findViewById(R.id.tabChuQuan)
        tabTaiXe = findViewById(R.id.tabTaiXe)
        edtTimTaiKhoan = findViewById(R.id.edtTimTaiKhoan)

        val rvTaiKhoan = findViewById<RecyclerView>(R.id.rvTaiKhoan)
        rvTaiKhoan.layoutManager = LinearLayoutManager(this)
        adapter = TaiKhoanAdminAdapter(danhSachGoc.toMutableList())
        rvTaiKhoan.adapter = adapter

        setupEvents()
    }

    private fun setupEvents() {
        findViewById<ImageButton>(R.id.btnBackTaiKhoan).setOnClickListener {
            finish()
        }

        tabTatCa.setOnClickListener { chonTab("Tất cả", tabTatCa) }
        tabKhachHang.setOnClickListener { chonTab("Khách hàng", tabKhachHang) }
        tabChuQuan.setOnClickListener { chonTab("Chủ quán", tabChuQuan) }
        tabTaiXe.setOnClickListener { chonTab("Tài xế", tabTaiXe) }

        edtTimTaiKhoan.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                locDuLieu()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<TextView>(R.id.navAdminDashboard).setOnClickListener {
            startActivity(Intent(this, DashboardAdminActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        findViewById<TextView>(R.id.navAdminTaiXeBanDo).setOnClickListener {
            startActivity(Intent(this, TaiXeBanDoActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }

        findViewById<TextView>(R.id.navAdminDieuPhoi).setOnClickListener {
            startActivity(Intent(this, DieuPhoiActivity::class.java))
            overridePendingTransition(0, 0)
            finish()
        }
    }

    private fun chonTab(vaiTro: String, tabDuocChon: TextView) {
        vaiTroDangChon = vaiTro

        val tatCaTab = listOf(tabTatCa, tabKhachHang, tabChuQuan, tabTaiXe)
        val mauXanh = ContextCompat.getColor(this, R.color.primary_green)

        for (tab in tatCaTab) {
            if (tab == tabDuocChon) {
                tab.setBackgroundColor(mauXanh)
                tab.setTextColor(Color.WHITE)
                tab.setTypeface(null, Typeface.BOLD)
            } else {
                tab.setBackgroundColor(Color.parseColor("#F3F4F6"))
                tab.setTextColor(Color.parseColor("#374151"))
                tab.setTypeface(null, Typeface.NORMAL)
            }
        }

        locDuLieu()
    }

    private fun locDuLieu() {
        val tuKhoa = edtTimTaiKhoan.text.toString().trim().lowercase()
        val ketQua = danhSachGoc.filter { tk ->
            val khopVaiTro = (vaiTroDangChon == "Tất cả" || tk.vaiTro == vaiTroDangChon)
            val khopTuKhoa = tuKhoa.isEmpty() ||
                    tk.hoTen.lowercase().contains(tuKhoa) ||
                    tk.soDienThoai.contains(tuKhoa)
            khopVaiTro && khopTuKhoa
        }
        adapter.capNhatDanhSach(ketQua)
    }
}