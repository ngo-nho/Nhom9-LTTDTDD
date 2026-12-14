package com.ute.foodgo.customer

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.repository.DonHangRepository as DonHangSupabaseRepository
import com.ute.foodgo.data.repository.ThongBaoRepository
import com.ute.foodgo.databinding.ActivityThongBaoBinding
import kotlinx.coroutines.launch

class ThongBaoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityThongBaoBinding
    private var containerThongBao: LinearLayout? = null
    private val henGio = Handler(Looper.getMainLooper())
    private var dangHienThi = false
    private val nhipPolling = object : Runnable {
        override fun run() {
            if (dangHienThi) {
                taiThongBaoKhachHang()
                henGio.postDelayed(this, 5_000L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityThongBaoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        containerThongBao = binding.cardThongBaoDon.parent as? LinearLayout
        binding.cardThongBaoDon.visibility = View.GONE
        binding.cardThongBaoUuDai.visibility = View.GONE
        binding.cardThongBaoDaHuy.visibility = View.GONE

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.navTrangChu.setOnClickListener {
            startActivity(Intent(this, TrangChuActivity::class.java))
        }

        binding.navDonHang.setOnClickListener {
            startActivity(Intent(this, LichSuDonHangActivity::class.java))
        }

        binding.navCaNhan.setOnClickListener {
            startActivity(Intent(this, CaNhanActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        dangHienThi = true
        taiThongBaoKhachHang()
        henGio.removeCallbacks(nhipPolling)
        henGio.postDelayed(nhipPolling, 5_000L)
    }

    override fun onStop() {
        dangHienThi = false
        henGio.removeCallbacks(nhipPolling)
        super.onStop()
    }

    private fun taiThongBaoKhachHang() {
        lifecycleScope.launch {
            try {
                val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this@ThongBaoActivity)
                val dsThongBao = if (taiKhoan != null && taiKhoan.id.isNotBlank()) {
                    ThongBaoRepository.getByTaiKhoanId(taiKhoan.id).sortedByDescending { it.taoLuc }
                } else {
                    emptyList()
                }

                val dsDon = if (taiKhoan != null && taiKhoan.id.isNotBlank()) {
                    DonHangSupabaseRepository.getByKhachHangId(taiKhoan.id)
                } else {
                    DonHangSupabaseRepository.getAll().filter {
                        it.tenKhach.contains("Nhớ", ignoreCase = true)
                    }
                }.sortedByDescending { it.taoLuc ?: it.id }

                hienThiDanhSachThongBao(
                    danhSach = dsThongBao.map { tb ->
                        ThongBaoHienThi(
                            tieuDe = tb.tieuDe.ifBlank { tb.loai },
                            noiDung = tb.noiDung,
                            daDoc = tb.daDoc,
                            laDonHuy = tb.loai.contains("HUY", ignoreCase = true) ||
                                    tb.noiDung.contains("hủy", ignoreCase = true),
                            maDon = tb.maDich,
                            lyDoHuy = tb.noiDung
                        )
                    }.ifEmpty {
                        dsDon.take(10).map { don ->
                            val isHuy = don.trangThai == "DA_HUY"
                            val trangThaiMoTa = when (don.trangThai) {
                                "CHO_XAC_NHAN" -> "Đơn #${don.id} đang chờ quán xác nhận."
                                "DANG_CHUAN_BI" -> "Quán đang chuẩn bị món cho đơn #${don.id}."
                                "CHO_TAI_XE" -> "Quán đã làm xong đơn #${don.id}, đang tìm tài xế."
                                "DA_NHAN_CHUYEN", "DANG_LAY_HANG" -> "Tài xế đã nhận đơn #${don.id} và đang lấy món."
                                "DANG_GIAO" -> "Tài xế đang giao đơn #${don.id} tới bạn."
                                "HOAN_THANH" -> "Đơn #${don.id} đã giao thành công."
                                "DA_HUY" -> "Đơn #${don.id} đã hủy. Lý do: ${don.lyDoHuy.ifBlank { "Đã hủy đơn" }}"
                                else -> "Cập nhật trạng thái đơn #${don.id}: ${don.trangThai}"
                            }
                            ThongBaoHienThi(
                                tieuDe = if (isHuy) "Đơn hàng đã hủy" else "Cập nhật đơn hàng #${don.id}",
                                noiDung = trangThaiMoTa,
                                daDoc = true,
                                laDonHuy = isHuy,
                                maDon = don.id,
                                lyDoHuy = don.lyDoHuy
                            )
                        }
                    }
                )
                if (taiKhoan != null && dsThongBao.any { !it.daDoc }) {
                    runCatching { ThongBaoRepository.danhDauTatCaDaDoc(taiKhoan.id) }
                }
            } catch (_: Exception) {
                hienThiDanhSachThongBao(emptyList())
            }
        }
    }

    private data class ThongBaoHienThi(
        val tieuDe: String,
        val noiDung: String,
        val daDoc: Boolean,
        val laDonHuy: Boolean = false,
        val maDon: String = "",
        val lyDoHuy: String = ""
    )

    private fun hienThiDanhSachThongBao(danhSach: List<ThongBaoHienThi>) {
        val container = containerThongBao ?: return
        val viTriAnchor = container.indexOfChild(binding.cardThongBaoDon)
        if (viTriAnchor >= 0) {
            val viTriCuoi = container.indexOfChild(binding.cardThongBaoDaHuy)
            val xoaTu = if (viTriCuoi >= viTriAnchor) viTriCuoi + 1 else viTriAnchor + 1
            if (xoaTu < container.childCount) {
                container.removeViews(xoaTu, container.childCount - xoaTu)
            }
        }

        if (danhSach.isEmpty()) {
            val tvTrong = TextView(this).apply {
                text = "Chưa có thông báo mới."
                textSize = 13f
                setTextColor(ContextCompat.getColor(this@ThongBaoActivity, R.color.text_secondary))
                gravity = Gravity.CENTER
                setPadding(0, dp(24), 0, dp(24))
            }
            container.addView(tvTrong)
            return
        }

        danhSach.forEach { item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = ContextCompat.getDrawable(
                    this@ThongBaoActivity,
                    if (item.laDonHuy) R.drawable.bg_card_16dp else R.drawable.bg_card_green_tint
                )
                setPadding(dp(14), dp(12), dp(14), dp(12))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(10)
                }
            }

            card.addView(TextView(this).apply {
                text = item.tieuDe
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(
                    if (item.laDonHuy) Color.parseColor("#EF4444")
                    else ContextCompat.getColor(this@ThongBaoActivity, R.color.primary_green)
                )
            })

            card.addView(TextView(this).apply {
                text = item.noiDung
                textSize = 13f
                setTextColor(ContextCompat.getColor(this@ThongBaoActivity, R.color.text_primary))
                setPadding(0, dp(4), 0, 0)
            })

            card.setOnClickListener {
                if (item.laDonHuy) {
                    startActivity(Intent(this, ThongBaoDaHuyActivity::class.java).apply {
                        putExtra("MA_DON", item.maDon)
                        putExtra("LY_DO_HUY", item.lyDoHuy)
                    })
                } else {
                    startActivity(Intent(this, TheoDoiDonHangActivity::class.java).apply {
                        putExtra("MA_DON", item.maDon)
                    })
                }
            }

            container.addView(card)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}