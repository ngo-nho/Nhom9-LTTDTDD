package com.ute.foodgo.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.common.DangNhapActivity
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.common.TaiKhoanRepository
import kotlinx.coroutines.launch

class DashboardAdminActivity : AppCompatActivity() {

    private var tvBadgeThongBao: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_admin)

        tvBadgeThongBao = findViewById(R.id.tvBadgeThongBao)

        findViewById<View?>(R.id.btnThongBaoAdmin)?.setOnClickListener {
            startActivity(Intent(this, QuanLyTaiKhoanActivity::class.java))
        }

        findViewById<View?>(R.id.btnDangXuatAdmin)?.setOnClickListener {
            PhienDangNhap.dangXuat(this)

            val intent = Intent(this, DangNhapActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }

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

    override fun onResume() {
        super.onResume()
        capNhatBadgeThongBao()
    }

    private fun capNhatBadgeThongBao() {
        val badge = tvBadgeThongBao ?: return
        lifecycleScope.launch {
            try {
                val soChoDuyet = TaiKhoanRepository.getAll()
                    .count { it.trangThai.trim().uppercase() == "CHO_DUYET" }

                if (soChoDuyet > 0) {
                    badge.visibility = View.VISIBLE
                    badge.text = if (soChoDuyet > 99) "99+" else soChoDuyet.toString()
                } else {
                    badge.visibility = View.GONE
                }
            } catch (_: Exception) {
                badge.visibility = View.GONE
            }
        }
    }
}