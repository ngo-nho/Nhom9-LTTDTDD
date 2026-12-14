package com.ute.foodgo.driver

data class ThongBaoTaiXe(
    val ma: String,
    val noiDung: String,
    val thoiDiem: Long,
    val loai: LoaiThongBao,
    val maDich: String = "",
    val hetHanLuc: Long = 0,
)

enum class LoaiThongBao { DE_NGHI, DANG_GIAO, HOAN_THANH, HUY }
