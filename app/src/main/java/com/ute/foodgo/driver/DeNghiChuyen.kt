package com.ute.foodgo.driver

data class DeNghiChuyen(val ma: String, val ghep: Boolean, val hetHanLuc: Long) {
    val tenQuan get() = if (ghep) "Pizza Fresh" else "Quán Ăn Ngon"
    val diaChiQuan get() = if (ghep) "12 Lê Duẩn, Hải Châu, Đà Nẵng" else "25 Lê Duẩn, Hải Châu, Đà Nẵng"
    val thuNhapDuKien get() = if (ghep) 12000 else 15000
    val cacDon: List<DonTrongDeNghi> get() = if (ghep) listOf(
        DonTrongDeNghi("FG1020", "Võ Thị Lan", "45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng", 80000, 8000, false, true),
        DonTrongDeNghi("FG1021", "Nguyễn Văn Minh", "80 Trần Phú, Hải Châu, Đà Nẵng", 60000, 8000, true),
    ) else listOf(
        DonTrongDeNghi("FG1019", "Võ Thị Lan", "45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng", 80000, 20000, false, true),
    )
}

data class DonTrongDeNghi(
    val ma: String,
    val tenKhach: String,
    val diaChi: String,
    val tienMon: Int,
    val phiGiao: Int,
    val daThanhToan: Boolean,
    val khongLayNhua: Boolean = false,
) {
    val canThu get() = if (daThanhToan) 0 else tienMon + phiGiao
    val soDienThoai get() = if (ma == "FG1021") "0903 555 778" else "0903 555 777"
    val monAn get() = when (ma) {
        "FG1019" -> "1× Phở Bò Gân 55.000đ\n1× Chả Giò 25.000đ"
        "FG1020" -> "1× Pizza hải sản 80.000đ"
        else -> "1× Pizza phô mai 60.000đ"
    }
}
