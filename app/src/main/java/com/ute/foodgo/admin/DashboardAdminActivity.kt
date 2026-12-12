package com.ute.foodgo.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.R

class DashboardAdminActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_admin)

        findViewById<Button>(R.id.btnMoQuanLyTaiKhoan).setOnClickListener {
            startActivity(Intent(this, QuanLyTaiKhoanActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.boxTaiXeOnline).setOnClickListener {
            startActivity(Intent(this, TaiXeBanDoActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.boxDonChoPhanCong).setOnClickListener {
            startActivity(Intent(this, DieuPhoiActivity::class.java))
        }

        findViewById<TextView>(R.id.tvXemTatCaDon).setOnClickListener {
            startActivity(Intent(this, DieuPhoiActivity::class.java))
        }

        findViewById<TextView>(R.id.navAdminTaiXeBanDo).setOnClickListener {
            startActivity(Intent(this, TaiXeBanDoActivity::class.java))
            overridePendingTransition(0, 0)
        }

        findViewById<TextView>(R.id.navAdminDieuPhoi).setOnClickListener {
            startActivity(Intent(this, DieuPhoiActivity::class.java))
            overridePendingTransition(0, 0)
        }
    }
}