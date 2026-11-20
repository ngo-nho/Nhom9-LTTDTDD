package com.ute.foodgo.admin

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ute.foodgo.R

class TaiXeBanDoActivity : AppCompatActivity() {

    private lateinit var adapter: TaiXeBanDoAdapter
    private lateinit var filterTatCa: TextView
    private lateinit var filterOnline: TextView
    private lateinit var filterLayHang: TextView
    private lateinit var filterDangGiao: TextView
    private lateinit var filterOffline: TextView

    private val danhSachTaiXe = listOf(
        TaiXeBanDoModel("1", "LĐ", "Lê Văn D", "43A-123.45", "Online", "1.2 km"),
        TaiXeBanDoModel("2", "NA", "Nguyễn Văn A", "43B-678.90", "Online", "2.1 km"),
        TaiXeBanDoModel("3", "TB", "Trần Minh B", "43C-246.80", "Đang lấy hàng", "0.8 km"),
        TaiXeBanDoModel("4", "PC", "Phạm Quốc C", "43D-135.79", "Đang giao", "3.4 km"),
        TaiXeBanDoModel("5", "HE", "Hoàng Gia E", "43E-112.23", "Đang giao", "1.9 km"),
        TaiXeBanDoModel("6", "VF", "Vũ Đức F", "43F-998.87", "Offline", "—")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tai_xe_ban_do)

        filterTatCa = findViewById(R.id.filterTatCaTx)
        filterOnline = findViewById(R.id.filterOnlineTx)
        filterLayHang = findViewById(R.id.filterLayHangTx)
        filterDangGiao = findViewById(R.id.filterDangGiaoTx)
        filterOffline = findViewById(R.id.filterOfflineTx)

        val rvTaiXe = findViewById<RecyclerView>(R.id.rvTaiXeBanDo)
        rvTaiXe.layoutManager = LinearLayoutManager(this)
        adapter = TaiXeBanDoAdapter(danhSachTaiXe.toMutableList())
        rvTaiXe.adapter = adapter

        setupEvents()
    }

    private fun setupEvents() {
        findViewById<ImageButton>(R.id.btnBackTaiXeBanDo).setOnClickListener {
            finish()
        }

        filterTatCa.setOnClickListener { locTrangThai("Tất cả", filterTatCa) }
        filterOnline.setOnClickListener { locTrangThai("Online", filterOnline) }
        filterLayHang.setOnClickListener { locTrangThai("Đang lấy hàng", filterLayHang) }
        filterDangGiao.setOnClickListener { locTrangThai("Đang giao", filterDangGiao) }
        filterOffline.setOnClickListener { locTrangThai("Offline", filterOffline) }

        findViewById<TextView>(R.id.navAdminDashboard).setOnClickListener {
            startActivity(Intent(this, DashboardAdminActivity::class.java))
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        findViewById<TextView>(R.id.navAdminDieuPhoi).setOnClickListener {
            startActivity(Intent(this, DieuPhoiActivity::class.java))
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }
    }

    private fun locTrangThai(trangThai: String, nutDuocChon: TextView) {
        val tatCaNut = listOf(filterTatCa, filterOnline, filterLayHang, filterDangGiao, filterOffline)
        val mauXanh = ContextCompat.getColor(this, R.color.primary_green)

        for (nut in tatCaNut) {
            if (nut == nutDuocChon) {
                nut.setBackgroundColor(mauXanh)
                nut.setTextColor(Color.WHITE)
                nut.setTypeface(null, Typeface.BOLD)
            } else {
                nut.setBackgroundColor(Color.parseColor("#F3F4F6"))
                nut.setTextColor(Color.parseColor("#374151"))
                nut.setTypeface(null, Typeface.NORMAL)
            }
        }

        val ketQua = if (trangThai == "Tất cả") {
            danhSachTaiXe
        } else {
            danhSachTaiXe.filter { it.trangThai == trangThai }
        }
        adapter.capNhatDanhSach(ketQua)
    }
}