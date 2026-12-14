package com.ute.foodgo.driver

data class MucThuNhap(
    val maLuot: String,
    val maDon: String,
    val tenQuan: String,
    val soDonTrongChuyen: Int,
    val giaoLuc: Long,
    val thuNhap: Int,
    val tienThuHo: Int,
    val hoanThanhLuc: Long = 0,
)

enum class KyThuNhap { HOM_NAY, TUAN_NAY, THANG_NAY }
