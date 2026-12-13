package com.ute.foodgo.chuquan

import android.content.Context
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.repository.ChiTietDonHangRepository
import com.ute.foodgo.data.repository.ChuyenGiaoRepository
import com.ute.foodgo.data.repository.DonHangRepository as DonHangSupabaseRepository
import com.ute.foodgo.data.repository.QuanAnRepository
import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Adapter dữ liệu Supabase sang mô hình hiển thị của chủ quán. */
object DonHangRepository {

    private suspend fun quanDangChonId(context: Context): String {
        val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(context)
            ?: error("Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.")
        check(taiKhoan.vaiTro == "CHU_QUAN") {
            "Tài khoản không có quyền chủ quán."
        }
        val quanId = context.getSharedPreferences("FoodGo_Quan", Context.MODE_PRIVATE)
            .getString("quan_dang_chon", null)
            ?: error("Vui lòng chọn quán trước khi xem đơn hàng.")
        check(QuanAnRepository.getByChuQuanId(taiKhoan.id).any { it.id == quanId }) {
            "Quán đang chọn không thuộc tài khoản hiện tại."
        }
        return quanId
    }

    suspend fun layDanhSach(context: Context): MutableList<DonHang> {
        val quanId = quanDangChonId(context)
        val donDb = DonHangSupabaseRepository.getByQuanId(quanId)

        return donDb.map { don ->
            val chiTiet = ChiTietDonHangRepository.getByDonHangId(don.id)
            val chuyenGiao = don.chuyenGiaoId
                ?.takeIf { it.isNotBlank() }
                ?.let { ChuyenGiaoRepository.getById(it) }
            val laChuyenGhep = chuyenGiao?.laChuyenGhep == true

            val thoiDiem = when (don.trangThai) {
                "HOAN_THANH" -> parseTimestamp(don.giaoLuc) ?: parseTimestamp(don.taoLuc)
                "DA_HUY" -> parseTimestamp(don.capNhatLuc) ?: parseTimestamp(don.taoLuc)
                else -> parseTimestamp(don.taoLuc)
            }

            DonHang(
                maDon = don.id,
                tenKhach = don.tenKhach,
                soDienThoai = don.soDienThoaiKhach,
                diaChi = don.diaChiGiao,
                danhSachMon = chiTiet.map {
                    MonDat(it.tenMon, it.soLuong, it.donGia.toLong())
                },
                ghiChu = buildString {
                    if (don.ghiChu.isNotBlank()) append(don.ghiChu)
                    val ghiChuMon = chiTiet.filter { it.ghiChu.isNotBlank() }
                    if (ghiChuMon.isNotEmpty()) {
                        if (isNotEmpty()) append("\n")
                        append(ghiChuMon.joinToString("; ") { "${it.tenMon}: ${it.ghiChu}" })
                    }
                },
                phuongThuc = when (don.phuongThucThanhToan) {
                    "CHUYEN_KHOAN" -> "Chuyển khoản"
                    "VI_DIEN_TU" -> "Ví điện tử"
                    else -> "Tiền mặt"
                },
                thoiGian = thoiDiem?.let {
                    DateTimeFormatter.ofPattern("HH:mm", Locale("vi", "VN"))
                        .withZone(java.time.ZoneId.systemDefault()).format(it)
                } ?: "",
                trangThai = don.trangThai.toTrangThaiUi(),
                lyDoTuChoi = don.lyDoHuy,
                ngayDat = thoiDiem?.toEpochMilli() ?: 0L,
                phiGiao = don.phiGiao.toLong(),
                giamGia = don.giamGia.toLong(),
                tienMon = don.tienMon.toLong(),
                phuongThucGiao = don.phuongThucGiao,
                khongLayNhua = don.khongLayNhua,
                diemEcoCong = don.diemEcoCong,
                laChuyenGhep = laChuyenGhep
            )
        }.sortedByDescending { it.ngayDat }.toMutableList()
    }

    suspend fun capNhatTrangThai(
        context: Context,
        maDon: String,
        trangThaiMoi: String
    ): Boolean {
        val quanId = quanDangChonId(context)
        val don = DonHangSupabaseRepository.getById(maDon) ?: return false
        check(don.quanId == quanId) { "Đơn hàng không thuộc quán đang chọn." }

        val trangThaiDb = when (trangThaiMoi) {
            DonHang.CHO_XAC_NHAN -> error("Không thể chuyển đơn về trạng thái chờ xác nhận.")
            DonHang.DANG_CHUAN_BI -> {
                check(don.trangThai == "CHO_XAC_NHAN") { "Chỉ nhận đơn đang chờ xác nhận." }
                "DANG_CHUAN_BI"
            }
            DonHang.SAN_SANG -> {
                check(don.trangThai == "DANG_CHUAN_BI") {
                    "Chỉ báo sẵn sàng khi quán đã chuẩn bị xong món."
                }
                "CHO_TAI_XE"
            }
            DonHang.HOAN_THANH -> error(
                "Chủ quán không thể tự xác nhận hoàn thành đơn. Trạng thái này do phía tài xế cập nhật."
            )
            DonHang.DA_HUY -> error("Vui lòng sử dụng chức năng từ chối đơn để nhập lý do hủy.")
            else -> error("Trạng thái đơn hàng không hợp lệ: $trangThaiMoi")
        }

        DonHangSupabaseRepository.updateTrangThai(maDon, trangThaiDb)
        return true
    }

    suspend fun tuChoiDon(context: Context, maDon: String, lyDo: String): Boolean {
        val quanId = quanDangChonId(context)
        val don = DonHangSupabaseRepository.getById(maDon) ?: return false
        check(don.quanId == quanId) { "Đơn hàng không thuộc quán đang chọn." }
        check(don.trangThai == "CHO_XAC_NHAN" || don.trangThai == "DANG_CHUAN_BI") {
            "Không thể từ chối đơn ở trạng thái hiện tại."
        }
        require(lyDo.isNotBlank()) { "Vui lòng nhập lý do từ chối đơn hàng." }
        DonHangSupabaseRepository.huyDonHang(maDon, lyDo.trim(), "CHU_QUAN")
        return true
    }

    private fun String.toTrangThaiUi(): String = when (this) {
        "CHO_XAC_NHAN" -> DonHang.CHO_XAC_NHAN
        "DANG_CHUAN_BI" -> DonHang.DANG_CHUAN_BI
        "CHO_TAI_XE", "DA_NHAN_CHUYEN", "DANG_LAY_HANG", "DANG_GIAO" -> DonHang.SAN_SANG
        "HOAN_THANH" -> DonHang.HOAN_THANH
        "DA_HUY" -> DonHang.DA_HUY
        else -> this
    }

    private fun parseTimestamp(value: String?): Instant? {
        if (value.isNullOrBlank()) return null
        return try {
            Instant.parse(value)
        } catch (_: Exception) {
            try { OffsetDateTime.parse(value).toInstant() } catch (_: Exception) { null }
        }
    }
}
