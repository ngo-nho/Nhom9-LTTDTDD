package com.ute.foodgo.customer

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.ute.foodgo.R
import com.ute.foodgo.common.DonGhepHelper
import com.ute.foodgo.data.model.GioHang
import com.ute.foodgo.data.model.QuanAn
import com.ute.foodgo.data.repository.GioHangRepository
import com.ute.foodgo.data.repository.QuanAnRepository

data class TomTatGioHang(
    val danhSach: List<GioHang>,
    val tongSoMon: Int,
    val soQuan: Int,
    val tongTienMon: Long,
) {
    val laGhepDaQuan: Boolean get() = soQuan >= 2
    val coMon: Boolean get() = tongSoMon > 0

    fun nhanThanhGioHang(): String {
        if (!coMon) return "Xem giỏ hàng"
        val tienStr = DonGhepHelper.dinhDangTien(tongTienMon)
        return if (laGhepDaQuan) {
            "Giỏ hàng tổng hợp • $tongSoMon món ($soQuan quán) • $tienStr"
        } else {
            "Giỏ hàng • $tongSoMon món • $tienStr"
        }
    }
}

object GioHangGhepHelper {

    fun taoNenCamFoodGoMore(density: Float): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = 24f * density
        setColor(Color.parseColor("#C2410C"))
    }

    fun chonAnhTheoTenQuan(tenQuan: String): Int {
        return when {
            tenQuan.contains("Trà", ignoreCase = true) ||
                tenQuan.contains("Coffee", ignoreCase = true) ||
                tenQuan.contains("Milk", ignoreCase = true) ||
                tenQuan.contains("Ăn vặt", ignoreCase = true) -> R.drawable.img_quan_tra_sua
            else -> R.drawable.img_quan_com_pho
        }
    }

    fun chonAnhTheoTenMon(tenMon: String): Int {
        return when {
            tenMon.contains("Phở", ignoreCase = true) || tenMon.contains("Bún", ignoreCase = true) -> R.drawable.img_pho_bo
            tenMon.contains("Trà", ignoreCase = true) ||
                tenMon.contains("Bánh tráng", ignoreCase = true) ||
                tenMon.contains("Nước", ignoreCase = true) -> R.drawable.img_tra_sua
            else -> R.drawable.img_com_tam
        }
    }

    suspend fun taiTomTatGioHang(khachHangId: String?): TomTatGioHang {
        val id = khachHangId?.trim().orEmpty()
        if (id.isBlank()) return TomTatGioHang(emptyList(), 0, 0, 0L)
        val ds = GioHangRepository.getByKhachHangId(id)
        val tongMon = ds.sumOf { it.soLuong }
        val soQuan = ds.map { it.quanId }.distinct().size
        val tongTien = ds.sumOf { it.donGia.toLong() * it.soLuong.toLong() }
        return TomTatGioHang(ds, tongMon, soQuan, tongTien)
    }

    suspend fun themHoacCongDonMonVaoGio(
        khachHangId: String,
        quanId: String,
        monAnId: String?,
        tenMon: String,
        donGia: Int,
        soLuong: Int,
        ghiChu: String,
    ) {
        val ghiChuSach = ghiChu.trim()
        val hienCo = GioHangRepository.getByKhachHangVaQuan(khachHangId, quanId)
        val trung = hienCo.firstOrNull {
            it.tenMon.equals(tenMon, ignoreCase = true) && it.ghiChu.trim() == ghiChuSach
        }
        if (trung != null && trung.id > 0) {
            GioHangRepository.update(
                id = trung.id,
                soLuong = trung.soLuong + soLuong.coerceAtLeast(1),
                ghiChu = ghiChuSach,
            )
        } else {
            GioHangRepository.insert(
                GioHang(
                    khachHangId = khachHangId,
                    quanId = quanId,
                    monAnId = monAnId,
                    tenMon = tenMon,
                    donGia = donGia,
                    soLuong = soLuong.coerceAtLeast(1),
                    ghiChu = ghiChuSach,
                )
            )
        }
    }

    fun moQuanChiTiet(activity: Activity, quan: QuanAn) {
        val intent = Intent(activity, ChiTietQuanActivity::class.java).apply {
            putExtra("QUAN_ID", quan.id)
            putExtra("TEN_QUAN", quan.tenQuan)
            putExtra("THONG_TIN_QUAN", "★ ${quan.danhGia} (${quan.soLuotDanhGia}+ đánh giá) • ${quan.gioMo}–${quan.gioDong}")
            putExtra("DIA_CHI_QUAN", quan.diaChi)
            putExtra("ANH_QUAN_RES_ID", chonAnhTheoTenQuan(quan.tenQuan))
        }
        activity.startActivity(intent)
    }

    suspend fun hienThiChonQuanGhep(
        activity: Activity,
        cacQuanDaCoTrongGio: Set<String>,
        quanHienTaiId: String? = null,
    ) {
        val tatCaQuan = runCatching { QuanAnRepository.getAll() }.getOrDefault(emptyList())
            .filter { it.trangThai == "HOAT_DONG" && it.dangMoCua }
        val quanGoiY = tatCaQuan.filter { it.id != quanHienTaiId }
            .sortedBy { it.id in cacQuanDaCoTrongGio }

        activity.runOnUiThread {
            if (activity.isFinishing) return@runOnUiThread
            if (quanGoiY.isEmpty()) {
                Toast.makeText(activity, "Hiện chưa có quán mở cửa khác để ghép thêm.", Toast.LENGTH_SHORT).show()
                return@runOnUiThread
            }
            val nhanHienThi = quanGoiY.map { q ->
                val daTrongGio = if (q.id in cacQuanDaCoTrongGio) " [Đã có trong giỏ]" else " [+3.000đ phí ghép]"
                "${q.tenQuan}$daTrongGio\n★ ${q.danhGia} · ${q.diaChi}"
            }.toTypedArray()

            AlertDialog.Builder(activity)
                .setTitle("FoodGoMore • Chọn quán ghép thêm")
                .setItems(nhanHienThi) { _, which ->
                    moQuanChiTiet(activity, quanGoiY[which])
                }
                .setNegativeButton("Đóng", null)
                .show()
        }
    }
}
