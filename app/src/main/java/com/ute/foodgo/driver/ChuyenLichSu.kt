package com.ute.foodgo.driver

data class ChuyenLichSu(
    val maLuot: String,
    val cacMaDon: List<String>,
    val tenQuan: String,
    val soDon: Int,
    val soDonDaGiao: Int,
    val thoiDiem: Long,
    val thuNhap: Int,
    val tienDaThu: Int,
    val trangThai: TrangThaiLichSu,
)

enum class TrangThaiLichSu { HOAN_THANH, DANG_GIAO, CHUA_HOAN_TAT }
enum class BoLocLichSu { TAT_CA, HOAN_THANH, DANG_GIAO }
