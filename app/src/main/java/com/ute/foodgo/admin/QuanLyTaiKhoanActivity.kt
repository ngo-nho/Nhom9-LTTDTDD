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
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ute.foodgo.R
import com.ute.foodgo.common.TaiKhoan
import com.ute.foodgo.common.TaiKhoanRepository
import kotlinx.coroutines.launch

class QuanLyTaiKhoanActivity : AppCompatActivity() {

    private lateinit var adapter: TaiKhoanAdminAdapter
    private lateinit var tabTatCa: TextView
    private lateinit var tabKhachHang: TextView
    private lateinit var tabChuQuan: TextView
    private lateinit var tabTaiXe: TextView
    private lateinit var edtTimTaiKhoan: EditText

    private var vaiTroDangChon = "Tất cả"
    private val danhSachGoc = mutableListOf<TaiKhoanAdminActivity>()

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
        adapter = TaiKhoanAdminAdapter(mutableListOf())
        rvTaiKhoan.adapter = adapter

        setupEvents()
    }

    override fun onResume() {
        super.onResume()
        taiDanhSachTuSupabase()
    }

    private fun taiDanhSachTuSupabase() {
        lifecycleScope.launch {
            try {
                val dsDb: List<TaiKhoan> = TaiKhoanRepository.getAll()
                val dsChuyenDoi = dsDb
                    .filter { it.vaiTro.trim().uppercase() != "ADMIN" }
                    .mapIndexed { index, tk ->
                        val vietTat = tk.hoTen
                            .trim()
                            .split("\\s+".toRegex())
                            .filter { it.isNotEmpty() }
                            .take(2)
                            .joinToString("") { it.first().uppercase() }
                            .ifEmpty { "TK" }

                        TaiKhoanAdminActivity(
                            id = tk.id.ifBlank { (index + 1).toString() },
                            tenVietTat = vietTat,
                            hoTen = tk.hoTen,
                            soDienThoai = tk.soDienThoai,
                            vaiTro = chuanHoaVaiTroHienThi(tk.vaiTro),
                            trangThai = chuanHoaTrangThaiHienThi(tk.trangThai)
                        )
                    }

                danhSachGoc.clear()
                danhSachGoc.addAll(dsChuyenDoi)
                locDuLieu()
            } catch (e: Exception) {
                Toast.makeText(
                    this@QuanLyTaiKhoanActivity,
                    "Không tải được danh sách tài khoản: ${e.message ?: "Lỗi kết nối"}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    internal fun capNhatTrangThaiTrenDb(idTaiKhoan: String, trangThaiDbMoi: String, thongBaoThanhCong: String) {
        if (idTaiKhoan.isBlank()) return
        lifecycleScope.launch {
            try {
                TaiKhoanRepository.capNhatTrangThai(
                    id = idTaiKhoan,
                    trangThaiMoi = trangThaiDbMoi
                )
                Toast.makeText(
                    this@QuanLyTaiKhoanActivity,
                    thongBaoThanhCong,
                    Toast.LENGTH_SHORT
                ).show()
                taiDanhSachTuSupabase()
            } catch (e: Exception) {
                Toast.makeText(
                    this@QuanLyTaiKhoanActivity,
                    "Cập nhật thất bại: ${e.message ?: "Lỗi kết nối"}",
                    Toast.LENGTH_LONG
                ).show()
                taiDanhSachTuSupabase()
            }
        }
    }

    private fun chuanHoaVaiTroHienThi(vaiTroDb: String): String {
        return when (vaiTroDb.trim().uppercase()) {
            "CHU_QUAN", "OWNER", "SHOP_OWNER" -> "Chủ quán"
            "TAI_XE", "DRIVER" -> "Tài xế"
            "KHACH_HANG", "CUSTOMER" -> "Khách hàng"
            else -> vaiTroDb
        }
    }

    private fun chuanHoaTrangThaiHienThi(trangThaiDb: String): String {
        return when (trangThaiDb.trim().uppercase()) {
            "CHO_DUYET", "PENDING" -> "Chờ duyệt"
            "BI_KHOA", "KHOA", "LOCKED" -> "Khóa"
            "HOAT_DONG", "ACTIVE" -> "Hoạt động"
            else -> trangThaiDb
        }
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