package com.ute.foodgo.driver

data class DeNghiChuyen(
    val ma: String,
    val ghep: Boolean,
    val hetHanLuc: Long,
    val maHienThi: String = if (ghep) "GHEP1020" else "FG1019",
    val tenQuan: String = if (ghep) "Quán Ăn Ngon + Pizza Fresh" else "Quán Ăn Ngon",
    val diaChiQuan: String = if (ghep) "25 Lê Duẩn → 12 Lê Duẩn, Hải Châu, Đà Nẵng" else "25 Lê Duẩn, Hải Châu, Đà Nẵng",
    val soDienThoaiQuan: String = "0236000000",
    val viDoQuan: Double = if (ghep) 16.0718 else 16.0718,
    val kinhDoQuan: Double = if (ghep) 108.2215 else 108.2215,
    val thuNhapDuKien: Int = if (ghep) 18000 else 15000,
    val cacDon: List<DonTrongDeNghi> = DuLieuDonMau.cacDon(ghep),
    val duocAdminDieuPhoi: Boolean = false,
    val khoangCachDenQuanKm: Double = if (ghep) 1.4 else 1.2,
    val khoangCachGiaoKm: Double = if (ghep) 3.8 else 3.5,
) {
    val laGhepDaQuan: Boolean
        get() = cacDon.map { it.quanId }.filter { it.isNotBlank() }.distinct().size > 1

    val cungMotKhach: Boolean
        get() = cacDon.size > 1 && cacDon.map { it.tenKhach.trim() to it.diaChi.trim() }.distinct().size == 1

    val tenCacQuanTomTat: String
        get() = cacDon.map { it.tenQuan }.filter { it.isNotBlank() }.distinct()
            .joinToString(" + ")
            .ifBlank { tenQuan }
}

data class DonTrongDeNghi(
    val ma: String,
    val tenKhach: String,
    val diaChi: String,
    val tienMon: Int,
    val phiGiao: Int,
    val daThanhToan: Boolean,
    val khongLayNhua: Boolean = false,
    val chiTietMon: String = "",
    val soDienThoai: String = if (ma == "FG1021") "0903 555 778" else "0903 555 777",
    val viDo: Double = if (ma == "FG1021") 16.0686 else 16.0609,
    val kinhDo: Double = if (ma == "FG1021") 108.2242 else 108.2188,
    val ghiChu: String = "",
    val daLayHang: Boolean = false,
    val daGiao: Boolean = false,
    val daThuTienMat: Boolean = false,
    val thuNhapTaiXe: Int = 15000,
    val giaoLuc: Long = 0L,
    val giamGia: Int = 0,
    val quanId: String = "",
    val tenQuan: String = "",
    val diaChiQuan: String = "",
    val soDienThoaiQuan: String = "0236000000",
    val viDoQuan: Double = 16.0718,
    val kinhDoQuan: Double = 108.2215,
    val khachHangId: String? = null,
    val chuQuanId: String? = null,
) {
    val canThu get() = if (daThanhToan) 0 else (tienMon + phiGiao - giamGia).coerceAtLeast(0)
    val monAn get() = chiTietMon
}

data class HoSoTaiXe(
    val id: String,
    val hoTen: String,
    val soDienThoai: String,
    val email: String,
    val danhGia: Double,
    val daXacMinh: Boolean,
    val dangTrucTuyen: Boolean,
    val loaiPhuongTien: String,
    val hangXe: String,
    val dongXe: String,
    val bienSo: String,
    val tongChuyenHoanThanh: Int = 0,
) {
    val tenPhuongTienDayDu: String
        get() = listOf(hangXe, dongXe).filter { it.isNotBlank() }.joinToString(" ").ifBlank { loaiPhuongTien }
}

data class ChuyenDangChay(
    val maLuot: String,
    val deNghi: DeNghiChuyen,
    val buocGiao: BuocGiaoHang,
    val nhanChuyenLuc: Long,
    val coBaoCaoChoXuLy: Boolean = false,
) {
    val soDonDaGiao: Int get() = deNghi.cacDon.count { it.daGiao }
    val diemDangGiao: Int get() = deNghi.cacDon.indexOfFirst { !it.daGiao }.let { if (it >= 0) it else deNghi.cacDon.lastIndex.coerceAtLeast(0) }
    val donLayHangKeTiep: DonTrongDeNghi? get() = deNghi.cacDon.firstOrNull { !it.daLayHang } ?: deNghi.cacDon.firstOrNull()
}
