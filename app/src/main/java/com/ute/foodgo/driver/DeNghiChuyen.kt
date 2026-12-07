package com.ute.foodgo.driver

data class DeNghiChuyen(val ma: String, val ghep: Boolean, val hetHanLuc: Long) {
    val tenQuan get() = if (ghep) "Pizza Fresh" else "Quán Ăn Ngon"
    val diaChiQuan get() = if (ghep) "12 Lê Duẩn, Hải Châu, Đà Nẵng" else "25 Lê Duẩn, Hải Châu, Đà Nẵng"
    val thuNhapDuKien get() = if (ghep) 12000 else 15000
    val cacDon: List<DonTrongDeNghi> get() = DuLieuDonMau.cacDon(ghep)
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
) {
    val canThu get() = if (daThanhToan) 0 else tienMon + phiGiao
    val soDienThoai get() = if (ma == "FG1021") "0903 555 778" else "0903 555 777"
    val monAn get() = chiTietMon
}
