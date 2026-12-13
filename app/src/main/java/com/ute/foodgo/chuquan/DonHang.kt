package com.ute.foodgo.chuquan

data class MonDat(
    val tenMon: String,
    val soLuong: Int,
    val donGia: Long
)

data class DonHang(
    val maDon: String,
    val tenKhach: String,
    val soDienThoai: String,
    val diaChi: String,
    val danhSachMon: List<MonDat>,
    val ghiChu: String,
    val phuongThuc: String,
    val thoiGian: String,
    var trangThai: String,
    var lyDoTuChoi: String = "",
    val ngayDat: Long = 0L,
    val phiGiao: Long = 0L,
    val giamGia: Long = 0L,
    val tienMon: Long? = null,
    val phuongThucGiao: String = "HOA_TOC",
    val khongLayNhua: Boolean = false,
    val diemEcoCong: Int = 0,
    val laChuyenGhep: Boolean = false
) {
    val tongTien: Long
        get() = ((tienMon ?: danhSachMon.sumOf { it.soLuong * it.donGia }) + phiGiao - giamGia)
            .coerceAtLeast(0L)

    companion object {
        const val CHO_XAC_NHAN = "Chờ xác nhận"
        const val DANG_CHUAN_BI = "Đang chuẩn bị"
        const val SAN_SANG = "Sẵn sàng"
        const val HOAN_THANH = "Hoàn thành"
        const val DA_HUY = "Đã hủy"
    }
}
