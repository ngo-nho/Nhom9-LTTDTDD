package com.ute.foodgo.driver

data class DeNghiChuyen(val ma: String, val ghep: Boolean, val hetHanLuc: Long) {
    val tenQuan get() = if (ghep) "Pizza Fresh" else "Quán Ăn Ngon"
    val diaChiQuan get() = if (ghep) "12 Lê Duẩn, Hải Châu, Đà Nẵng" else "25 Lê Duẩn, Hải Châu, Đà Nẵng"
    val thuNhapDuKien get() = if (ghep) 12000 else 15000
    val cacDon: List<DonTrongDeNghi> get() = if (ghep) listOf(
        DonTrongDeNghi("FG1020", "Võ Thị Lan", "45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng", 80000, 8000, false),
        DonTrongDeNghi("FG1021", "Nguyễn Văn Minh", "80 Trần Phú, Hải Châu, Đà Nẵng", 60000, 8000, true),
    ) else listOf(
        DonTrongDeNghi("FG1019", "Võ Thị Lan", "45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng", 80000, 20000, false),
    )
}

data class DonTrongDeNghi(
    val ma: String,
    val tenKhach: String,
    val diaChi: String,
    val tienMon: Int,
    val phiGiao: Int,
    val daThanhToan: Boolean,
) {
    val canThu get() = if (daThanhToan) 0 else tienMon + phiGiao
}
