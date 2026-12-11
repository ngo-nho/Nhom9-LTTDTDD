package com.ute.foodgo.common

data class TaiKhoan(
    val id: String,
    val hoTen: String,
    val soDienThoai: String,
    val email: String,
    val matKhau: String,
    val vaiTro: String,
    val tenQuan: String = "",
    val diaChiQuan: String = "",
    val loaiPhuongTien: String = "",
    val bienSo: String = ""
)