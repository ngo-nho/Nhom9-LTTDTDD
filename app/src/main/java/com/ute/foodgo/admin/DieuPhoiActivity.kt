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

class DieuPhoiActivity : AppCompatActivity() {

    private lateinit var adapter: DieuPhoiDonAdapter
    private lateinit var tabTatCa: TextView
    private lateinit var tabChoDieuPhoi: TextView
    private lateinit var tabDangGiao: TextView
    private lateinit var tabHoanTat: TextView

    private val danhSachDon = mutableListOf(
        DieuPhoiDonModel("#FG-1024", "Bún chả Hà Nội", "48 Cao Thắng, Hải Châu", "85.000đ", "Chờ điều phối", "Chưa gán"),
        DieuPhoiDonModel("#FG-1025", "Cơm gà xối mỡ", "112 Nguyễn Văn Linh", "64.000đ", "Chờ điều phối", "Chưa gán"),
        DieuPhoiDonModel("#FG-1023", "Trà sữa GongCha", "25 Lê Duẩn, Hải Châu", "92.000đ", "Đang giao", "Lê Văn D (1.2 km)"),
        DieuPhoiDonModel("#FG-1022", "Mì Quảng Bà Mua", "19 Trần Bình Trọng", "55.000đ", "Đang giao", "Phạm Quốc C (3.4 km)"),
        DieuPhoiDonModel("#FG-1021", "Bánh mì Đồng Tiến", "88 Điện Biên Phủ", "42.000đ", "Hoàn tất", "Nguyễn Văn A (2.1 km)")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dieu_phoi)

        tabTatCa = findViewById(R.id.tabDonTatCa)
        tabChoDieuPhoi = findViewById(R.id.tabDonChoDieuPhoi)
        tabDangGiao = findViewById(R.id.tabDonDangGiao)
        tabHoanTat = findViewById(R.id.tabDonHoanTat)

        val rvDon = findViewById<RecyclerView>(R.id.rvDieuPhoiDon)
        rvDon.layoutManager = LinearLayoutManager(this)
        adapter = DieuPhoiDonAdapter(danhSachDon.toMutableList())
        rvDon.adapter = adapter

        setupEvents()
    }

    private fun setupEvents() {
        findViewById<ImageButton>(R.id.btnBackDieuPhoi).setOnClickListener {
            finish()
        }

        tabTatCa.setOnClickListener { locDon("Tất cả", tabTatCa) }
        tabChoDieuPhoi.setOnClickListener { locDon("Chờ điều phối", tabChoDieuPhoi) }
        tabDangGiao.setOnClickListener { locDon("Đang giao", tabDangGiao) }
        tabHoanTat.setOnClickListener { locDon("Hoàn tất", tabHoanTat) }

        findViewById<TextView>(R.id.navAdminDashboard).setOnClickListener {
            startActivity(Intent(this, DashboardAdminActivity::class.java))
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }

        findViewById<TextView>(R.id.navAdminTaiXeBanDo).setOnClickListener {
            startActivity(Intent(this, TaiXeBanDoActivity::class.java))
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
            finish()
        }
    }

    private fun locDon(trangThai: String, tabDuocChon: TextView) {
        val tatCaTab = listOf(tabTatCa, tabChoDieuPhoi, tabDangGiao, tabHoanTat)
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

        val ketQua = if (trangThai == "Tất cả") {
            danhSachDon
        } else {
            danhSachDon.filter { it.trangThaiDon == trangThai }
        }
        adapter.capNhatDanhSach(ketQua)
    }
}