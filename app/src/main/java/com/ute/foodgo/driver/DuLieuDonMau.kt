package com.ute.foodgo.driver

/** Nguồn mẫu dùng chung cho đề nghị, giao hàng và lịch sử; không truy cập server. */
object DuLieuDonMau {
    fun cacDon(ghep: Boolean): List<DonTrongDeNghi> = if (ghep) listOf(
        DonTrongDeNghi("FG1020", "Võ Thị Lan", "45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng",
            80000, 8000, false, true, "1× Pizza hải sản 80.000đ"),
        DonTrongDeNghi("FG1021", "Nguyễn Văn Minh", "80 Trần Phú, Hải Châu, Đà Nẵng",
            60000, 8000, true, false, "1× Pizza phô mai 60.000đ"),
    ) else listOf(
        DonTrongDeNghi("FG1019", "Võ Thị Lan", "45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng",
            80000, 20000, false, true, "1× Phở Bò Gân 55.000đ\n1× Chả Giò 25.000đ"),
    )

    fun donLichSu(maDon: String, soDon: Int, viTri: Int): DonTrongDeNghi =
        cacDon(soDon == 2)[viTri.coerceIn(0, if (soDon == 2) 1 else 0)].copy(ma = maDon)
}
